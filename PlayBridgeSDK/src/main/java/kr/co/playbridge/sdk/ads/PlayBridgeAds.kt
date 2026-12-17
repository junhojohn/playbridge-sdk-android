package kr.co.playbridge.sdk.ads

import android.content.Context
import kr.co.playbridge.sdk.internal.impl.PlayBridgeAdsImpl
import kr.co.playbridge.sdk.internal.privacy.AdPrivacyAdapter

class PlayBridgeAds private constructor() {
    companion object {
        /** Java/Unity(C# AndroidJavaClass.CallStatic) 에서도 정적 메서드로 호출할 수 있도록 @JvmStatic 지정 */
        @JvmStatic
        fun init(context: Context, onInitCompleteListener: PlayBridgeOnInitCompleteListener) {
            PlayBridgeAdsImpl.init(context, onInitCompleteListener)
        }

        /** init() 이 성공적으로 완료되었는지 여부. false 이면 PlayBridgeBannerView 등 광고 API 가 동작하지 않는다. */
        @JvmStatic
        fun isInitialized(): Boolean = PlayBridgeAdsImpl.isInitialized

        @JvmStatic
        fun setAppVolume(context: Context, volume: Float) {
            PlayBridgeAdsImpl.setAppVolume(context, volume)
        }

        @JvmStatic
        fun setAppMuted(context: Context, isMuted: Boolean) {
            PlayBridgeAdsImpl.setAppMuted(context, isMuted)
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
        fun resetGdprConsentStatus(context: Context) {
            PlayBridgeAdsImpl.resetGdprConsentStatus(context)
        }
    }
}
