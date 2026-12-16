package kr.co.playbridge.sdk.internal.mediation

import kr.co.playbridge.commonsdk.api.utils.LogUtil
import kr.co.playbridge.sdk.ads.PlayBridgeError
import kr.co.playbridge.sdk.internal.dto.MediationDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MediationWaterfallTest {

    /** execute 된 미디에이션과 리스너를 기록하는 가짜 executor. syncFail 에 든 네트워크는 execute 안에서 바로 실패한다. */
    private class FakeExecutor(private val syncFail: Set<String> = emptySet()) : MediationExecutor {
        val executed = mutableListOf<String>()
        val released = mutableListOf<String>()
        private val listeners = mutableMapOf<String, MediationExecutorListener>()

        fun listener(network: String) = listeners.getValue(network)

        override fun execute(mediation: MediationDto, mediationExecutorListener: MediationExecutorListener): MediationExecutor.Handle {
            executed += mediation.network
            listeners[mediation.network] = mediationExecutorListener
            if (mediation.network in syncFail) mediationExecutorListener.onFailed(PlayBridgeError.ERROR_500, timedOut = false)
            return MediationExecutor.Handle { released += mediation.network }
        }
    }

    private class RecordingListener : MediationWaterfallListener {
        var loaded = 0
        val allFailed = mutableListOf<Pair<PlayBridgeError, Boolean>>()
        var clicked = 0

        override fun onLoaded() {
            loaded++
        }

        override fun onAllFailed(error: PlayBridgeError, timedOut: Boolean) {
            allFailed += error to timedOut
        }

        override fun onClicked() {
            clicked++
        }
    }

    private lateinit var listener: RecordingListener
    private lateinit var waterfall: MediationWaterfall

    private fun mediations(vararg networks: String) = networks.map { MediationDto(it) }

    @Before
    fun setUp() {
        // android.util.Log 은 JVM 단위 테스트에서 동작하지 않으므로 로그를 끈다.
        LogUtil.logLevel = LogUtil.Companion.LogLevel.None
        listener = RecordingListener()
        waterfall = MediationWaterfall(listener)
    }

    @Test
    fun `첫 번째가 실패하면 두 번째를 시도하고, 성공하면 세 번째는 시도하지 않는다`() {
        val executor = FakeExecutor()
        waterfall.start(mediations("A", "B", "C"), executor)

        executor.listener("A").onFailed(PlayBridgeError.ERROR_100, timedOut = false)
        executor.listener("B").onLoaded()

        assertEquals(listOf("A", "B"), executor.executed)
        assertEquals(1, listener.loaded)
        assertTrue(listener.allFailed.isEmpty())
    }

    @Test
    fun `실패한 미디에이션은 정리되고, 성공한 미디에이션은 노출을 위해 유지된다`() {
        val executor = FakeExecutor()
        waterfall.start(mediations("A", "B"), executor)

        executor.listener("A").onFailed(PlayBridgeError.ERROR_100, timedOut = false)
        executor.listener("B").onLoaded()

        assertEquals(listOf("A"), executor.released)
    }

    @Test
    fun `모두 실패하면 마지막 에러로 onAllFailed 를 한 번 호출한다`() {
        val executor = FakeExecutor()
        waterfall.start(mediations("A", "B"), executor)

        executor.listener("A").onFailed(PlayBridgeError.ERROR_100, timedOut = false)
        executor.listener("B").onFailed(PlayBridgeError.ERROR_200, timedOut = false)

        assertEquals(listOf(PlayBridgeError.ERROR_200 to false), listener.allFailed)
        assertEquals(0, listener.loaded)
    }

    @Test
    fun `마지막 실패가 타임아웃이면 timedOut 으로 알린다`() {
        val executor = FakeExecutor()
        waterfall.start(mediations("A"), executor)

        executor.listener("A").onFailed(PlayBridgeError.ERROR_400, timedOut = true)

        assertEquals(listOf(PlayBridgeError.ERROR_400 to true), listener.allFailed)
    }

    @Test
    fun `mediations 가 비어 있으면 바로 onAllFailed 를 호출한다`() {
        waterfall.start(emptyList(), FakeExecutor())

        assertEquals(listOf(PlayBridgeError.ERROR_300 to false), listener.allFailed)
    }

    @Test
    fun `execute 안에서 동기로 실패해도 다음 미디에이션으로 넘어가고 실패한 핸들은 정리된다`() {
        val executor = FakeExecutor(syncFail = setOf("A"))
        waterfall.start(mediations("A", "B"), executor)

        assertEquals(listOf("A", "B"), executor.executed)
        assertEquals(listOf("A"), executor.released)

        executor.listener("B").onLoaded()
        assertEquals(1, listener.loaded)
    }

    @Test
    fun `이미 넘어간 미디에이션의 늦은 콜백은 무시한다`() {
        val executor = FakeExecutor()
        waterfall.start(mediations("A", "B"), executor)
        executor.listener("A").onFailed(PlayBridgeError.ERROR_100, timedOut = false)

        executor.listener("A").onLoaded()
        executor.listener("A").onClicked()

        assertEquals(0, listener.loaded)
        assertEquals(0, listener.clicked)
    }

    @Test
    fun `다시 start 하면 이전 광고를 정리하고 이전 워터폴의 콜백은 무시한다`() {
        val oldExecutor = FakeExecutor()
        waterfall.start(mediations("A"), oldExecutor)
        oldExecutor.listener("A").onLoaded()

        val newExecutor = FakeExecutor()
        waterfall.start(mediations("B"), newExecutor)
        oldExecutor.listener("A").onClicked()

        assertEquals(listOf("A"), oldExecutor.released)
        assertEquals(listOf("B"), newExecutor.executed)
        assertEquals(0, listener.clicked)
    }

    @Test
    fun `cancel 하면 현재 광고를 정리하고 이후 콜백은 무시한다`() {
        val executor = FakeExecutor()
        waterfall.start(mediations("A", "B"), executor)

        waterfall.cancel()
        executor.listener("A").onFailed(PlayBridgeError.ERROR_100, timedOut = false)

        assertEquals(listOf("A"), executor.released)
        assertEquals(listOf("A"), executor.executed)   // B 는 시도되지 않음
        assertTrue(listener.allFailed.isEmpty())
    }

    @Test
    fun `현재 광고의 이벤트는 리스너로 전달한다`() {
        val executor = FakeExecutor()
        waterfall.start(mediations("A"), executor)
        executor.listener("A").onLoaded()

        executor.listener("A").onClicked()

        assertEquals(1, listener.clicked)
    }
}
