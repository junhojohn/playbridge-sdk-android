package kr.co.playbridge.sdk.ads

/**
 * GDPR 동의 상태.
 */
enum class PlayBridgeUmpGdprConsentStatus {
    /** 동의 상태를 아직 알 수 없음 */
    UNKNOWN,

    /** 동의가 필요함 (동의 폼을 보여줘야 함) */
    REQUIRED,

    /** 동의가 필요하지 않음 (GDPR 적용 지역이 아님 등) */
    NOT_REQUIRED,

    /** 동의를 받음 */
    OBTAINED,
}
