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
    }
}
