package kr.co.playbridge.sdk.internal.privacy

import android.content.Context
import kr.co.playbridge.commonsdk.api.utils.ContextUtils
import kr.co.playbridge.commonsdk.api.utils.LogUtil
import kr.co.playbridge.commonsdk.api.utils.VolumeUtils
import kr.co.playbridge.commonsdk.internal.Preference
import kr.co.playbridge.commonsdk.internal.dto.AdPrivacySettings
import kr.co.playbridge.commonsdk.internal.interfaces.IAdPrivacyAdapter
import kr.co.playbridge.commonsdk.internal.interfaces.IAdInspectorListener
import kr.co.playbridge.sdk.ads.PlayBridgeAdInspectorCloseListener
import kr.co.playbridge.sdk.ads.PlayBridgeConsentStatus
import kr.co.playbridge.sdk.ads.PlayBridgeError
import kr.co.playbridge.sdk.internal.factory.AdapterFactory

internal object AdPrivacyAdapter {

    private const val KEY_COPPA_SETTING: String = "playbridge_coppa_setting"
    private const val KEY_MANUAL_GDPR_CONSENT: String = "playbridge_manual_gdpr_consent"
    private const val KEY_PERSONALIZED_CONSENT: String = "playbridge_personalized_gdpr_consent"
    // AdMob RequestConfiguration 관련 설정 저장 키
    private const val KEY_ADMOB_TFUA: String = "playbridge_admob_tfua"
    private const val KEY_ADMOB_MAX_AD_CONTENT_RATING: String = "playbridge_admob_max_ad_content_rating"
    private const val GOOGLE_PREFS_NAME_SUFFIX: String = "_preferences"
    private const val KEY_IABTCF_NPA: String = "IABTCF_NPA"


    /**
     * AdMob 광고 콘텐츠 등급 한도(Max Ad Content Rating) 값.
     *
     *
     * 아래 값들은 AdMob의 `RequestConfiguration.MAX_AD_CONTENT_RATING_*`와 매핑됩니다.
     * 앱에서는 `AdWhaleMediationAds#setMaxAdContentRating(String)` 호출 시 이 상수들을 사용하세요.
     */
    const val MAX_AD_CONTENT_RATING_G: String = AdPrivacySettings.MAX_AD_CONTENT_RATING_G

    const val MAX_AD_CONTENT_RATING_PG: String = AdPrivacySettings.MAX_AD_CONTENT_RATING_PG

    const val MAX_AD_CONTENT_RATING_T: String = AdPrivacySettings.MAX_AD_CONTENT_RATING_T

    const val MAX_AD_CONTENT_RATING_MA: String = AdPrivacySettings.MAX_AD_CONTENT_RATING_MA

    /**
     * TFUA(Tag For Under Age of Consent: 동의 연령 미만 사용자 태그) 값.
     *
     *
     * 이 값은 AdWhale SDK 내부 표현(UNSPECIFIED/FALSE/TRUE)이며,
     * 적용 시 AdMob의 `RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_*`로 매핑됩니다.
     */

    const val TAG_FOR_UNDER_AGE_OF_CONSENT_UNSPECIFIED: Int = AdPrivacySettings.TAG_FOR_UNDER_AGE_OF_CONSENT_UNSPECIFIED

    const val TAG_FOR_UNDER_AGE_OF_CONSENT_FALSE: Int = AdPrivacySettings.TAG_FOR_UNDER_AGE_OF_CONSENT_FALSE

    const val TAG_FOR_UNDER_AGE_OF_CONSENT_TRUE: Int = AdPrivacySettings.TAG_FOR_UNDER_AGE_OF_CONSENT_TRUE

    fun setAppVolume(volume: Float) {
        VolumeUtils.appVolume = volume
    }

    fun setAppMuted(isMuted: Boolean) {
        VolumeUtils.isAppMuted = isMuted
    }

    fun isAppMuted() : Boolean {
        return VolumeUtils.isAppMuted
    }

    /**
     * AdMob Ad Inspector 를 연다.
     * Activity 를 찾을 수 없거나 AdMob 어댑터가 앱에 없으면 열지 않고 PlayBridgeError.ERROR_100 으로 콜백한다.
     */
    fun openAdInspector(context: Context, playBridgeAdInspectorCloseListener: PlayBridgeAdInspectorCloseListener) {
        val activity = ContextUtils.findActivity(context) ?: run {
            LogUtil.e("openAdInspector: no Activity found in ${context.javaClass.name}.")
            playBridgeAdInspectorCloseListener.onAdInspectorClosed(
                PlayBridgeError.ERROR_100.statusCode,
                "Activity is required to open Ad Inspector.",
            )
            return
        }
        val inspector = AdapterFactory.createInspector(AdapterFactory.NETWORK_ADMOB) ?: run {
            playBridgeAdInspectorCloseListener.onAdInspectorClosed(
                PlayBridgeError.ERROR_100.statusCode,
                "AdMob adapter is not available.",
            )
            return
        }
        inspector.openAdInspector(activity, object : IAdInspectorListener {
            override fun onAdInspectorClosed(errorCode: Int, errorMessage: String?) {
                playBridgeAdInspectorCloseListener.onAdInspectorClosed(errorCode, errorMessage)
            }
        })
    }

    fun setCoppa(context: Context, isChildDirected : Boolean) {
        Preference.setBoolean(
            context,
            KEY_COPPA_SETTING,
            isChildDirected
        )
        applyPrivacySettings(context)
    }

    fun isCoppaApplied(context: Context) : Boolean {
        return Preference.getBoolean(
            context,
            KEY_COPPA_SETTING
        )
    }

