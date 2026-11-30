package kr.co.playbridge.admob.adapter.internal

import android.app.Activity
import android.content.Context
import kr.co.playbridge.commonsdk.api.IOnInitCompleteListener
import kr.co.playbridge.commonsdk.api.IOnInitStatus
import kr.co.playbridge.commonsdk.api.utils.LogUtil
import kr.co.playbridge.commonsdk.internal.dto.AdRequestInfo
import kr.co.playbridge.commonsdk.internal.interfaces.IAdLoader
import kr.co.playbridge.commonsdk.internal.interfaces.IAdLoaderListener

internal class AdmobBannerViewLoaderImpl : IAdLoader {

    private companion object {
        // R8 난독화 후에도 로그에서 알아볼 수 있도록 클래스명 대신 고정 문자열 사용
        private val TAG = AdmobBannerViewLoaderImpl::class.simpleName
    }

    init {
        trace("<init>")
    }

    override fun init(
        context: Context,
        iOnInitCompleteListener: IOnInitCompleteListener,
        adRequestInfo: AdRequestInfo
    ) {
        trace("init")
        iOnInitCompleteListener.onComplete(IOnInitStatus.STATE_INIT_SUCCESS)
    }

    override fun load(
        activity: Activity,
        iAdLoaderListener: IAdLoaderListener,
        adRequestInfo: AdRequestInfo
    ) {
        trace("load")
        // TODO: Admob 배너 로드 연동. 실패 시 AdErrorTypeSpec 구현체로 onLoadAdFailed() 를 호출한다.
        iAdLoaderListener.onLoadAdSuccess()
    }

    override fun show(activity: Activity, iAdLoaderListener: IAdLoaderListener, adRequestInfo: AdRequestInfo) =
        trace("show")

    override fun clear(activity: Activity, iAdLoaderListener: IAdLoaderListener, adRequestInfo: AdRequestInfo) =
        trace("clear")

    override fun resume(activity: Activity, iAdLoaderListener: IAdLoaderListener, adRequestInfo: AdRequestInfo) =
        trace("resume")

    override fun pause(activity: Activity, iAdLoaderListener: IAdLoaderListener, adRequestInfo: AdRequestInfo) =
        trace("pause")

    override fun cancel(activity: Activity, iAdLoaderListener: IAdLoaderListener, adRequestInfo: AdRequestInfo) =
        trace("cancel")

    override fun destroy(activity: Activity, iAdLoaderListener: IAdLoaderListener, adRequestInfo: AdRequestInfo) =
        trace("destroy")

    private fun trace(method: String) = LogUtil.d("$TAG.$method()")

}
