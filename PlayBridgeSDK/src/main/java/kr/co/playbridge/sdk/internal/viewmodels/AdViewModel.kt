package kr.co.playbridge.sdk.internal.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import io.reactivex.rxjava3.disposables.CompositeDisposable
import kr.co.playbridge.sdk.ads.PlayBridgeLogUtil
import kr.co.playbridge.sdk.internal.dto.ConfigDto
import kr.co.playbridge.sdk.internal.repository.AdRepository

internal class AdViewModel : ViewModel() {

    private val adRepository = AdRepository()
    private val disposables = CompositeDisposable()

    private val _configDto = MutableLiveData<ConfigDto>()
    val configDto: LiveData<ConfigDto> = _configDto

    fun loadConfigs() {
        PlayBridgeLogUtil.d("loadConfigs()")
        // load() 를 여러 번 호출해도 polling 구독이 중복되지 않도록 기존 구독을 먼저 해제
        stopLoading()
        disposables.add(
            adRepository.selectConfigs().subscribe(
                { configDto -> _configDto.value = configDto },
                { error ->
                    PlayBridgeLogUtil.e("selectConfigs() failed.", error)
                    _configDto.value = ConfigDto("", "")
                },
            )
        )
    }

    /**
     * 진행 중인 구독만 해제한다.
     * dispose() 와 달리 clear() 는 이후 다시 add() 할 수 있어 같은 ViewModel 로 재로드가 가능하다.
     */
    fun stopLoading() {
        PlayBridgeLogUtil.d("stopLoading()")
        disposables.clear()
    }

    override fun onCleared() {
        disposables.dispose()
    }
}
