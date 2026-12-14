package kr.co.playbridge.sdk.internal.impl

/**
 * PlayBridgeAdRequest 의 실제 데이터 보관 객체.
 * 생성 이후 값이 바뀌지 않도록 불변(val)으로 둔다.
 */
internal data class PlayBridgeAdRequestImpl(
    val placementUid: String,
    val placementName: String,
    val publisherUid: String,
) {
    override fun toString(): String =
        "PlayBridgeAdRequest(placementUid='$placementUid', placementName='$placementName', publisherUid='$publisherUid')"
}
