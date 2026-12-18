package kr.co.playbridge.commonsdk.api.consent

/** UMP 동의 절차 완료 리스너 */
interface IUmpConsentListener {
    /**
     * @param isSuccess 동의 절차를 마쳤으면 true(동의/거부/미해당 모두 포함), 동의 정보나 폼을 가져오지 못했으면 false
     * @param message 결과 메시지. 실패 시 UMP 에러 코드와 메시지.
     */
    fun onComplete(isSuccess: Boolean, message: String?)
}
