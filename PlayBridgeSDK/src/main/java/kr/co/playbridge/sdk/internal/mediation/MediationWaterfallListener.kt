package kr.co.playbridge.sdk.internal.mediation

import kr.co.playbridge.sdk.ads.PlayBridgeError

/**
 * MediationWaterfall 의 결과를 받는 리스너. 현재 시도의 이벤트만 전달된다.
 * 로드 이외의 이벤트는 필요한 광고 형식만 구현하면 된다.
 */
internal interface MediationWaterfallListener {
    /** 미디에이션 하나가 로드에 성공했다. */
    fun onLoaded()

    /** 모든 미디에이션이 실패했다. timedOut 이면 마지막 실패가 타임아웃이었다는 뜻. */
    fun onAllFailed(error: PlayBridgeError, timedOut: Boolean)

    fun onShowed() {}
    fun onShowFailed(error: PlayBridgeError) {}
    fun onClicked() {}
    fun onClosed() {}
    fun onRewarded(rewardType: String, rewardAmount: Int, extension: Map<String, Any>) {}
    fun onExtension(extension: Map<String, Any>) {}
}
