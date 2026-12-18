package kr.co.playbridge.admob.adapter.internal

import android.content.Context
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import kr.co.playbridge.commonsdk.api.utils.LogUtil
import kr.co.playbridge.commonsdk.internal.dto.AdPrivacySettings
import kr.co.playbridge.commonsdk.internal.interfaces.IAdPrivacyAdapter

/**
 * PlayBridge 개인정보 설정(AdPrivacySettings)을 AdMob RequestConfiguration 으로 변환해 적용한다.
 * 이미 설정된 다른 값(테스트 기기 등)은 유지하도록 현재 설정에서 toBuilder() 로 시작한다.
 */
class AdmobAdPrivacyAdapterImpl : IAdPrivacyAdapter {
    private companion object {
        private val TAG = AdmobAdPrivacyAdapterImpl::class.simpleName
    }

    init {
        trace("<init>")
    }

    override fun applyPrivacySettings(context: Context, settings: AdPrivacySettings) {
        trace("applyPrivacySettings($settings)")
        val requestConfiguration = MobileAds.getRequestConfiguration().toBuilder()
            .setTagForChildDirectedTreatment(toAdmobChildDirected(settings.isChildDirected))
            .setTagForUnderAgeOfConsent(toAdmobUnderAgeOfConsent(settings.tagForUnderAgeOfConsent))
            .setMaxAdContentRating(toAdmobMaxAdContentRating(settings.maxAdContentRating))
            .setTestDeviceIds(settings.testDeviceIds)
            .build()
        // TODO: settings.hasPersonalizedConsent 는 GDPR 적용 방식이 정해지면 반영한다.
        //  (RequestConfiguration 에는 GDPR 항목이 없음)
        MobileAds.setRequestConfiguration(requestConfiguration)
    }

    private fun toAdmobChildDirected(isChildDirected: Boolean?): Int = when (isChildDirected) {
        true -> RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE
        false -> RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_FALSE
        null -> RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_UNSPECIFIED
    }

    private fun toAdmobUnderAgeOfConsent(tag: Int): Int = when (tag) {
        AdPrivacySettings.TAG_FOR_UNDER_AGE_OF_CONSENT_TRUE -> RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_TRUE
        AdPrivacySettings.TAG_FOR_UNDER_AGE_OF_CONSENT_FALSE -> RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_FALSE
        else -> RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_UNSPECIFIED
    }

    private fun toAdmobMaxAdContentRating(rating: String?): String = when (rating) {
        AdPrivacySettings.MAX_AD_CONTENT_RATING_G -> RequestConfiguration.MAX_AD_CONTENT_RATING_G
        AdPrivacySettings.MAX_AD_CONTENT_RATING_PG -> RequestConfiguration.MAX_AD_CONTENT_RATING_PG
        AdPrivacySettings.MAX_AD_CONTENT_RATING_T -> RequestConfiguration.MAX_AD_CONTENT_RATING_T
        AdPrivacySettings.MAX_AD_CONTENT_RATING_MA -> RequestConfiguration.MAX_AD_CONTENT_RATING_MA
        else -> RequestConfiguration.MAX_AD_CONTENT_RATING_UNSPECIFIED
    }

    private fun trace(method: String) = LogUtil.d("$TAG.$method")
}
