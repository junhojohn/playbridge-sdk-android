package kr.co.playbridge.commonsdk.api.utils

import android.content.Context
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import kr.co.playbridge.commonsdk.api.IOnInitCompleteListener
import kr.co.playbridge.commonsdk.api.IOnInitStatus
import kr.co.playbridge.commonsdk.internal.viewmodels.DeviceInfoViewModel

class CommonUtils private constructor() {

    companion object {

        fun init(context: Context, bridgeListener: IOnInitCompleteListener) {
            val viewModelStoreOwner = context as? ViewModelStoreOwner
                ?: throw IllegalArgumentException("context must be ViewModelStoreOwner (e.g. ComponentActivity)")
            val lifecycleOwner = context as? LifecycleOwner
                ?: throw IllegalArgumentException("context must be LifecycleOwner (e.g. ComponentActivity)")

            val viewModel = ViewModelProvider(viewModelStoreOwner)[DeviceInfoViewModel::class.java]
            viewModel.deviceInfo.observe(lifecycleOwner) { adId ->
                LogUtil.d("deviceInfo: $adId")
                bridgeListener.onComplete(
                    if (adId == null) IOnInitStatus.STATE_INIT_FAILURE else IOnInitStatus.STATE_INIT_SUCCESS
                )
            }
            viewModel.loadDeviceInfo(context)
        }
    }
}
