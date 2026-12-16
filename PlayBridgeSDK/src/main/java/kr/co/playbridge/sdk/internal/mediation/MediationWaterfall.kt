package kr.co.playbridge.sdk.internal.mediation

import kr.co.playbridge.sdk.ads.PlayBridgeError
import kr.co.playbridge.sdk.ads.PlayBridgeLogUtil
import kr.co.playbridge.sdk.internal.dto.MediationDto

/**
 * 서버 응답의 mediations 를 큐에 넣고 앞에서부터 하나씩 시도하는 워터폴.
 * - 실패하면 다음 미디에이션, 성공하면 남은 미디에이션은 시도하지 않음, 모두 실패하면 onAllFailed
 * - 교체된 시도(이전 미디에이션, 이전 워터폴)의 늦은 콜백은 걸러낸다
 *
 * 실제 실행은 MediationExecutor 에 위임하고 결과는 MediationWaterfallListener 로 알린다.
 * 그래서 Android 에 의존하지 않고, 광고 형식과 관계없이 사용한다.
 * 메인 스레드에서만 사용한다.
 */
internal class MediationWaterfall(private val mediationWaterfallListener: MediationWaterfallListener) {

    /** 미디에이션 한 번의 시도. 교체되면 isCurrent 가 false 가 된다. */
    private inner class Attempt(val mediation: MediationDto) {
        var handle: MediationExecutor.Handle? = null

        val isCurrent: Boolean
            get() = currentAttempt === this
    }

    private val queue = ArrayDeque<MediationDto>()
    private var executor: MediationExecutor? = null
    private var currentAttempt: Attempt? = null
    private var lastError: PlayBridgeError? = null
    private var lastFailureTimedOut = false

    /**
     * 새 mediations 로 워터폴을 (다시) 시작한다.
     * 진행 중이던 시도와 이미 로드된 광고는 정리된다.
     */
    fun start(mediations: List<MediationDto>, executor: MediationExecutor) {
        PlayBridgeLogUtil.d("waterfall: start ${mediations.map { it.network }}")
        cancel()
        this.executor = executor
        queue.addAll(mediations)
        lastError = null
        lastFailureTimedOut = false
        tryNext()
    }

    /** 워터폴을 중단하고 현재 광고를 정리한다. 이후 들어오는 콜백은 모두 무시된다. */
    fun cancel() {
        queue.clear()
        releaseCurrentAttempt()
        executor = null
    }

    private fun tryNext() {
        releaseCurrentAttempt()
        val executor = executor ?: return

        val mediation = queue.removeFirstOrNull() ?: run {
            // TODO: NO_FILL 전용 에러 코드가 정해지면 교체
            val error = lastError ?: PlayBridgeError.ERROR_300
            PlayBridgeLogUtil.d("waterfall: exhausted. error=$error")
            mediationWaterfallListener.onAllFailed(error, lastFailureTimedOut)
            return
        }
        PlayBridgeLogUtil.d("waterfall: try ${mediation.network}. remaining=${queue.size}")

        val attempt = Attempt(mediation)
        currentAttempt = attempt
        val handle = executor.execute(mediation, object : MediationExecutorListener {
            override fun onLoaded() = onAttemptLoaded(attempt)

            override fun onFailed(error: PlayBridgeError, timedOut: Boolean) = onAttemptFailed(attempt, error, timedOut)

            override fun onShowed() {
                if (attempt.isCurrent) mediationWaterfallListener.onShowed()
            }

            override fun onShowFailed(error: PlayBridgeError) {
                if (attempt.isCurrent) mediationWaterfallListener.onShowFailed(error)
            }

            override fun onClicked() {
                if (attempt.isCurrent) mediationWaterfallListener.onClicked()
            }

            override fun onClosed() {
                if (attempt.isCurrent) mediationWaterfallListener.onClosed()
            }

            override fun onRewarded(rewardType: String, rewardAmount: Int, extension: Map<String, Any>) {
                if (attempt.isCurrent) mediationWaterfallListener.onRewarded(rewardType, rewardAmount, extension)
            }

            override fun onExtension(extension: Map<String, Any>) {
                if (attempt.isCurrent) mediationWaterfallListener.onExtension(extension)
            }
        })
        // execute() 안에서 동기로 실패해 이미 다음 시도로 넘어갔으면, 이 핸들은 바로 정리한다.
        if (attempt.isCurrent) attempt.handle = handle else handle.release()
    }

    private fun onAttemptLoaded(attempt: Attempt) {
        if (!attempt.isCurrent) return
        PlayBridgeLogUtil.d("waterfall: ${attempt.mediation.network} loaded.")
        queue.clear()   // 성공했으므로 남은 미디에이션은 시도하지 않는다. (광고는 노출을 위해 유지)
        mediationWaterfallListener.onLoaded()
    }

    private fun onAttemptFailed(attempt: Attempt, error: PlayBridgeError, timedOut: Boolean) {
        if (!attempt.isCurrent) return
        PlayBridgeLogUtil.d("waterfall: ${attempt.mediation.network} failed. error=$error, timedOut=$timedOut")
        lastError = error
        lastFailureTimedOut = timedOut
        tryNext()
    }

    private fun releaseCurrentAttempt() {
        val attempt = currentAttempt ?: return
        currentAttempt = null
        attempt.handle?.release()
    }
}
