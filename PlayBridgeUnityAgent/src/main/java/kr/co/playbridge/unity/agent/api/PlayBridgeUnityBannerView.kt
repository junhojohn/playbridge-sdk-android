package kr.co.playbridge.unity.agent.api

import android.content.Context
import kr.co.playbridge.sdk.ads.PlayBridgeBannerViewListener
import kr.co.playbridge.unity.agent.internal.PlayBridgeUnityBannerViewImpl

/** Unity(C#) 쪽 호출 규칙에 맞춰 공개 메서드명은 PascalCase 를 유지한다. */
class PlayBridgeUnityBannerView(context: Context) {

    private val impl = PlayBridgeUnityBannerViewImpl(context)

    /**
     * C# 에서 Kotlin 객체(Builder)를 직접 만들기 번거로우므로 문자열 3개를 받아 내부에서 PlayBridgeAdRequest 를 생성한다.
     * C#: bannerView.Call("Load", placementUid, placementName, publisherUid);
     */
    fun Load(placementUid: String, placementName: String, publisherUid: String) =
        impl.Load(placementUid, placementName, publisherUid)

    fun Show() = impl.Show()

    fun SetPlayBridgeBannerViewListener(playBridgeBannerViewListener: PlayBridgeBannerViewListener) =
        impl.SetPlayBridgeBannerViewListener(playBridgeBannerViewListener)

    fun Destroy() = impl.Destroy()
}