    /**
     * AdMob 요청에 적용할 TFUA(동의 연령 미만 사용자 태그) 값을 저장
     * <p>
     * 권장 입력값:
     * <ul>
     *     <li>{@link #TAG_FOR_UNDER_AGE_OF_CONSENT_TRUE}</li>
     *     <li>{@link #TAG_FOR_UNDER_AGE_OF_CONSENT_FALSE}</li>
     *     <li>{@link #TAG_FOR_UNDER_AGE_OF_CONSENT_UNSPECIFIED}</li>
     * </ul>
     *
     * @param tag TFUA 태그 값
     */
    fun setTagForUnderAgeOfConsent(context: Context, tag : Int) {
        Preference.setInt(context, KEY_ADMOB_TFUA, tag)
        applyPrivacySettings(context)
    }

    /**
     * 저장된 TFUA(동의 연령 미만 사용자 태그) 값을 반환
     *
     * @return TFUA 태그 값. 기본값은 {@link #TAG_FOR_UNDER_AGE_OF_CONSENT_UNSPECIFIED}.
     */
    fun getTagForUnderAgeOfConsent(context: Context) : Int {
        return Preference.getInt(
            context,
            KEY_ADMOB_TFUA,
            TAG_FOR_UNDER_AGE_OF_CONSENT_UNSPECIFIED
        )
    }

    /**
     * AdMob 요청에 적용할 광고 콘텐츠 등급 한도(Max Ad Content Rating)를 저장
     * <p>
     * 허용값:
     * {@link #MAX_AD_CONTENT_RATING_G}, {@link #MAX_AD_CONTENT_RATING_PG},
     * {@link #MAX_AD_CONTENT_RATING_T}, {@link #MAX_AD_CONTENT_RATING_MA}.
     * <p>
     * {@code rating}이 {@code null} 또는 빈 문자열이면 저장된 값을 삭제하여 "미지정(UNSPECIFIED)" 상태로 되돌림
     *
     * @param rating 광고 콘텐츠 등급 한도 값
     */
    fun setMaxAdContentRating(context: Context, rating : String) {
        if (rating.isEmpty()) {
            Preference.deleteKey(
                context,
                KEY_ADMOB_MAX_AD_CONTENT_RATING
            )
        } else {
            Preference.setString(
                context,
                KEY_ADMOB_MAX_AD_CONTENT_RATING,
                rating
            )
        }
        applyPrivacySettings(context)
    }

    /** 저장된 광고 콘텐츠 등급 한도. 미지정이면 빈 문자열. */
    fun getMaxAdContentRating(context: Context) : String {
        return getMaxAdContentRatingOrNull(context).orEmpty()
    }

    private fun getMaxAdContentRatingOrNull(context: Context): String? =
        Preference.getString(context, KEY_ADMOB_MAX_AD_CONTENT_RATING, null)?.takeIf { it.isNotEmpty() }

    /** 저장된 COPPA 값. setCoppa() 를 호출한 적이 없으면 null(미지정). */
    private fun getCoppaOrNull(context: Context): Boolean? =
        if (Preference.contains(context, KEY_COPPA_SETTING)) isCoppaApplied(context) else null

    // ===== 네트워크 어댑터에 적용 =====

    /** AdMob 개인정보 설정 어댑터. AAR 이 없으면 null (앱 실행 중에 생기지 않으므로 한 번만 생성한다) */
    private val admobPrivacyAdapter: IAdPrivacyAdapter? by lazy {
        AdapterFactory.createPrivacyAdapter(AdapterFactory.NETWORK_ADMOB)
    }

    /**
     * 저장된 개인정보 설정을 각 네트워크 어댑터에 적용한다.
     * 설정이 바뀔 때(setter)와 init() 시작 시 호출한다.
     */
    fun applyPrivacySettings(context: Context) {
        val settings = AdPrivacySettings(
            isChildDirected = getCoppaOrNull(context),
            tagForUnderAgeOfConsent = getTagForUnderAgeOfConsent(context),
            maxAdContentRating = getMaxAdContentRatingOrNull(context),
            hasPersonalizedConsent = null,  // TODO: GDPR 적용 방식이 정해지면 채운다.
        )
        LogUtil.d("applyPrivacySettings: $settings")
        val adapter = admobPrivacyAdapter ?: run {
            LogUtil.w("AdMob privacy adapter is not available. skip applying privacy settings.")
            return
        }
        runCatching { adapter.applyPrivacySettings(context, settings) }
            .onFailure { e -> LogUtil.e("Failed to apply privacy settings to AdMob.", e) }
    }

    fun setTestDeviceIdentifiers(context: Context, testDeviceIds : List<String>) {

    }

    fun getTestDeviceIdentifiers(context: Context) : List<String> {

    }

    fun getConsentStatus(context: Context) : PlayBridgeConsentStatus {

    }

    fun setGdpr(context: Context, hasConsent : Boolean) {
        Preference.setBoolean(
            context,
            KEY_PERSONALIZED_CONSENT,
            hasConsent
        )
    }

    fun getGdpr(context: Context) : Boolean {
        val hasConsent = Preference.getBoolean(
            context,
            KEY_PERSONALIZED_CONSENT
        )
        LogUtil.d("Returning Personalized GDPR consent from PlayBridge's storage: ${hasConsent}")

        return hasConsent
    }

    fun reset(context: Context) {
        Preference.deleteKey(
            context,
            KEY_PERSONALIZED_CONSENT
        )
        LogUtil.d("PlayBridge personalized consent has been reset.")
    }
}