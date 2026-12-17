package kr.co.playbridge.commonsdk.internal.interfaces

/**
 * Ad Inspector(광고 검사기) 종료 콜백을 위한 리스너입니다.
 */
interface IAdInspectorListener {
    /**
     * Ad Inspector가 닫힐 때 호출됩니다.
     *
     *
     * - 성공 시: errorCode=0, errorMessage="OK" (권장 규약)
     * - 실패 시: AdMob이 제공하는 에러 코드/메시지 전달
     *
     * @param errorCode 에러 코드(성공이면 0 권장)
     * @param errorMessage 에러 메시지(성공이면 "OK" 권장)
     */
    fun onAdInspectorClosed(errorCode: Int, errorMessage: String?)
}
