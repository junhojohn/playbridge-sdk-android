package kr.co.playbridge.unity.agent.internal

import android.content.Context
import kr.co.playbridge.sdk.ads.PlayBridgeAds
import kr.co.playbridge.unity.agent.api.PlayBridgeUnitOnInitCompleteListener

internal object PlayBridgeUnityAdsImpl {

    fun Init(context: Context, unityOnInitCompleteListener: PlayBridgeUnitOnInitCompleteListener) {
        PlayBridgeAds.init(context) { _ ->
            // TODO: PlayBridgeUnitOnInitCompleteListener 에 콜백 메서드를 정의한 뒤 전달
            //  unityOnInitCompleteListener.onComplete(...)
        }
    }

    fun IsInitialized(): Boolean = PlayBridgeAds.isInitialized()
}
