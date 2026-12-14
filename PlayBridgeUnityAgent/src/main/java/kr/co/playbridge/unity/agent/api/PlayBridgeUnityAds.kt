package kr.co.playbridge.unity.agent.api

import android.content.Context
import kr.co.playbridge.unity.agent.internal.PlayBridgeUnityAdsImpl

class PlayBridgeUnityAds private constructor() {
    companion object {
        /** Unity(C# AndroidJavaClass.CallStatic) 에서 정적 메서드로 호출할 수 있도록 @JvmStatic 지정 */
        @JvmStatic
        fun Init(context: Context, unityOnInitCompleteListener: PlayBridgeUnitOnInitCompleteListener) {
            PlayBridgeUnityAdsImpl.Init(context, unityOnInitCompleteListener)
        }

        /**
         * PlayBridgeAds.init() 이 성공적으로 완료되었는지 여부. false 이면 배너 등 광고 API 가 동작하지 않는다.
         * C#: playBridgeUnityAdsClass.CallStatic<bool>("IsInitialized");
         */
        @JvmStatic
        fun IsInitialized(): Boolean = PlayBridgeUnityAdsImpl.IsInitialized()
    }
}
