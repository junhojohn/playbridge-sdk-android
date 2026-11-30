package kr.co.playbridge.admob.adapter.api

import kr.co.playbridge.admob.adapter.internal.AdmobBannerViewLoaderImpl
import kr.co.playbridge.commonsdk.internal.interfaces.IAdLoader

/**
 * PlayBridgeSDK 가 리플렉션(기본 생성자)으로 생성하는 진입점.
 * IAdLoader 의 모든 메서드를 내부 구현체에 그대로 위임한다. (Kotlin class delegation)
 */
class AdmobBannerViewLoader : IAdLoader by AdmobBannerViewLoaderImpl()
