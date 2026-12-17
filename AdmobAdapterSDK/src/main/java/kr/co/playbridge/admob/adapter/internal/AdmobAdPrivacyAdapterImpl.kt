package kr.co.playbridge.admob.adapter.internal

import android.content.Context
import com.google.android.gms.ads.MobileAds
import kr.co.playbridge.commonsdk.api.utils.AdPrivacyUtils
import kr.co.playbridge.commonsdk.api.utils.LogUtil
import kr.co.playbridge.commonsdk.internal.interfaces.IAdPrivacyAdapter

class AdmobAdPrivacyAdapterImpl : IAdPrivacyAdapter {
    private companion object {
        private val TAG = AdmobAdPrivacyAdapterImpl::class.simpleName
    }

    init {
        trace("<init>")
    }

    override fun applyPrivacySettings(
        context: Context,
        adPrivacyUtils: AdPrivacyUtils
    ) {
        val requestConfigBuilder = MobileAds.getRequestConfiguration().toBuilder()
    }

    private fun trace(method: String) = LogUtil.d("${AdmobAdPrivacyAdapterImpl.Companion.TAG}.$method()")
}