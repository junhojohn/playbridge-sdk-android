package kr.co.playbridge.unity.agent.internal

import android.content.Context
import kr.co.playbridge.sdk.ads.PlayBridgeAdRequest
import kr.co.playbridge.sdk.ads.PlayBridgeBannerView
import kr.co.playbridge.sdk.ads.PlayBridgeBannerViewListener

/** Unity(C#) 호출 규칙에 맞춰 API 클래스와 같은 PascalCase 메서드명을 사용한다. */
internal class PlayBridgeUnityBannerViewImpl(context: Context) {

    private val nativeBannerView = PlayBridgeBannerView(context)

    fun Load(placementUid: String, placementName: String, publisherUid: String) {
        val adRequest = PlayBridgeAdRequest.Builder()
            .setPlacementUid(placementUid)
            .setPlacementName(placementName)
            .setPublisherUid(publisherUid)
            .build()
        nativeBannerView.load(adRequest)
    }

    fun Show() = nativeBannerView.show()

    fun SetPlayBridgeBannerViewListener(playBridgeBannerViewListener: PlayBridgeBannerViewListener) =
        nativeBannerView.setPlayBridgeBannerViewListener(playBridgeBannerViewListener)

    fun Destroy() = nativeBannerView.destroy()
}
