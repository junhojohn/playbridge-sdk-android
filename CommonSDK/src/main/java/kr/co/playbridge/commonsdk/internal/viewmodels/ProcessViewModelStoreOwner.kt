package kr.co.playbridge.commonsdk.internal.viewmodels

import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner

/**
 * 프로세스 수명을 따르는 ViewModelStoreOwner.
 * Activity 에 묶이지 않으므로 Application Context 만으로 ViewModel(DeviceInfoViewModel 등)을 사용할 수 있다.
 * 프로세스가 살아 있는 동안 ViewModel 이 유지되므로 Activity/View 참조를 보관하는 ViewModel 에는 사용하지 않는다.
 */
internal object ProcessViewModelStoreOwner : ViewModelStoreOwner {
    override val viewModelStore: ViewModelStore = ViewModelStore()
}
