package kr.co.playbridge.commonsdk.internal.viewmodels

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import io.reactivex.rxjava3.disposables.CompositeDisposable
import kr.co.playbridge.commonsdk.api.utils.LogUtil
import kr.co.playbridge.commonsdk.internal.repositories.AdIdRepository

internal class DeviceInfoViewModel : ViewModel() {

    private val adIdRepository = AdIdRepository()
    private val disposables = CompositeDisposable()

    private val _deviceInfo = MutableLiveData<String?>()

    /** 광고 ID(GAID 또는 App Set ID). 조회에 실패하면 null. */
    val deviceInfo: LiveData<String?> = _deviceInfo

    fun loadDeviceInfo(context: Context) {
        disposables.add(
            adIdRepository.getAdvertisingIdOrAppSetId(context.applicationContext)
                .subscribe(
                    { adId -> _deviceInfo.value = adId },
                    { error ->
                        LogUtil.w("Failed to get advertising id: ${error.message}")
                        _deviceInfo.value = null
                    },
                )
        )
    }

    override fun onCleared() {
        disposables.dispose()
    }
}
