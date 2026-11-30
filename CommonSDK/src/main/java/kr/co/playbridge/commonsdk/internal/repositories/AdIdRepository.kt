package kr.co.playbridge.commonsdk.internal.repositories

import android.content.Context
import com.google.android.gms.ads.identifier.AdvertisingIdClient
import com.google.android.gms.appset.AppSet
import com.google.android.gms.tasks.Tasks
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.core.Single
import io.reactivex.rxjava3.schedulers.Schedulers

internal class AdIdRepository {

    /**
     * GAID 를 조회하고, 광고 추적이 제한됐거나 GAID 가 없으면 App Set ID 로 대체한다.
     * 조회는 io 스레드, 결과 전달은 메인 스레드에서 이뤄진다.
     */
    fun getAdvertisingIdOrAppSetId(context: Context): Single<String> =
        Single.fromCallable {
            val info = AdvertisingIdClient.getAdvertisingIdInfo(context)
            val gaid = info.id
            if (info.isLimitAdTrackingEnabled || gaid == null || gaid == ZEROED_GAID) {
                // io 스레드에서 실행되므로 블로킹 대기 가능
                Tasks.await(AppSet.getClient(context).appSetIdInfo).id
            } else {
                gaid
            }
        }
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())

    private companion object {
        const val ZEROED_GAID = "00000000-0000-0000-0000-000000000000"
    }
}
