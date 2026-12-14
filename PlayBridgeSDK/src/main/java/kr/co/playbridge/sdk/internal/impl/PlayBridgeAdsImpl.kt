package kr.co.playbridge.sdk.internal.impl

import android.content.Context
import kr.co.playbridge.commonsdk.api.IOnInitStatus
import kr.co.playbridge.commonsdk.api.utils.CommonUtils
import kr.co.playbridge.sdk.ads.PlayBridgeLogUtil
import kr.co.playbridge.sdk.ads.PlayBridgeOnInitCompleteListener
import kr.co.playbridge.sdk.ads.PlayBridgeOnInitStatus

internal object PlayBridgeAdsImpl {

    private enum class InitState { NOT_INITIALIZED, INITIALIZING, INITIALIZED }

    private val lock = Any()

    @Volatile
    private var state = InitState.NOT_INITIALIZED

    /** INITIALIZING 중에 들어온 init() 호출들의 리스너. 완료 시 한꺼번에 콜백한다. */
    private val pendingListeners = mutableListOf<PlayBridgeOnInitCompleteListener>()

    /** init() 이 성공적으로 완료되었는지 여부. 광고 API 는 이 값이 true 일 때만 동작한다. */
    val isInitialized: Boolean
        get() = state == InitState.INITIALIZED

    fun init(context: Context, onInitCompleteListener: PlayBridgeOnInitCompleteListener) {
        val alreadyInitialized = synchronized(lock) {
            when (state) {
                InitState.INITIALIZED -> true
                InitState.INITIALIZING -> {
                    PlayBridgeLogUtil.d("init() is already in progress. listener will be notified on completion.")
                    pendingListeners += onInitCompleteListener
                    return
                }
                InitState.NOT_INITIALIZED -> {
                    state = InitState.INITIALIZING
                    pendingListeners += onInitCompleteListener
                    false
                }
            }
        }
        if (alreadyInitialized) {
            // 다시 초기화하지 않고 바로 성공을 알린다. (콜백은 lock 밖에서 호출)
            PlayBridgeLogUtil.d("init() is already completed.")
            onInitCompleteListener.onComplete(PlayBridgeOnInitStatus.STATE_INIT_SUCCESS)
            return
        }

        try {
            CommonUtils.init(context) { status -> onCommonInitComplete(status) }
        } catch (e: RuntimeException) {
            // context 가 Activity 가 아닌 경우 등. 상태를 되돌려 재시도할 수 있게 한 뒤 기존과 같이 예외를 던진다.
            synchronized(lock) {
                state = InitState.NOT_INITIALIZED
                pendingListeners.clear()
            }
            throw e
        }
    }

    private fun onCommonInitComplete(status: IOnInitStatus?) {
        val success = status == IOnInitStatus.STATE_INIT_SUCCESS
        val listeners = synchronized(lock) {
            // CommonUtils 는 LiveData observer 로 콜백하므로 값이 다시 전달될 수 있다. 진행 중인 init 에 대해서만 처리한다.
            if (state != InitState.INITIALIZING) return
            // 실패 시 NOT_INITIALIZED 로 되돌려 매체가 init() 을 다시 호출할 수 있게 한다.
            state = if (success) InitState.INITIALIZED else InitState.NOT_INITIALIZED
            pendingListeners.toList().also { pendingListeners.clear() }
        }
        val result = if (success) PlayBridgeOnInitStatus.STATE_INIT_SUCCESS else PlayBridgeOnInitStatus.STATE_INIT_FAILURE
        PlayBridgeLogUtil.d("init() completed: $result")
        listeners.forEach { it.onComplete(result) }
    }
}
