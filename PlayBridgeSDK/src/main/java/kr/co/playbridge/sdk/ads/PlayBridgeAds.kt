package kr.co.playbridge.sdk.ads

import android.content.Context
import kr.co.playbridge.sdk.internal.impl.PlayBridgeAdsImpl

class PlayBridgeAds private constructor() {
    companion object {
        /** Java/Unity(C# AndroidJavaClass.CallStatic) 에서도 정적 메서드로 호출할 수 있도록 @JvmStatic 지정 */
        @JvmStatic
        fun init(context: Context, onInitCompleteListener: PlayBridgeOnInitCompleteListener) {
            PlayBridgeAdsImpl.init(context, onInitCompleteListener)
        }

        /** init() 이 성공적으로 완료되었는지 여부. false 이면 PlayBridgeBannerView 등 광고 API 가 동작하지 않는다. */
        @JvmStatic
        fun isInitialized(): Boolean = PlayBridgeAdsImpl.isInitialized
    }
}
