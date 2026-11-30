package kr.co.playbridge.unity.agent.api

import android.content.Context
import kr.co.playbridge.unity.agent.internal.PlayBridgeUnityAdsImpl

class PlayBridgeUnityAds private constructor(){
    companion object {
        fun init(context: Context, unityOnInitCompleteListener: PlayBridgeUnitOnInitCompleteListener) {
            PlayBridgeUnityAdsImpl.init(context, unityOnInitCompleteListener)
        }
    }
}