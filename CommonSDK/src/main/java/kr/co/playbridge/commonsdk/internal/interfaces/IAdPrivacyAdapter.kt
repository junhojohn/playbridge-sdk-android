package kr.co.playbridge.commonsdk.internal.interfaces

import android.content.Context
import kr.co.playbridge.commonsdk.internal.dto.AdPrivacySettings

/**
 * 네트워크별 개인정보 설정 어댑터.
 * PlayBridgeSDK 가 넘겨준 AdPrivacySettings 를 자기 네트워크 SDK 의 설정으로 변환해 적용한다.
 */
interface IAdPrivacyAdapter {

    /** 설정이 바뀔 때마다 다시 호출될 수 있다. 호출될 때마다 전체 값을 덮어써서 적용한다. */
    fun applyPrivacySettings(context: Context, settings: AdPrivacySettings)
}
