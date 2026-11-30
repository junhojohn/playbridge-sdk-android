package kr.co.playbridge.unity.agent.api

import android.content.Context
import kr.co.playbridge.sdk.ads.PlayBridgeBannerViewListener
import kr.co.playbridge.unity.agent.internal.PlayBridgeUnityBannerViewImpl

class PlayBridgeUnityBannerView(context: Context) {

    private val impl = PlayBridgeUnityBannerViewImpl(context)

    fun Load() = impl.Load()

    fun Show() = impl.Show()

    fun SetPlayBridgeBannerViewListener(playBridgeBannerViewListener: PlayBridgeBannerViewListener) = impl.SetPlayBridgeBannerViewListener(playBridgeBannerViewListener)

    fun Destroy() = impl.Destroy()
}