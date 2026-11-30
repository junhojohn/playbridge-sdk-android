package kr.co.playbridge.sdk.internal.impl

import android.content.Context
import kr.co.playbridge.commonsdk.api.IOnInitStatus
import kr.co.playbridge.commonsdk.api.utils.CommonUtils
import kr.co.playbridge.sdk.ads.PlayBridgeOnInitCompleteListener
import kr.co.playbridge.sdk.ads.PlayBridgeOnInitStatus

internal object PlayBridgeAdsImpl {

    fun init(context: Context, onInitCompleteListener: PlayBridgeOnInitCompleteListener) {
        CommonUtils.init(context) { status ->
            onInitCompleteListener.onComplete(
                if (status == IOnInitStatus.STATE_INIT_SUCCESS) {
                    PlayBridgeOnInitStatus.STATE_INIT_SUCCESS
                } else {
                    PlayBridgeOnInitStatus.STATE_INIT_FAILURE
                }
            )
        }
    }
}
