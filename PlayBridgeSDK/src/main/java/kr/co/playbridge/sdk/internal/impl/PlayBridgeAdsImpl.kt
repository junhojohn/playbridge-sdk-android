package kr.co.playbridge.sdk.internal.impl

import android.content.Context
import kr.co.playbridge.commonsdk.api.IOnInitStatus
import kr.co.playbridge.commonsdk.api.utils.CommonUtils
import kr.co.playbridge.commonsdk.api.utils.ContextUtils
import kr.co.playbridge.commonsdk.api.utils.RxUtils
import kr.co.playbridge.commonsdk.api.utils.VolumeUtils
import kr.co.playbridge.sdk.ads.PlayBridgeAdInspectorCloseListener
import kr.co.playbridge.sdk.ads.PlayBridgeUmpGdprConsentStatus
import kr.co.playbridge.sdk.ads.PlayBridgeGdprConsentListener
import kr.co.playbridge.sdk.ads.PlayBridgeLogUtil
import kr.co.playbridge.sdk.ads.PlayBridgeOnInitCompleteListener
import kr.co.playbridge.sdk.ads.PlayBridgeOnInitStatus
import kr.co.playbridge.sdk.internal.privacy.AdPrivacyAdapter

internal object PlayBridgeAdsImpl {

    private enum class InitState { NOT_INITIALIZED, INITIALIZING, INITIALIZED }

    private val lock = Any()

    @Volatile
    private var state = InitState.NOT_INITIALIZED

    /** INITIALIZING 중에 들어온 init() 호출들의 리스너. 완료 시 한꺼번에 콜백한다. */
    private val pendingListeners = mutableListOf<PlayBridgeOnInitCompleteListener>()

    /** init() 이 성공적으로 완료되었는지 여부. 광고 API 는 이 값이 true 일 때만 동작한다. */
    val isInitialized: Boolean
        get() = state == InitState.INITIALIZED

    fun init(context: Context, onInitCompleteListener: PlayBridgeOnInitCompleteListener) {
        // SDK 의 Rx 스트림은 init 이후에 사용되므로 가장 먼저 설치한다. (여러 번 호출돼도 한 번만 설치됨)
        RxUtils.installGlobalErrorHandlerOnce()

        // 매체가 저장해 둔 개인정보 설정을 네트워크 SDK 에 먼저 적용한다. (AdMob 은 초기화 전 적용을 권장)
        AdPrivacyAdapter.applyPrivacySettings(ContextUtils.resolveApplicationContext(context))

        val alreadyInitialized = synchronized(lock) {
            when (state) {
                InitState.INITIALIZED -> true
                InitState.INITIALIZING -> {
                    PlayBridgeLogUtil.d("init() is already in progress. listener will be notified on completion.")
                    pendingListeners += onInitCompleteListener
                    return
                }
                InitState.NOT_INITIALIZED -> {
                    state = InitState.INITIALIZING
                    pendingListeners += onInitCompleteListener
                    false
                }
            }
        }
        if (alreadyInitialized) {
            // 다시 초기화하지 않고 바로 성공을 알린다. (콜백은 lock 밖에서 호출)
            PlayBridgeLogUtil.d("init() is already completed.")
            onInitCompleteListener.onComplete(PlayBridgeOnInitStatus.STATE_INIT_SUCCESS)
            return
        }

        try {
            CommonUtils.init(context) { status -> onCommonInitComplete(status) }
        } catch (e: RuntimeException) {
            // 예상하지 못한 예외로 매체 앱이 죽지 않도록 실패 콜백으로 전환한다. (상태도 되돌려 재시도 가능)
            PlayBridgeLogUtil.e("init() failed.", e)
            onCommonInitComplete(IOnInitStatus.STATE_INIT_FAILURE)
        }
    }

