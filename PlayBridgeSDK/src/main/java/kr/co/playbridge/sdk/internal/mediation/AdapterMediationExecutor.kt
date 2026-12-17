package kr.co.playbridge.sdk.internal.mediation

import android.app.Activity
import kr.co.playbridge.commonsdk.api.IOnInitStatus
import kr.co.playbridge.commonsdk.internal.dto.AdErrorTypeSpec
import kr.co.playbridge.commonsdk.internal.dto.AdRequestInfo
import kr.co.playbridge.commonsdk.internal.interfaces.IAdLoader
import kr.co.playbridge.commonsdk.internal.interfaces.IAdLoaderListener
import kr.co.playbridge.sdk.ads.PlayBridgeError
import kr.co.playbridge.sdk.ads.PlayBridgeLogUtil
import kr.co.playbridge.sdk.internal.dto.MediationDto
import kr.co.playbridge.sdk.internal.factory.AdFormat
import kr.co.playbridge.sdk.internal.factory.AdapterFactory
import org.json.JSONObject

/**
 * 어댑터(IAdLoader)로 미디에이션을 실행하는 MediationExecutor 구현체.
 * Activity 와 어댑터 의존은 이 클래스에만 둔다. 판단 로직 없이 "생성 → init → load, 이벤트 변환, destroy" 만 한다.
 *
 * @param loaderFactory 어댑터 생성 함수. 기본값은 리플렉션 기반 AdapterFactory.createLoader.
 */
internal class AdapterMediationExecutor(
    private val activity: Activity,
    private val format: AdFormat,
    private val adRequestInfo: AdRequestInfo,
    private val loaderFactory: (network: String, format: AdFormat) -> IAdLoader? = AdapterFactory::createLoader,
) : MediationExecutor {

    override fun execute(mediation: MediationDto, mediationExecutorListener: MediationExecutorListener): MediationExecutor.Handle {
        val network = mediation.network
        val loader = loaderFactory(network, format) ?: run {
            mediationExecutorListener.onFailed(PlayBridgeError.ERROR_500, timedOut = false)
            return MediationExecutor.Handle { }
        }

        var released = false
        val loaderListener = object : IAdLoaderListener {
            override fun onLoadAdSuccess() = mediationExecutorListener.onLoaded()

            override fun onLoadAdFailed(adErrorTypeSpec: AdErrorTypeSpec) =
                mediationExecutorListener.onFailed(PlayBridgeError.from(adErrorTypeSpec), timedOut = false)

            override fun onTimeoutAd(adErrorTypeSpec: AdErrorTypeSpec) =
                mediationExecutorListener.onFailed(PlayBridgeError.from(adErrorTypeSpec), timedOut = true)

            override fun onLoadAdDiagnostics(adResponseInfo: JSONObject) {
                PlayBridgeLogUtil.d("diagnostics: $adResponseInfo")
            }

            override fun onShowAdSuccess() = mediationExecutorListener.onShowed()

            override fun onShowAdFailed(adErrorTypeSpec: AdErrorTypeSpec) =
                mediationExecutorListener.onShowFailed(PlayBridgeError.from(adErrorTypeSpec))

            override fun onClickAd() = mediationExecutorListener.onClicked()

            override fun onCloseAd() = mediationExecutorListener.onClosed()

            override fun onUserRewarded(rewardType: String, rewardAmount: Int, extension: Map<String, Any>) =
                mediationExecutorListener.onRewarded(rewardType, rewardAmount, extension)

            override fun extension(extension: Map<String, Any>) = mediationExecutorListener.onExtension(extension)
        }

        loader.init(activity, { status ->
            PlayBridgeLogUtil.d("$network($format) adapter init: $status")
            if (released) return@init
            if (status == IOnInitStatus.STATE_INIT_SUCCESS) {
                loader.load(activity, loaderListener, adRequestInfo)
            } else {
                mediationExecutorListener.onFailed(PlayBridgeError.ERROR_500, timedOut = false)
            }
        }, adRequestInfo)

        return MediationExecutor.Handle {
            if (released) return@Handle
            released = true
            runCatching { loader.destroy(activity, loaderListener, adRequestInfo) }
                .onFailure { e -> PlayBridgeLogUtil.e("Failed to destroy $network adapter.", e) }
        }
    }
}
