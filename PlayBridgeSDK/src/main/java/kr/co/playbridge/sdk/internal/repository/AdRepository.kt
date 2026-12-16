package kr.co.playbridge.sdk.internal.repository

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.core.Observable
import kr.co.playbridge.sdk.ads.PlayBridgeLogUtil
import kr.co.playbridge.sdk.internal.dto.ConfigDto
import kr.co.playbridge.sdk.internal.dto.MediationDto
import java.util.concurrent.TimeUnit

internal class AdRepository {

    /** 테스트용: 일정 주기로 설정 값을 방출한다. (interval 은 기본적으로 computation 스케줄러에서 동작) */
    fun selectConfigs(): Observable<ConfigDto> {
        PlayBridgeLogUtil.d("selectConfigs()")
        return Observable.interval(0L, CONFIG_POLLING_INTERVAL_MS, TimeUnit.MILLISECONDS)
            .map { tick ->
                ConfigDto(
                    mediaId = "TestMedia$tick",
                    placementUid = "TestPlacement$tick",
                    mediations = listOf(MediationDto("ADMOB")),
                )
            }
            .doOnNext { PlayBridgeLogUtil.d("doOnNext($it)") }
            .observeOn(AndroidSchedulers.mainThread())
    }

    private companion object {
        const val CONFIG_POLLING_INTERVAL_MS = 20_000L
    }
}
