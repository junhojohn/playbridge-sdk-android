package kr.co.playbridge.commonsdk.api.consent

/** UMP(ConsentInformation.ConsentStatus) 동의 상태 */
enum class UmpConsentStatus {
    /** 동의 상태를 아직 알 수 없음 (requestConsent 전 등) */
    UNKNOWN,

    /** 동의가 필요함 (동의 폼을 보여줘야 함) */
    REQUIRED,

    /** 동의가 필요하지 않음 (GDPR 적용 지역이 아님 등) */
    NOT_REQUIRED,

    /** 동의 절차를 마침 (사용자가 동의/거부를 선택함) */
    OBTAINED,
}
