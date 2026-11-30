package kr.co.playbridge.commonsdk.api.utils

import android.util.Log
import kr.co.playbridge.commonsdk.BuildConfig
import kr.co.playbridge.commonsdk.internal.Const

class LogUtil private constructor() {

    companion object {
        @JvmField var logLevel: LogLevel = LogLevel.Warn

        /**
         * 로그 표시 설정 Level
         * 상세함 순서: None < Error < Warn < Info < Debug < Verbose
         * None 은 모든 로그 표시 x, Verbose 는 모든 로그 표시
         */
        enum class LogLevel {
            None, Error, Warn, Info, Debug, Verbose
        }

        /**
         * 로그 표시 레벨 설정
         * 개발 모드가 아니면 Debug 이상의 레벨은 Info 로 제한한다.
         * @param level 로그 레벨
         */
        fun setLogLevel(level: LogLevel) {
            logLevel = if (!BuildConfig.DEBUG && level >= LogLevel.Debug) LogLevel.Info else level
        }

        /**
         * 로그 표시 레벨 설정
         * 오직 config 응답의 enable_debug 를 통한 사용 케이스만을 위한 메서드.
         * true 이면 setLogLevel(level) 로 지정한 값과 관계없이 Verbose 로 변경된다.
         * @param isDebugModeFromConfig config 응답의 enable_debug 를 boolean 으로 치환한 값
         */
        fun setLogLevel(isDebugModeFromConfig: Boolean) {
            if (!isDebugModeFromConfig) return
            logLevel = LogLevel.Verbose
            d("enable_debug 모드 활성화 on.")
        }

        /** 현재 설정된 로그 레벨 */
        fun getLogLevel(): LogLevel = logLevel

        /** DEBUG 로그 */
        fun d(msg: String?) {
            logIf(LogLevel.Debug) { Log.d(Const.LOG_TAG, buildLogMsg(msg)) }
        }

        /** INFO 로그 */
        fun i(msg: String?) {
            logIf(LogLevel.Info) { Log.i(Const.LOG_TAG, buildLogMsg(msg)) }
        }

        /** WARN 로그 */
        fun w(msg: String?) {
            logIf(LogLevel.Warn) { Log.w(Const.LOG_TAG, buildLogMsg(msg)) }
        }

        fun w(msg: String?, e: Exception?) {
            logIf(LogLevel.Warn) { Log.w(Const.LOG_TAG, buildLogMsg(msg), e) }
        }

        /** ERROR 로그 */
        fun e(msg: String?) {
            logIf(LogLevel.Error) { Log.e(Const.LOG_TAG, buildLogMsg(msg)) }
        }

        fun e(msg: String?, e: Exception?) {
            logIf(LogLevel.Error) { Log.e(Const.LOG_TAG, buildLogMsg(msg), e) }
        }

        /**
         * ERROR 로그
         * @param t Throwable 객체
         */
        fun e(msg: String?, t: Throwable?) {
            logIf(LogLevel.Error) { Log.e(Const.LOG_TAG, buildLogMsg(msg), t) }
        }

        private inline fun logIf(level: LogLevel, block: () -> Unit) {
            if (logLevel >= level) block()
        }

        /**
         * "메시지 @클래스.메서드 in N line." 형태로 만든다.
         * 고정 인덱스(getStackTrace()[5])를 쓰면 LogUtil 을 직접 부를 때와
         * PlayBridgeLogUtil 등 래퍼를 거쳐 부를 때 호출 위치가 달라지므로,
         * 마지막 로거 프레임 바로 다음 프레임을 실제 호출 위치로 본다.
         */
        private fun buildLogMsg(message: String?): String {
            val trace = Thread.currentThread().stackTrace
            val caller = trace.getOrNull(trace.indexOfLast { LOGGER_CLASS_MARKER in it.className } + 1)
                ?: return message.toString()
            return "$message @${caller.className}.${caller.methodName} in ${caller.lineNumber} line."
        }

        private const val LOGGER_CLASS_MARKER = "LogUtil"
    }
}
