package kr.co.playbridge.sdk.ads

/**
 * Ad Inspector(광고 검사기) 종료 콜백 리스너입니다.
 */
interface PlayBridgeAdInspectorCloseListener {

    /**
     * Ad Inspector가 닫힐 때 호출됩니다.
     *
     * @param errorCode 에러 코드(성공이면 0 권장)
     * @param errorMessage 에러 메시지(성공이면 "OK" 권장)
     */
    fun onAdInspectorClosed(errorCode: Int, errorMessage: String?)
}