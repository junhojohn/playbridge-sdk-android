package kr.co.playbridge.sdk.internal.factory

import kr.co.playbridge.commonsdk.internal.interfaces.IAdLoader
import kr.co.playbridge.sdk.ads.PlayBridgeLogUtil

internal enum class AdFormat { BANNER }

/**
 * 미디에이션 네트워크와 광고 형식에 맞는 어댑터(IAdLoader)를 리플렉션으로 생성한다.
 * 어댑터 AAR 은 매체 앱이 선택적으로 포함하므로 컴파일 시점 의존성 없이 클래스명으로 찾는다.
 */
internal object AdLoaderFactory {

    const val NETWORK_ADMOB = "ADMOB"

    /** (네트워크, 광고 형식) → 어댑터 클래스명. 새 네트워크/형식은 여기에 추가한다. */
    private val loaderClassNames: Map<Pair<String, AdFormat>, String> = mapOf(
        (NETWORK_ADMOB to AdFormat.BANNER) to "kr.co.playbridge.admob.adapter.api.AdmobBannerViewLoader",
    )

    /**
     * @return 생성된 어댑터. 지원하지 않는 네트워크이거나 어댑터 AAR 이 앱에 없으면 null.
     */
    fun create(network: String, format: AdFormat): IAdLoader? {
        val className = loaderClassNames[network.uppercase() to format] ?: run {
            PlayBridgeLogUtil.w("Unsupported mediation: network=$network, format=$format")
            return null
        }
        return runCatching {
            Class.forName(className).getDeclaredConstructor().newInstance() as IAdLoader
        }.onFailure { e ->
            // 어댑터 AAR 이 포함되지 않은 앱에서는 ClassNotFoundException 이 발생한다.
            PlayBridgeLogUtil.e("$network adapter is not available. ($className)", e)
        }.getOrNull()
    }
}
