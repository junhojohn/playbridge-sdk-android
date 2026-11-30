package kr.co.playbridge.unity.agent.api

import android.content.Context
import kr.co.playbridge.unity.agent.internal.PlayBridgeUnityAdsImpl

class PlayBridgeUnityAds private constructor() {
    companion object {
        /** Unity(C# AndroidJavaClass.CallStatic) 에서 정적 메서드로 호출할 수 있도록 @JvmStatic 지정 */
        @JvmStatic
        fun Init(context: Context, unityOnInitCompleteListener: PlayBridgeUnitOnInitCompleteListener) {
            PlayBridgeUnityAdsImpl.init(context, unityOnInitCompleteListener)
        }
    }
}
