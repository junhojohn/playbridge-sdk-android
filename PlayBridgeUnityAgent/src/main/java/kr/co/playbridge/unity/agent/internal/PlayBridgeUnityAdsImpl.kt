package kr.co.playbridge.unity.agent.internal

import android.content.Context
import kr.co.playbridge.sdk.ads.PlayBridgeAds
import kr.co.playbridge.sdk.ads.PlayBridgeOnInitCompleteListener
import kr.co.playbridge.sdk.ads.PlayBridgeOnInitStatus
import kr.co.playbridge.unity.agent.api.PlayBridgeUnitOnInitCompleteListener

class PlayBridgeUnityAdsImpl private constructor(){
    companion object {
        fun init(context: Context, unityOnInitCompleteListener: PlayBridgeUnitOnInitCompleteListener) {
            PlayBridgeAds.init(context, object : PlayBridgeOnInitCompleteListener {
                override fun onComplete(status: PlayBridgeOnInitStatus?) {
//                    unityOnInitCompleteListener.onComplete()
                }
            })
        }
    }
}