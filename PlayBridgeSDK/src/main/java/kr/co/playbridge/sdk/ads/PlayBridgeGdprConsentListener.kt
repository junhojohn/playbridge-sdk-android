package kr.co.playbridge.sdk.ads

/**
 * GDPR 동의 절차 완료 시 호출되는 리스너 인터페이스입니다.
 */
interface PlayBridgeGdprConsentListener {
    /**
     * 동의 절차가 완료되었을 때 호출됩니다.
     * @param isSuccess 절차가 성공적으로 완료되었는지 여부. 사용자가 동의/거부/미해당 등으로 응답한 경우 true, 네트워크 오류 등으로 폼을 가져오지 못하면 false입니다.
     * @param message 결과 메시지
     */
    fun onComplete(isSuccess: Boolean, message: String?)
}