package kr.co.playbridge.sdk.ads

import android.content.Context
import kr.co.playbridge.sdk.internal.impl.PlayBridgeAdsImpl
import kr.co.playbridge.sdk.internal.privacy.AdPrivacyAdapter

class PlayBridgeAds private constructor() {
    companion object {
        /**
         * TFUA(Tag For Under Age of Consent: 동의 연령 미만 사용자 태그) 상수.
         * setTagForUnderAgeOfConsent() 호출 시 아래 값을 사용한다.
         */
        const val TAG_FOR_UNDER_AGE_OF_CONSENT_UNSPECIFIED: Int = AdPrivacyAdapter.TAG_FOR_UNDER_AGE_OF_CONSENT_UNSPECIFIED

        const val TAG_FOR_UNDER_AGE_OF_CONSENT_FALSE: Int = AdPrivacyAdapter.TAG_FOR_UNDER_AGE_OF_CONSENT_FALSE

        const val TAG_FOR_UNDER_AGE_OF_CONSENT_TRUE: Int = AdPrivacyAdapter.TAG_FOR_UNDER_AGE_OF_CONSENT_TRUE

        /**
         * AdMob 광고 콘텐츠 등급 한도(Max Ad Content Rating) 상수.
         * setMaxAdContentRating() 호출 시 아래 값을 사용한다.
         */
        const val MAX_AD_CONTENT_RATING_G: String = AdPrivacyAdapter.MAX_AD_CONTENT_RATING_G

        const val MAX_AD_CONTENT_RATING_PG: String = AdPrivacyAdapter.MAX_AD_CONTENT_RATING_PG

        const val MAX_AD_CONTENT_RATING_T: String = AdPrivacyAdapter.MAX_AD_CONTENT_RATING_T

        const val MAX_AD_CONTENT_RATING_MA: String = AdPrivacyAdapter.MAX_AD_CONTENT_RATING_MA

        /** Java/Unity(C# AndroidJavaClass.CallStatic) 에서도 정적 메서드로 호출할 수 있도록 @JvmStatic 지정 */
        @JvmStatic
        fun init(context: Context, onInitCompleteListener: PlayBridgeOnInitCompleteListener) {
            PlayBridgeAdsImpl.init(context, onInitCompleteListener)
        }

        /** init() 이 성공적으로 완료되었는지 여부. false 이면 PlayBridgeBannerView 등 광고 API 가 동작하지 않는다. */
        @JvmStatic
        fun isInitialized(): Boolean = PlayBridgeAdsImpl.isInitialized

        @JvmStatic
        fun setAppVolume(volume: Float) {
            PlayBridgeAdsImpl.setAppVolume(volume)
        }

        @JvmStatic
        fun setAppMuted(isMuted: Boolean) {
            PlayBridgeAdsImpl.setAppMuted( isMuted)
        }

        @JvmStatic
        fun isAppMuted() : Boolean {
            return PlayBridgeAdsImpl.isAppMuted()
        }

        @JvmStatic
        fun openAdInspector(context: Context, playBridgeAdInspectorCloseListener: PlayBridgeAdInspectorCloseListener) {
            PlayBridgeAdsImpl.openAdInspector(context, playBridgeAdInspectorCloseListener)
        }

        @JvmStatic
        fun setCoppa(context: Context, isChildDirected : Boolean) {
            PlayBridgeAdsImpl.setCoppa(context, isChildDirected)
        }

        @JvmStatic
        fun isCoppaApplied(context: Context) : Boolean {
            return PlayBridgeAdsImpl.isCoppaApplied(context)
        }

        @JvmStatic
        fun setTagForUnderAgeOfConsent(context: Context, tag : Int) {
            PlayBridgeAdsImpl.setTagForUnderAgeOfConsent(context, tag)
        }

        @JvmStatic
        fun getTagForUnderAgeOfConsent(context: Context) : Int {
            return PlayBridgeAdsImpl.getTagForUnderAgeOfConsent(context)
        }

        @JvmStatic
        fun setMaxAdContentRating(context: Context, rating : String) {
            PlayBridgeAdsImpl.setMaxAdContentRating(context, rating)
        }

        @JvmStatic
        fun getMaxAdContentRating(context: Context) : String {
            return PlayBridgeAdsImpl.getMaxAdContentRating(context)
        }

        @JvmStatic
        fun setTestDeviceIdentifiers(context: Context, testDeviceIds : List<String>) {
            PlayBridgeAdsImpl.setTestDeviceIdentifiers(context, testDeviceIds)
        }

        @JvmStatic
        fun setGdpr(context: Context, hasConsent : Boolean) {
            PlayBridgeAdsImpl.setGdpr(context, hasConsent)
        }

        @JvmStatic
        fun getGdpr(context: Context) : Boolean {
            return PlayBridgeAdsImpl.getGdpr(context)
        }

        @JvmStatic
        fun getConsentStatus(context: Context) : PlayBridgeConsentStatus {
            return PlayBridgeAdsImpl.getConsentStatus(context)
        }

        @JvmStatic
        fun resetGdprConsentStatus(context: Context) {
            PlayBridgeAdsImpl.resetGdprConsentStatus(context)
        }
    }
}
