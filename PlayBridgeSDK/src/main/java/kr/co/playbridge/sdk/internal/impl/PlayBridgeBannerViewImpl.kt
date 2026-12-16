package kr.co.playbridge.sdk.internal.impl

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import kr.co.playbridge.commonsdk.api.utils.ContextUtils
import kr.co.playbridge.commonsdk.internal.dto.AdRequestInfo
import kr.co.playbridge.sdk.R
import kr.co.playbridge.sdk.ads.PlayBridgeAdRequest
import kr.co.playbridge.sdk.ads.PlayBridgeBannerView
import kr.co.playbridge.sdk.ads.PlayBridgeBannerViewListener
import kr.co.playbridge.sdk.ads.PlayBridgeError
import kr.co.playbridge.sdk.ads.PlayBridgeLogUtil
import kr.co.playbridge.sdk.internal.dto.ConfigDto
import kr.co.playbridge.sdk.internal.factory.AdFormat
import kr.co.playbridge.sdk.internal.mediation.AdapterMediationExecutor
import kr.co.playbridge.sdk.internal.mediation.MediationWaterfall
import kr.co.playbridge.sdk.internal.mediation.MediationWaterfallListener
import kr.co.playbridge.sdk.internal.viewmodels.AdViewModel

internal class PlayBridgeBannerViewImpl(
    private val context: Context,
    private val playBridgeBannerView: PlayBridgeBannerView,
) : View.OnLayoutChangeListener, ViewModelStoreOwner {

    /**
     * 배너마다 자기 ViewModelStore 를 가진다.
     * 같은 화면의 배너끼리 AdViewModel 을 공유하지 않고, destroy() 에서 배너와 함께 정리된다.
     */
    override val viewModelStore: ViewModelStore = ViewModelStore()

    /** 매체가 리스너를 설정하기 전에 콜백이 와도 크래시하지 않도록 nullable 로 둔다. */
    private var listener: PlayBridgeBannerViewListener? = null

    private var adViewModel: AdViewModel? = null

    /** context 에서 찾은 ComponentActivity. 수명주기 구독과 어댑터 실행에 사용한다. */
    private var hostActivity: ComponentActivity? = null

    /** 가장 최근 load() 에 전달된 광고 요청 정보. load() 시점의 값을 그대로 사용한다. */
    private var adRequest: PlayBridgeAdRequestImpl? = null

    private var showCount = 0
    private var isDestroyed = false

    private val tvCnt: TextView

    /** 미디에이션 워터폴. 순서 판단과 실행은 워터폴(+executor)이 맡고, 배너는 결과를 매체 리스너로 전달만 한다. */
    private val mediationWaterfall = MediationWaterfall(object : MediationWaterfallListener {
        override fun onLoaded() {
            listener?.onAdLoaded()
        }

        override fun onAllFailed(error: PlayBridgeError, timedOut: Boolean) {
            if (timedOut) listener?.onTimeout(error) else listener?.onAdLoadFailed(error)
        }

        override fun onShowed() {
            listener?.onAdShowed()
        }

        override fun onShowFailed(error: PlayBridgeError) {
            listener?.onAdShowFailed(error)
        }

        override fun onClicked() {
            listener?.onClickAd()
        }

        override fun onClosed() {
            listener?.onCloseLandingScreen()
        }

        // 배너에는 리워드/확장 콜백이 없다.
        override fun onRewarded(rewardType: String, rewardAmount: Int, extension: Map<String, Any>) {
            PlayBridgeLogUtil.d("onRewarded($rewardType, $rewardAmount) is not supported for banner.")
        }

        override fun onExtension(extension: Map<String, Any>) {
            PlayBridgeLogUtil.d("onExtension($extension) is not supported for banner.")
        }
    })

    /** config 가 올 때마다 워터폴을 (다시) 시작한다. */
    private val configObserver = Observer<ConfigDto> { configDto ->
        PlayBridgeLogUtil.d("config: $configDto")
        val adRequest = adRequest ?: run {
            PlayBridgeLogUtil.w("adRequest is null. load(adRequest) must be called first.")
            return@Observer
        }
        val activity = hostActivity ?: run {
            PlayBridgeLogUtil.e("hostActivity is null.")
            return@Observer
        }
        val adapterMediationExecutor = AdapterMediationExecutor(activity, AdFormat.BANNER, buildAdRequestInfo(adRequest))
        mediationWaterfall.start(configDto.mediations, adapterMediationExecutor)
    }

    /** 매체가 destroy() 를 호출하지 않아도 Activity 가 파괴되면(화면 회전 포함) 함께 정리한다. */
    private val hostLifecycleObserver = object : DefaultLifecycleObserver {
        override fun onDestroy(owner: LifecycleOwner) {
            PlayBridgeLogUtil.d("host activity destroyed.")
            destroy()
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
        val viewModel = obtainViewModel() ?: run {
            // 일반 android.app.Activity 이거나 Activity 를 찾을 수 없는 Context
            listener?.onAdLoadFailed(PlayBridgeError.ERROR_100)
            return
        }
        this.adRequest = adRequest.impl
        viewModel.loadConfigs()
    }

    /** ViewModel 획득과 observer 등록은 한 번만 한다. (load() 마다 등록하면 콜백이 중복 호출됨) */
    private fun obtainViewModel(): AdViewModel? {
        adViewModel?.let { return it }
        val activity = ContextUtils.findComponentActivity(context) ?: return null
        hostActivity = activity
        activity.lifecycle.addObserver(hostLifecycleObserver)
        return ViewModelProvider(this)[AdViewModel::class.java].also {
            it.configDto.observe(activity, configObserver)
            adViewModel = it
        }
    }

    private fun buildAdRequestInfo(adRequest: PlayBridgeAdRequestImpl): AdRequestInfo {
        // TODO: AdRequestInfo(CommonSDK)에 값을 주입할 수단(생성자/setter)이 생기면
        //  adRequest.placementUid / placementName / publisherUid 를 매핑한다.
        PlayBridgeLogUtil.d("buildAdRequestInfo with $adRequest")
        return AdRequestInfo()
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

        hostActivity?.lifecycle?.removeObserver(hostLifecycleObserver)
        adViewModel?.configDto?.removeObserver(configObserver)
        mediationWaterfall.cancel()          // 현재 어댑터 정리
        viewModelStore.clear()      // AdViewModel.onCleared() 호출 → Rx 구독 해제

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
}
