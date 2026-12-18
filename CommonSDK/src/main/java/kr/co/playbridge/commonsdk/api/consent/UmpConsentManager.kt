package kr.co.playbridge.commonsdk.api.consent

import android.app.Activity
import android.content.Context
import androidx.preference.PreferenceManager
import com.google.android.ump.ConsentDebugSettings
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.FormError
import com.google.android.ump.UserMessagingPlatform
import kr.co.playbridge.commonsdk.api.utils.LogUtil

/**
 * Google UMP(User Messaging Platform)로 GDPR 동의를 받고, 그 결과(IAB TCF 값)를 조회한다.
 *
 * UMP 는 동의 결과를 IAB TCF 표준 키로 앱의 기본 SharedPreferences 에 저장하고,
 * 각 네트워크 SDK(AdMob, LevelPlay 등)도 이 값을 직접 읽는다.
 * PlayBridgeSDK 만 이 클래스를 호출하고, 어댑터에는 결과를 AdPrivacySettings 로 전달한다. (어댑터에서 직접 호출하지 않는다)
 * 메인 스레드에서 호출한다.
 */
object UmpConsentManager {

    // IAB TCF v2 표준 키 (기본 SharedPreferences 에 CMP 가 저장)
    private const val KEY_IABTCF_GDPR_APPLIES = "IABTCF_gdprApplies"
    private const val KEY_IABTCF_PURPOSE_CONSENTS = "IABTCF_PurposeConsents"
    private const val KEY_IABTCF_VENDOR_CONSENTS = "IABTCF_VendorConsents"

    /** IAB Global Vendor List 의 Google 벤더 ID */
    private const val GOOGLE_VENDOR_ID = 755

    /** 개인화 광고에 필요한 TCF 목적: 1(기기 정보 저장/접근), 3(개인화 광고 프로필 생성), 4(개인화 광고 선택) */
    private val PERSONALIZED_ADS_PURPOSES = listOf(1, 3, 4)

    /**
     * 동의 정보를 갱신하고, 필요하면 동의 폼을 띄운다.
     * @param tagForUnderAgeOfConsent 동의 연령 미만 사용자이면 true (UMP 는 폼을 띄우지 않는다)
     * @param testDeviceHashedIds UMP 테스트 기기 ID(해시) 목록. 비어 있으면 디버그 설정을 적용하지 않는다.
     */
    @JvmStatic
    @JvmOverloads
    fun requestConsent(
        activity: Activity,
        tagForUnderAgeOfConsent: Boolean,
        listener: IUmpConsentListener,
        testDeviceHashedIds: List<String> = emptyList(),
    ) {
        val paramsBuilder = ConsentRequestParameters.Builder()
            .setTagForUnderAgeOfConsent(tagForUnderAgeOfConsent)
        if (testDeviceHashedIds.isNotEmpty()) {
            // TODO: 테스트 지역(DebugGeography, 예: EEA)은 필요해지면 별도 API 로 추가
            val debugSettings = ConsentDebugSettings.Builder(activity)
                .apply { testDeviceHashedIds.forEach { addTestDeviceHashedId(it) } }
                .build()
            paramsBuilder.setConsentDebugSettings(debugSettings)
        }
        val params = paramsBuilder.build()

        consentInformation(activity).requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                    if (formError != null) {
                        listener.onComplete(false, formError.describe())
                    } else {
                        LogUtil.d("UMP consent completed. status=${getConsentStatus(activity)}")
                        listener.onComplete(true, "OK")
                    }
                }
            },
            { requestError -> listener.onComplete(false, requestError.describe()) },
        )
    }

    /** UMP 에 저장된 현재 동의 상태 */
    @JvmStatic
    fun getConsentStatus(context: Context): UmpConsentStatus =
        when (consentInformation(context).consentStatus) {
            ConsentInformation.ConsentStatus.REQUIRED -> UmpConsentStatus.REQUIRED
            ConsentInformation.ConsentStatus.NOT_REQUIRED -> UmpConsentStatus.NOT_REQUIRED
            ConsentInformation.ConsentStatus.OBTAINED -> UmpConsentStatus.OBTAINED
            else -> UmpConsentStatus.UNKNOWN
        }

    /** UMP 기준으로 광고를 요청해도 되는지 (동의를 받았거나 동의가 필요 없음) */
    @JvmStatic
    fun canRequestAds(context: Context): Boolean = consentInformation(context).canRequestAds()

    /** UMP 동의 상태를 초기화한다. (테스트용. 다음 requestConsent 에서 다시 폼이 뜬다) */
    @JvmStatic
    fun reset(context: Context) {
        consentInformation(context).reset()
        LogUtil.d("UMP consent has been reset.")
    }

    /**
     * IAB TCF 값으로 개인화 광고 동의 여부를 계산한다. (Google 기준: 목적 1, 3, 4 와 Google 벤더 동의)
     * UMP 뿐 아니라 매체가 쓰는 다른 IAB 인증 CMP 의 결과도 같은 키로 읽힌다.
     * @return GDPR 미적용이면 true, 적용 시 동의 여부. TCF 값이 없으면(CMP 미사용/동의 전) null.
     */
    @JvmStatic
    fun hasPersonalizedAdsConsent(context: Context): Boolean? {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context.applicationContext)
        if (!prefs.contains(KEY_IABTCF_GDPR_APPLIES)) return null

        // TCF 규격상 Int 이지만, 다른 타입으로 저장하는 CMP 가 있어도 크래시하지 않도록 방어한다.
        val gdprApplies = runCatching { prefs.getInt(KEY_IABTCF_GDPR_APPLIES, 0) }.getOrDefault(0)
        if (gdprApplies != 1) return true

        val purposeConsents = prefs.getString(KEY_IABTCF_PURPOSE_CONSENTS, null).orEmpty()
        val vendorConsents = prefs.getString(KEY_IABTCF_VENDOR_CONSENTS, null).orEmpty()
        return PERSONALIZED_ADS_PURPOSES.all { purposeConsents.isConsented(it) } &&
            vendorConsents.isConsented(GOOGLE_VENDOR_ID)
    }

    /** TCF 동의 문자열("0101...")에서 id(1부터 시작) 위치가 '1' 인지 */
    private fun String.isConsented(id: Int): Boolean = getOrNull(id - 1) == '1'

    private fun consentInformation(context: Context): ConsentInformation =
        UserMessagingPlatform.getConsentInformation(context.applicationContext)

    private fun FormError.describe(): String = "UMP error($errorCode): $message"
}
