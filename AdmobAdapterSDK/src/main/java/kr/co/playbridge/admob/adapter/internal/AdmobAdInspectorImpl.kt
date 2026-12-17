package kr.co.playbridge.admob.adapter.internal

import android.content.Context
import com.google.android.gms.ads.AdInspectorError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.OnAdInspectorClosedListener
import kr.co.playbridge.commonsdk.api.utils.LogUtil
import kr.co.playbridge.commonsdk.internal.interfaces.IAdInspector
import kr.co.playbridge.commonsdk.internal.interfaces.IAdInspectorListener

class AdmobAdInspectorImpl : IAdInspector {

    private companion object {
        private val TAG = AdmobAdInspectorImpl::class.simpleName
    }

    init {
        trace("<init>")
    }

    override fun openAdInspector(
        context: Context?,
        adInspectorListener: IAdInspectorListener?
    ) {
        trace("openAdInspector")

        if (context == null || adInspectorListener == null) {
            return
        }

        MobileAds.openAdInspector(context, object : OnAdInspectorClosedListener {
            override fun onAdInspectorClosed(adInspectorError: AdInspectorError?) {
                if (adInspectorError != null) {
                    trace("AdInspector open error code: ${adInspectorError.code}, error message: ${adInspectorError.message}")
                    adInspectorListener.onAdInspectorClosed(
                        adInspectorError.code,
                        adInspectorError.message
                    )
                    return
                }

                // 성공/닫힘 케이스도 상위로 전달(규약: code=0, message="OK")
                adInspectorListener.onAdInspectorClosed(0, "OK")
            }
        })
    }

    private fun trace(method: String) = LogUtil.d("${AdmobAdInspectorImpl.Companion.TAG}.$method()")
}