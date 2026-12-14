package kr.co.playbridge.sdk.ads

import kr.co.playbridge.sdk.internal.impl.PlayBridgeAdRequestBuilderImpl
import kr.co.playbridge.sdk.internal.impl.PlayBridgeAdRequestImpl

/**
 * 외부(매체 앱)에 공개되는 광고 요청 정보.
 * 실제 데이터와 로직은 internal 구현체(PlayBridgeAdRequestImpl)에 위임한다.
 *
 * ```
 * val adRequest = PlayBridgeAdRequest.Builder()
 *     .setPlacementUid("placement-uid")
 *     .setPlacementName("placement-name")
 *     .setPublisherUid("publisher-uid")
 *     .build()
 * ```
 */
class PlayBridgeAdRequest internal constructor(
    internal val impl: PlayBridgeAdRequestImpl,
) {

    val placementUid: String get() = impl.placementUid

    val placementName: String get() = impl.placementName

    val publisherUid: String get() = impl.publisherUid

    override fun toString(): String = impl.toString()

    /**
     * PlayBridgeAdRequest 생성용 Builder.
     * 실제 값 보관/검증은 internal 구현체(PlayBridgeAdRequestBuilderImpl)에 위임한다.
     * Java/Unity 에서도 체이닝할 수 있도록 각 setter 는 Builder 자신을 반환한다.
     */
    class Builder {

        private val impl = PlayBridgeAdRequestBuilderImpl()

        fun setPlacementUid(placementUid: String): Builder = apply {
            impl.setPlacementUid(placementUid)
        }

        fun setPlacementName(placementName: String): Builder = apply {
            impl.setPlacementName(placementName)
        }

        fun setPublisherUid(publisherUid: String): Builder = apply {
            impl.setPublisherUid(publisherUid)
        }

        /**
         * @throws IllegalArgumentException 필수 값(placementUid, placementName, publisherUid)이 비어 있을 때
         */
        fun build(): PlayBridgeAdRequest = PlayBridgeAdRequest(impl.build())
    }
}