    private fun onCommonInitComplete(status: IOnInitStatus?) {
        val success = status == IOnInitStatus.STATE_INIT_SUCCESS
        val listeners = synchronized(lock) {
            // 진행 중인 init 에 대해서만 처리한다. (중복 콜백 방어)
            if (state != InitState.INITIALIZING) return
            // 실패 시 NOT_INITIALIZED 로 되돌려 매체가 init() 을 다시 호출할 수 있게 한다.
            state = if (success) InitState.INITIALIZED else InitState.NOT_INITIALIZED
            pendingListeners.toList().also { pendingListeners.clear() }
        }
        val result = if (success) PlayBridgeOnInitStatus.STATE_INIT_SUCCESS else PlayBridgeOnInitStatus.STATE_INIT_FAILURE
        PlayBridgeLogUtil.d("init() completed: $result")
        listeners.forEach { it.onComplete(result) }
    }

    fun setAppVolume(volume: Float) {
        VolumeUtils.appVolume = volume
    }

    fun setAppMuted(isMuted: Boolean) {
        VolumeUtils.isAppMuted = isMuted
    }

    fun isAppMuted() : Boolean {
        return VolumeUtils.isAppMuted
    }


    fun openAdInspector(context: Context, playBridgeAdInspectorCloseListener: PlayBridgeAdInspectorCloseListener) {
        AdPrivacyAdapter.openAdInspector(context, playBridgeAdInspectorCloseListener)
    }

    fun setCoppa(context: Context, isChildDirected : Boolean) {
        AdPrivacyAdapter.setCoppa(context, isChildDirected)
    }

    fun isCoppaApplied(context: Context) : Boolean {
        return AdPrivacyAdapter.isCoppaApplied(context)
    }

    fun setTagForUnderAgeOfConsent(context: Context, tag : Int) {
        AdPrivacyAdapter.setTagForUnderAgeOfConsent(context, tag)
    }

    fun getTagForUnderAgeOfConsent(context: Context) : Int {
        return AdPrivacyAdapter.getTagForUnderAgeOfConsent(context)
    }

    fun setMaxAdContentRating(context: Context, rating : String) {
        AdPrivacyAdapter.setMaxAdContentRating(context, rating)
    }

    fun getMaxAdContentRating(context: Context) : String {
        return AdPrivacyAdapter.getMaxAdContentRating(context)
    }

    fun setTestDeviceIdentifiers(context: Context, testDeviceIds : List<String>) {
        AdPrivacyAdapter.setTestDeviceIdentifiers(context, testDeviceIds)
    }

    fun getTestDeviceIdentifiers(context: Context) : List<String> {
        return AdPrivacyAdapter.getTestDeviceIdentifiers(context)
    }

    fun setManualGdprConsent(context: Context, hasConsent : Boolean) {
        AdPrivacyAdapter.setManualGdprConsent(context, hasConsent)
    }

    fun getManualGdprConsent(context: Context) : Boolean {
        return AdPrivacyAdapter.getManualGdprConsent(context)
    }

    fun hasManualGdprConsent(context: Context) : Boolean {
        return AdPrivacyAdapter.hasManualGdprConsent(context)
    }

    fun clearManualGdprConsent(context: Context) {
        AdPrivacyAdapter.clearManualGdprConsent(context)
    }

    fun requestUmpGdprConsent(context: Context, playBridgeGdprConsentListener: PlayBridgeGdprConsentListener) {
        AdPrivacyAdapter.requestUmpGdprConsent(context, playBridgeGdprConsentListener)
    }

    fun getUmpGdprConsentStatus(context: Context) : PlayBridgeUmpGdprConsentStatus {
        return AdPrivacyAdapter.getUmpGdprConsentStatus(context)
    }

    fun resetUmpGdprConsent(context: Context) {
        AdPrivacyAdapter.resetUmpGdprConsent(context)
    }

    fun isPersonalizedAdsAllowed(context: Context) : Boolean {
        return AdPrivacyAdapter.isPersonalizedAdsAllowed(context)
    }

    fun isPersonalizedAdsConsentDetermined(context: Context) : Boolean {
        return AdPrivacyAdapter.isPersonalizedAdsConsentDetermined(context)
    }


}
