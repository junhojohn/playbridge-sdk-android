package kr.co.playbridge.sdk.internal.dto

/**
 * 서버 응답의 mediations 항목 하나.
 * TODO: 서버 스키마가 확정되면 필드(광고 단위 ID, 타임아웃 등)를 추가한다.
 *
 * @param network 미디에이션 네트워크 이름 (예: "ADMOB"). AdLoaderFactory 에서 어댑터를 찾는 키로 사용한다.
 */
internal data class MediationDto(
    val network: String,
)
