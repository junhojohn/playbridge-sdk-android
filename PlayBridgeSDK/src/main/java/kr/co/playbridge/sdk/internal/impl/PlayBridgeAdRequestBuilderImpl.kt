package kr.co.playbridge.sdk.internal.impl

/**
 * PlayBridgeAdRequest.Builder 의 실제 구현.
 * 값 보관과 build() 시점의 검증을 담당한다.
 */
internal class PlayBridgeAdRequestBuilderImpl {

    private var placementUid: String? = null
    private var placementName: String? = null
    private var publisherUid: String? = null

    fun setPlacementUid(placementUid: String) {
        this.placementUid = placementUid.trim()
    }

    fun setPlacementName(placementName: String) {
        this.placementName = placementName.trim()
    }

    fun setPublisherUid(publisherUid: String) {
        this.publisherUid = publisherUid.trim()
    }

    fun build(): PlayBridgeAdRequestImpl = PlayBridgeAdRequestImpl(
        placementUid = requireValue("placementUid", placementUid),
        placementName = requireValue("placementName", placementName),
        publisherUid = requireValue("publisherUid", publisherUid),
    )

    private fun requireValue(name: String, value: String?): String {
        require(!value.isNullOrBlank()) { "$name must not be null or blank." }
        return value
    }
}
