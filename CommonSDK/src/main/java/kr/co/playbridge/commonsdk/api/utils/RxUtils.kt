package kr.co.playbridge.commonsdk.api.utils

import io.reactivex.rxjava3.exceptions.UndeliverableException
import io.reactivex.rxjava3.functions.Consumer
import io.reactivex.rxjava3.plugins.RxJavaPlugins
import java.io.IOException
import java.util.concurrent.atomic.AtomicBoolean

class RxUtils private constructor() {

    companion object {

        private val installed = AtomicBoolean(false)

        /**
         * RxJava 전역 에러 핸들러를 한 번만 설치한다.
         *
         * 스트림이 이미 dispose 된 뒤(화면 종료, ViewModel 정리 등)에 발생한 에러는 받을 곳이 없어
         * UndeliverableException 으로 RxJavaPlugins 에 전달되고, 핸들러가 없으면 앱이 크래시한다.
         * (Firebase Crashlytics 에서도 "Fatal Exception" 으로 분류됨)
         *
         * RxJavaPlugins 의 에러 핸들러는 프로세스 전체에 하나뿐이고 매체 앱과 함께 쓴다. 그래서
         * - 매체 앱이 먼저 설치한 핸들러가 있으면 덮어쓰지 않고, 무시 대상이 아닌 에러는 그 핸들러로 넘긴다.
         * - 매체 앱이 RxJavaPlugins.lockdown() 을 했으면 설치하지 않는다.
         */
        @JvmStatic
        fun installGlobalErrorHandlerOnce() {
            if (!installed.compareAndSet(false, true)) return

            if (RxJavaPlugins.isLockdown()) {
                LogUtil.w("RxJavaPlugins is locked down. skip installing global error handler.")
                return
            }

            val previousHandler: Consumer<in Throwable>? = RxJavaPlugins.getErrorHandler()
            RxJavaPlugins.setErrorHandler { throwable ->
                val e = if (throwable is UndeliverableException) throwable.cause ?: throwable else throwable

                // 네트워크/취소로 인한 예외는 무시한다. (UnknownHostException, SocketException 은 IOException 의 하위 타입)
                if (e is IOException || e is InterruptedException) {
                    LogUtil.d("RxJava undeliverable error ignored: $e")
                    return@setErrorHandler
                }

                if (previousHandler != null) {
                    // 매체 앱이 설치한 핸들러가 있으면 처리를 맡긴다.
                    previousHandler.accept(throwable)
                } else {
                    LogUtil.e("RxJava undeliverable error", e)
                }
            }
        }
    }
}
