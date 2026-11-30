package kr.co.playbridge.unity.agent.internal

import android.content.Context
import kr.co.playbridge.sdk.ads.PlayBridgeBannerView
import kr.co.playbridge.sdk.ads.PlayBridgeBannerViewListener

class PlayBridgeUnityBannerViewImpl(context: Context) {

    private val nativeBannerView = PlayBridgeBannerView(context)

    fun Load() {
        nativeBannerView.load()
    }

    fun Show() {
        nativeBannerView.show()
    }

    fun SetPlayBridgeBannerViewListener(playBridgeBannerViewListener: PlayBridgeBannerViewListener) {
        nativeBannerView.setPlayBridgeBannerViewListener(playBridgeBannerViewListener)
    }
    fun Destroy() {
        nativeBannerView.destroy()
    }
}