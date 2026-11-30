package kr.co.playbridge.unity.agent.api

import kr.co.playbridge.sdk.ads.PlayBridgeError

interface PlayBridgeUnityBannerViewListener {
    fun OnAdLoaded()

    fun OnAdLoadFailed(playBridgeError: PlayBridgeError)

    fun OnAdShowed()

    fun OnAdShowFailed(playBridgeError: PlayBridgeError)

    fun OnShowLandingScreen()

    fun OnCloseLandingScreen()

    fun OnTimeout(playBridgeError: PlayBridgeError)

    fun OnClickAd()
}