package kr.co.playbridge.sdk.ads

import kr.co.playbridge.commonsdk.api.utils.LogUtil
import kr.co.playbridge.commonsdk.api.utils.LogUtil.Companion.LogLevel as CoreLogLevel

class PlayBridgeLogUtil private constructor() {
    companion object {

        @JvmField var logLevel: LogLevel = LogLevel.Warn

        enum class LogLevel {
            None, Error, Warn, Info, Debug, Verbose
        }

        /**
         * 로그 표시 설정
         * 상세함 순서: None < Error < Warn < Info < Debug < Verbose
         * None 은 모든 로그 표시 x, Verbose 는 모든 로그 표시
         * @param level 로그 레벨
         */
        fun setLogLevel(level: LogLevel) {
            logLevel = level
            LogUtil.setLogLevel(
                when (level) {
                    LogLevel.None -> CoreLogLevel.None
                    LogLevel.Error -> CoreLogLevel.Error
                    LogLevel.Warn -> CoreLogLevel.Warn
                    LogLevel.Info -> CoreLogLevel.Info
                    LogLevel.Debug -> CoreLogLevel.Debug
                    LogLevel.Verbose -> CoreLogLevel.Verbose
                }
            )
        }

        /** 현재 설정된 로그 레벨 */
        fun getLogLevel(): LogLevel = when (LogUtil.getLogLevel()) {
            CoreLogLevel.None -> LogLevel.None
            CoreLogLevel.Error -> LogLevel.Error
            CoreLogLevel.Warn -> LogLevel.Warn
            CoreLogLevel.Info -> LogLevel.Info
            CoreLogLevel.Debug -> LogLevel.Debug
            CoreLogLevel.Verbose -> LogLevel.Verbose
        }

        /** DEBUG 로그 */
        fun d(msg: String?) = LogUtil.d(msg)

        /** INFO 로그 */
        fun i(msg: String?) = LogUtil.i(msg)

        /** WARN 로그 */
        fun w(msg: String?) = LogUtil.w(msg)

        /** ERROR 로그 */
        fun e(msg: String?) = LogUtil.e(msg)

        fun e(msg: String?, e: Exception?) = LogUtil.e(msg, e)

        /**
         * ERROR 로그
         * @param t Throwable 객체
         */
        fun e(msg: String?, t: Throwable?) = LogUtil.e(msg, t)
    }
}
