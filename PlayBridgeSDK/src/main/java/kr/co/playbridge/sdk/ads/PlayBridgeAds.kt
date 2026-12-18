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

        /** 저장된 테스트 기기 ID 목록. 없으면 빈 목록. */
        @JvmStatic
        fun getTestDeviceIdentifiers(context: Context) : List<String> {
            return PlayBridgeAdsImpl.getTestDeviceIdentifiers(context)
        }

        @JvmStatic
        fun setManualGdprConsent(context: Context, hasConsent : Boolean) {
            PlayBridgeAdsImpl.setManualGdprConsent(context, hasConsent)
        }

        /**
         * 수동 동의 값. 설정한 적이 없거나 clearManualGdprConsent() 를 호출했으면 false.
         * false 가 "거부"인지 "미설정"인지는 hasManualGdprConsent() 로 확인한다.
         */
        @JvmStatic
        fun getManualGdprConsent(context: Context) : Boolean {
            return PlayBridgeAdsImpl.getManualGdprConsent(context)
        }

        /** setManualGdprConsent() 로 수동 동의 값을 설정했는지 여부 */
        @JvmStatic
        fun hasManualGdprConsent(context: Context) : Boolean {
            return PlayBridgeAdsImpl.hasManualGdprConsent(context)
        }

        /** 수동 동의 값을 지운다. 이후에는 UMP 동의 결과를 사용한다. */
        @JvmStatic
        fun clearManualGdprConsent(context: Context) {
            PlayBridgeAdsImpl.clearManualGdprConsent(context)
        }

        @JvmStatic
        fun requestUmpGdprConsent(context: Context, playBridgeUmpGdprConsentListener: PlayBridgeGdprConsentListener) {
            PlayBridgeAdsImpl.requestUmpGdprConsent(context, playBridgeUmpGdprConsentListener)
        }

        @JvmStatic
        fun getUmpGdprConsentStatus(context: Context) : PlayBridgeUmpGdprConsentStatus {
            return PlayBridgeAdsImpl.getUmpGdprConsentStatus(context)
        }

        @JvmStatic
        fun resetUmpGdprConsent(context: Context) {
            PlayBridgeAdsImpl.resetUmpGdprConsent(context)
        }

        /**
         * 개인화 광고 허용 여부(최종 결과). 수동 동의 값이 있으면 그 값, 없으면 UMP 동의 결과를 사용한다.
         * 둘 다 없으면 false. 결정되었는지는 isPersonalizedAdsConsentDetermined() 로 확인한다.
         * (조회용 값이다. 결정되지 않은 상태를 네트워크에 "거부"로 전달하지는 않는다)
         */
        @JvmStatic
        fun isPersonalizedAdsAllowed(context: Context) : Boolean {
            return PlayBridgeAdsImpl.isPersonalizedAdsAllowed(context)
        }

        /** 수동 동의 값 또는 UMP 동의 결과가 있어서 개인화 광고 허용 여부가 결정되었는지 */
        @JvmStatic
        fun isPersonalizedAdsConsentDetermined(context: Context) : Boolean {
            return PlayBridgeAdsImpl.isPersonalizedAdsConsentDetermined(context)
        }
    }
}
