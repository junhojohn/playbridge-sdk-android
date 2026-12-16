package kr.co.playbridge.sdk.internal.mediation

import kr.co.playbridge.sdk.ads.PlayBridgeError

/** MediationExecutor 가 미디에이션 하나의 실행 결과와 광고 이벤트를 알리는 리스너. */
internal interface MediationExecutorListener {
    fun onLoaded()
    fun onFailed(error: PlayBridgeError, timedOut: Boolean)
    fun onShowed()
    fun onShowFailed(error: PlayBridgeError)
    fun onClicked()
    fun onClosed()
    fun onRewarded(rewardType: String, rewardAmount: Int, extension: Map<String, Any>)
    fun onExtension(extension: Map<String, Any>)
}
