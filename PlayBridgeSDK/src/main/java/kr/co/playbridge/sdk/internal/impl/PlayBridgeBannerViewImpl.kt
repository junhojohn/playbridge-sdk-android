package kr.co.playbridge.sdk.internal.impl

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import kr.co.playbridge.commonsdk.api.utils.ContextUtils
import kr.co.playbridge.commonsdk.internal.dto.AdErrorTypeSpec
import kr.co.playbridge.commonsdk.internal.dto.AdRequestInfo
import kr.co.playbridge.commonsdk.internal.interfaces.IAdLoader
import kr.co.playbridge.commonsdk.internal.interfaces.IAdLoaderListener
import kr.co.playbridge.sdk.R
import kr.co.playbridge.sdk.ads.PlayBridgeAdRequest
import kr.co.playbridge.sdk.ads.PlayBridgeBannerView
import kr.co.playbridge.sdk.ads.PlayBridgeBannerViewListener
import kr.co.playbridge.sdk.ads.PlayBridgeError
import kr.co.playbridge.sdk.ads.PlayBridgeLogUtil
import kr.co.playbridge.sdk.internal.dto.ConfigDto
import kr.co.playbridge.sdk.internal.viewmodels.AdViewModel
import org.json.JSONObject

internal class PlayBridgeBannerViewImpl(
    private val context: Context,
    private val playBridgeBannerView: PlayBridgeBannerView,
) : View.OnLayoutChangeListener {

    /** 매체가 리스너를 설정하기 전에 콜백이 와도 크래시하지 않도록 nullable 로 둔다. */
    private var listener: PlayBridgeBannerViewListener? = null

    private var adViewModel: AdViewModel? = null

    /** context 에서 찾은 ComponentActivity. ViewModel 과 Admob 로드에 사용한다. */
    private var hostActivity: ComponentActivity? = null

    /** 가장 최근 load() 에 전달된 광고 요청 정보. load() 시점의 값을 그대로 사용한다. */
    private var adRequest: PlayBridgeAdRequestImpl? = null
    private var showCount = 0
    private var isDestroyed = false

    private val tvCnt: TextView

    private val configObserver = Observer<ConfigDto> { configDto ->
        PlayBridgeLogUtil.d("config: $configDto")
        loadAdmobBanner()
    }

    private val adLoaderListener = object : IAdLoaderListener {
        override fun onLoadAdSuccess() {
            listener?.onAdLoaded()
        }

        override fun onLoadAdFailed(adErrorTypeSpec: AdErrorTypeSpec) {
            listener?.onAdLoadFailed(PlayBridgeError.from(adErrorTypeSpec))
        }

        override fun onLoadAdDiagnostics(adResponseInfo: JSONObject) {
            PlayBridgeLogUtil.d("diagnostics: $adResponseInfo")
        }

        override fun onShowAdSuccess() {
            listener?.onAdShowed()
        }

        override fun onShowAdFailed(adErrorTypeSpec: AdErrorTypeSpec) {
            listener?.onAdShowFailed(PlayBridgeError.from(adErrorTypeSpec))
        }

        override fun onClickAd() {
            listener?.onClickAd()
        }

        override fun onCloseAd() {
            listener?.onCloseLandingScreen()
        }

        override fun onTimeoutAd(adErrorTypeSpec: AdErrorTypeSpec) {
            listener?.onTimeout(PlayBridgeError.from(adErrorTypeSpec))
        }

        // 배너에는 리워드/확장 콜백이 없다. TODO() 는 호출되는 순간 크래시하므로 로그만 남긴다.
        override fun onUserRewarded(rewardType: String, rewardAmount: Int, extension: Map<String, Any>) {
            PlayBridgeLogUtil.d("onUserRewarded($rewardType, $rewardAmount) is not supported for banner.")
        }

        override fun extension(extension: Map<String, Any>) {
            PlayBridgeLogUtil.d("extension($extension) is not supported for banner.")
        }
    }

    init {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.playbridge_banner_view, playBridgeBannerView, false)
        tvCnt = view.findViewById(R.id.tv_cnt)

        with(playBridgeBannerView) {
            addView(view)
            layoutParams = RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ).apply { addRule(RelativeLayout.CENTER_HORIZONTAL) }
            addOnLayoutChangeListener(this@PlayBridgeBannerViewImpl)
        }
    }

    fun load(adRequest: PlayBridgeAdRequest) {
        PlayBridgeLogUtil.d("load($adRequest)")
        if (isDestroyed) {
            PlayBridgeLogUtil.w("load() called after destroy().")
            return
        }
        if (!PlayBridgeAdsImpl.isInitialized) {
            PlayBridgeLogUtil.e("PlayBridgeAds.init() must be completed before load().")
            listener?.onAdLoadFailed(PlayBridgeError.ERROR_100)
            return
        }
        this.adRequest = adRequest.impl
        val viewModel = adViewModel ?: createViewModel()?.also { adViewModel = it } ?: run {
            // 일반 android.app.Activity 이거나 Activity 를 찾을 수 없는 Context
            listener?.onAdLoadFailed(PlayBridgeError.ERROR_100)
            return
        }
        viewModel.loadConfigs()
    }

    /** ViewModel 획득과 observer 등록은 한 번만 한다. (load() 마다 등록하면 콜백이 중복 호출됨) */
    private fun createViewModel(): AdViewModel? {
        val activity = ContextUtils.findComponentActivity(context) ?: return null
        hostActivity = activity
        return ViewModelProvider(activity)[AdViewModel::class.java].also {
            it.configDto.observe(activity, configObserver)
        }
    }

    private fun loadAdmobBanner() {
        val activity = hostActivity ?: run {
            PlayBridgeLogUtil.e("hostActivity is null.")
            listener?.onAdLoadFailed(PlayBridgeError.ERROR_100)
            return
        }
        val loader = runCatching {
            Class.forName(ADMOB_BANNER_LOADER_CLASS).getDeclaredConstructor().newInstance() as IAdLoader
        }.getOrElse { e ->
            // Admob 어댑터 AAR 이 포함되지 않은 앱에서는 ClassNotFoundException 이 발생한다.
            PlayBridgeLogUtil.e("Admob adapter is not available.", e)
            listener?.onAdLoadFailed(PlayBridgeError.ERROR_500)
            return
        }
        val adRequest = this.adRequest ?: run {
            PlayBridgeLogUtil.e("adRequest is null. load(adRequest) must be called first.")
            listener?.onAdLoadFailed(PlayBridgeError.ERROR_100)
            return
        }
        // TODO: AdRequestInfo(CommonSDK)에 값을 주입할 수단(생성자/setter)이 생기면
        //  adRequest.placementUid / placementName / publisherUid 를 매핑한다.
        PlayBridgeLogUtil.d("loadAdmobBanner with $adRequest")
        val adRequestInfo = AdRequestInfo()
        loader.init(context, { status ->
            PlayBridgeLogUtil.d("adapter init: $status")
            loader.load(activity, adLoaderListener, adRequestInfo)
        }, adRequestInfo)
    }

    fun show() {
        PlayBridgeLogUtil.d("show()")
        if (!PlayBridgeAdsImpl.isInitialized) {
            PlayBridgeLogUtil.e("PlayBridgeAds.init() must be completed before show().")
            listener?.onAdShowFailed(PlayBridgeError.ERROR_100)
            return
        }
        runCatching { tvCnt.text = "${++showCount}" }
            .onSuccess { listener?.onAdShowed() }
            .onFailure { e ->
                PlayBridgeLogUtil.e("Internal error occurred.", e)
                listener?.onAdShowFailed(PlayBridgeError.ERROR_200)
            }
    }

    fun setPlayBridgeBannerViewListener(listener: PlayBridgeBannerViewListener) {
        this.listener = listener
    }

    fun destroy() {
        if (isDestroyed) return     // 버튼 + onDestroy 등 중복 호출 방지
        isDestroyed = true
        PlayBridgeLogUtil.d("destroy()")

        adViewModel?.run {
            configDto.removeObserver(configObserver)
            stopLoading()
        }
        adViewModel = null
        hostActivity = null
        adRequest = null
        listener = null

        playBridgeBannerView.removeOnLayoutChangeListener(this)
        playBridgeBannerView.removeAllViews()
        // playBridgeBannerView.destroy() 는 다시 impl.destroy() 를 호출하므로 여기서 부르면 무한 재귀 발생
    }

    override fun onLayoutChange(
        v: View?,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        oldLeft: Int,
        oldTop: Int,
        oldRight: Int,
        oldBottom: Int,
    ) {
        PlayBridgeLogUtil.d("onLayoutChange")
    }

    private companion object {
        const val ADMOB_BANNER_LOADER_CLASS = "kr.co.playbridge.admob.adapter.api.AdmobBannerViewLoader"
    }
}
