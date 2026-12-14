package kr.co.playbridge.commonsdk.api.utils

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import kr.co.playbridge.commonsdk.api.IOnInitCompleteListener
import kr.co.playbridge.commonsdk.api.IOnInitStatus
import kr.co.playbridge.commonsdk.internal.viewmodels.DeviceInfoViewModel
import kr.co.playbridge.commonsdk.internal.viewmodels.ProcessViewModelStoreOwner

class CommonUtils private constructor() {

    companion object {

        /**
         * 광고 ID 를 조회해 초기화 결과를 알린다.
         * Activity 에 의존하지 않으므로 어떤 Context 를 넘겨도 내부에서 Application Context 로 처리한다.
         * 결과는 메인 스레드에서 한 번만 전달된다.
         */
        fun init(context: Context, bridgeListener: IOnInitCompleteListener) {
            val appContext = ContextUtils.resolveApplicationContext(context)
            // LiveData 의 observeForever 는 메인 스레드에서만 호출할 수 있다.
            runOnMainThread { observeDeviceInfoOnce(appContext, bridgeListener) }
        }

        private fun observeDeviceInfoOnce(appContext: Context, bridgeListener: IOnInitCompleteListener) {
            val viewModel = ViewModelProvider(ProcessViewModelStoreOwner)[DeviceInfoViewModel::class.java]

            // ViewModel 이 프로세스 수명을 따르므로 LiveData 에 이전 init 의 결과가 남아 있을 수 있다.
            // observeForever 는 등록 즉시(동기) 그 값을 전달하므로, 새 조회를 시작하기 전에 들어온 값은 무시한다.
            var isLoading = false
            val observer = object : Observer<String?> {
                override fun onChanged(value: String?) {
                    if (!isLoading) return
                    viewModel.deviceInfo.removeObserver(this)   // 첫 결과만 받고 바로 해제
                    LogUtil.d("deviceInfo: $value")
                    bridgeListener.onComplete(
                        if (value == null) IOnInitStatus.STATE_INIT_FAILURE else IOnInitStatus.STATE_INIT_SUCCESS
                    )
                }
            }
            viewModel.deviceInfo.observeForever(observer)
            isLoading = true
            viewModel.loadDeviceInfo(appContext)
        }

        private fun runOnMainThread(block: () -> Unit) {
            if (Looper.myLooper() == Looper.getMainLooper()) block()
            else Handler(Looper.getMainLooper()).post(block) // 백그라운드 호출 시 handler를 추가하여 main looper로 block을 실행하도록 전달한다.
        }
    }
}
