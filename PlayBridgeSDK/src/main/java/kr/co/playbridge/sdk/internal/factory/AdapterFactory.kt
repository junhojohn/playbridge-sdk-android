package kr.co.playbridge.sdk.internal.factory

import kr.co.playbridge.commonsdk.internal.interfaces.IAdInspector
import kr.co.playbridge.commonsdk.internal.interfaces.IAdLoader
import kr.co.playbridge.commonsdk.internal.interfaces.IAdPrivacyAdapter
import kr.co.playbridge.sdk.ads.PlayBridgeLogUtil

internal enum class AdFormat { BANNER }

/**
 * 미디에이션 네트워크별 어댑터(광고 로더, Ad Inspector, 개인정보 설정 어댑터)를 리플렉션으로 생성한다.
 * 어댑터 AAR 은 매체 앱이 선택적으로 포함하므로 컴파일 시점 의존성 없이 클래스명으로 찾는다.
 * 새 네트워크/광고 형식은 아래 클래스명 맵에 추가한다.
 */
internal object AdapterFactory {

    const val NETWORK_ADMOB = "ADMOB"

    /** (네트워크, 광고 형식) → 광고 로더(IAdLoader) 클래스명 */
    private val loaderClassNames: Map<Pair<String, AdFormat>, String> = mapOf(
        (NETWORK_ADMOB to AdFormat.BANNER) to "kr.co.playbridge.admob.adapter.api.AdmobBannerViewLoader",
    )

    /** 네트워크 → Ad Inspector(IAdInspector) 클래스명 */
    private val inspectorClassNames: Map<String, String> = mapOf(
        NETWORK_ADMOB to "kr.co.playbridge.admob.adapter.api.AdmobAdInspector",
    )

    /** 네트워크 → 개인정보 설정 어댑터(IAdPrivacyAdapter) 클래스명 */
    private val privacyAdapterClassNames: Map<String, String> = mapOf(
        NETWORK_ADMOB to "kr.co.playbridge.admob.adapter.api.AdmobAdPrivacyAdapter",
    )

    /** @return 광고 로더. 지원하지 않는 네트워크/형식이거나 어댑터 AAR 이 앱에 없으면 null. */
    fun createLoader(network: String, format: AdFormat): IAdLoader? =
        newInstance(loaderClassNames[network.uppercase() to format], "$network $format loader")

    /** @return Ad Inspector. 지원하지 않는 네트워크이거나 어댑터 AAR 이 앱에 없으면 null. */
    fun createInspector(network: String): IAdInspector? =
        newInstance(inspectorClassNames[network.uppercase()], "$network inspector")

    /** @return 개인정보 설정 어댑터. 지원하지 않는 네트워크이거나 어댑터 AAR 이 앱에 없으면 null. */
    fun createPrivacyAdapter(network: String): IAdPrivacyAdapter? =
        newInstance(privacyAdapterClassNames[network.uppercase()], "$network privacy adapter")

    /** 리플렉션(기본 생성자)으로 생성한다. 클래스명이 없거나, 클래스가 없거나, 타입이 다르면 null. */
    private inline fun <reified T> newInstance(className: String?, label: String): T? {
        if (className == null) {
            PlayBridgeLogUtil.w("Unsupported adapter: $label")
            return null
        }
        return runCatching {
            Class.forName(className).getDeclaredConstructor().newInstance() as T
        }.onFailure { e ->
            // 어댑터 AAR 이 포함되지 않은 앱에서는 ClassNotFoundException 이 발생한다.
            PlayBridgeLogUtil.e("$label is not available. ($className)", e)
        }.getOrNull()
    }
}
