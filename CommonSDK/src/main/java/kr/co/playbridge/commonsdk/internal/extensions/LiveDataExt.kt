package kr.co.playbridge.commonsdk.internal.extensions

import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer

/**
 * 등록 시점에 이미 들어 있던 값은 건너뛰고, 그 다음에 전달되는 값 하나만 받은 뒤 구독을 해제한다.
 * (observeForever 는 등록 즉시 동기로 현재 값을 전달하므로, 등록이 끝난 뒤부터 값을 받도록 한다.)
 * observeForever 를 사용하므로 메인 스레드에서 호출해야 한다.
 */
internal fun <T> LiveData<T>.observeNextOnce(onNext: (T) -> Unit) {
    var isRegistered = false
    observeForever(object : Observer<T> {
        override fun onChanged(value: T) {
            if (!isRegistered) return
            removeObserver(this)
            onNext(value)
        }
    })
    isRegistered = true
}
