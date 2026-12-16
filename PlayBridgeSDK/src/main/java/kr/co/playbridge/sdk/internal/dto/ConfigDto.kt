package kr.co.playbridge.sdk.internal.dto

internal data class ConfigDto(
    val mediaId: String,
    val placementUid: String,
    /** 워터폴 순서대로 정렬된 미디에이션 목록. 앞에서부터 하나씩 시도한다. */
    val mediations: List<MediationDto> = emptyList(),
)
