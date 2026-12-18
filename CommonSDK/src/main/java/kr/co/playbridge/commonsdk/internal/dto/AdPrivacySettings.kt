package kr.co.playbridge.commonsdk.internal.dto

/**
 * 매체가 설정한 개인정보 관련 값. PlayBridgeSDK 가 저장된 값으로 만들어 각 네트워크의 IAdPrivacyAdapter 에 넘긴다.
 * 어댑터는 Preference 를 직접 읽지 않고, 이 값을 자기 네트워크 SDK 의 설정으로 변환해 적용만 한다.
 * (광고 로드의 AdRequestInfo 와 같은 방식)
 *
 * @param isChildDirected COPPA 아동 대상 여부. null 이면 미지정.
 * @param tagForUnderAgeOfConsent TFUA 값. TAG_FOR_UNDER_AGE_OF_CONSENT_* 중 하나.
 * @param maxAdContentRating 광고 콘텐츠 등급 한도. MAX_AD_CONTENT_RATING_* 중 하나. null 이면 미지정.
 * @param hasPersonalizedConsent 개인화 광고 동의 여부. null 이면 미지정.
 *   TODO: GDPR 적용 방식(UMP / 광고 요청별 npa)이 정해지면 사용한다. 지금은 어댑터에서 사용하지 않는다.
 * @param testDeviceIds 테스트 기기 ID 목록. 각 네트워크가 테스트 광고를 내보낼 기기. 없으면 빈 목록.
 */
data class AdPrivacySettings(
    val isChildDirected: Boolean?,
    val tagForUnderAgeOfConsent: Int,
    val maxAdContentRating: String?,
    val hasPersonalizedConsent: Boolean?,
    val testDeviceIds: List<String> = emptyList(),
) {
    /** 값의 기준. PlayBridgeSDK 의 공개 상수(PlayBridgeAds)와 어댑터의 변환이 모두 이 값을 사용한다. */
    companion object {
        const val TAG_FOR_UNDER_AGE_OF_CONSENT_UNSPECIFIED: Int = 0
        const val TAG_FOR_UNDER_AGE_OF_CONSENT_FALSE: Int = 1
        const val TAG_FOR_UNDER_AGE_OF_CONSENT_TRUE: Int = 2

        const val MAX_AD_CONTENT_RATING_G: String = "G"
        const val MAX_AD_CONTENT_RATING_PG: String = "PG"
        const val MAX_AD_CONTENT_RATING_T: String = "T"
        const val MAX_AD_CONTENT_RATING_MA: String = "MA"
    }
}
