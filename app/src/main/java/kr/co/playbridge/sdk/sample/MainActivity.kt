package kr.co.playbridge.sdk.sample

import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kr.co.playbridge.sdk.ads.PlayBridgeAdRequest
import kr.co.playbridge.sdk.ads.PlayBridgeAds
import kr.co.playbridge.sdk.ads.PlayBridgeBannerView
import kr.co.playbridge.sdk.ads.PlayBridgeBannerViewListener
import kr.co.playbridge.sdk.ads.PlayBridgeError
import kr.co.playbridge.sdk.ads.PlayBridgeLogUtil

class MainActivity : AppCompatActivity() {

    private lateinit var playBridgeBannerView: PlayBridgeBannerView

    private val bannerListener = object : PlayBridgeBannerViewListener {
        override fun onAdLoaded() = PlayBridgeLogUtil.d("onAdLoaded()")
        override fun onAdLoadFailed(playBridgeError: PlayBridgeError) = PlayBridgeLogUtil.d("onAdLoadFailed($playBridgeError)")
        override fun onAdShowed() = PlayBridgeLogUtil.d("onAdShowed()")
        override fun onAdShowFailed(playBridgeError: PlayBridgeError) = PlayBridgeLogUtil.d("onAdShowFailed($playBridgeError)")
        override fun onShowLandingScreen() = PlayBridgeLogUtil.d("onShowLandingScreen()")
        override fun onCloseLandingScreen() = PlayBridgeLogUtil.d("onCloseLandingScreen()")
        override fun onTimeout(playBridgeError: PlayBridgeError) = PlayBridgeLogUtil.d("onTimeout($playBridgeError)")
        override fun onClickAd() = PlayBridgeLogUtil.d("onClickAd()")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        PlayBridgeLogUtil.setLogLevel(PlayBridgeLogUtil.Companion.LogLevel.Verbose)
        PlayBridgeLogUtil.d("debug")
        PlayBridgeLogUtil.e("error")
        PlayBridgeLogUtil.w("warn")
        PlayBridgeLogUtil.i("info")

        playBridgeBannerView = PlayBridgeBannerView(this).also { banner ->
            banner.setPlayBridgeBannerViewListener(bannerListener)
            findViewById<ConstraintLayout>(R.id.main).addView(banner)
        }

        findViewById<Button>(R.id.btn_load).setOnClickListener {
            val adRequest = PlayBridgeAdRequest.Builder()
                .setPlacementUid(SAMPLE_PLACEMENT_UID)
                .setPlacementName(SAMPLE_PLACEMENT_NAME)
                .setPublisherUid(SAMPLE_PUBLISHER_UID)
                .build()
            playBridgeBannerView.load(adRequest)
        }
        findViewById<Button>(R.id.btn_show).setOnClickListener { playBridgeBannerView.show() }
        findViewById<Button>(R.id.btn_destroy).setOnClickListener { playBridgeBannerView.destroy() }

        PlayBridgeAds.init(this) { status ->
            PlayBridgeLogUtil.d("init finish with ${status?.statusCode}, ${status?.statusMessage}")
        }
    }

    override fun onDestroy() {
        if (::playBridgeBannerView.isInitialized) playBridgeBannerView.destroy()
        super.onDestroy()
    }

    private companion object {
        // TODO: 실제 발급받은 값으로 교체
        const val SAMPLE_PLACEMENT_UID = "sample-placement-uid"
        const val SAMPLE_PLACEMENT_NAME = "sample-banner"
        const val SAMPLE_PUBLISHER_UID = "sample-publisher-uid"
    }
}
