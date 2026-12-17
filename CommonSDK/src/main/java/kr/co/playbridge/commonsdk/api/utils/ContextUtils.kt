package kr.co.playbridge.commonsdk.api.utils

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.ComponentActivity

/**
 * Context 해석/방어 처리 유틸.
 * 매체가 넘긴 Context 의 종류(Activity, android.app.Activity, ContextWrapper, Application 등)에 관계없이
 * 각 기능에 맞는 Context 를 안전하게 얻기 위해 사용한다.
 */
class ContextUtils private constructor() {

    companion object {

        /**
         * 어떤 Context 가 와도 Application Context 로 바꾼다.
         * Activity 가 필요 없는 기능(init 등)에서 사용하며, 실패 처리하지 않는다.
         */
        @JvmStatic
        fun resolveApplicationContext(context: Context): Context {
            val appContext = context.applicationContext
            if (appContext == null) {
                // ContentProvider 초기화 전 등 극히 드문 경우. 받은 Context 를 그대로 사용한다.
                LogUtil.w("applicationContext is null. use ${context.javaClass.name} as is.")
                return context
            }
            if (appContext !== context) {
                LogUtil.d("${context.javaClass.name} is converted to applicationContext.")
            }
            return appContext
        }

        /**
         * Context 에서 Activity 를 찾는다. 일반 android.app.Activity 도 허용한다.
         * ContextWrapper(ContextThemeWrapper, Dialog 의 Context 등)는 baseContext 를 따라가 감싸진 Activity 를 찾는다.
         * @return 찾은 Activity. Activity 가 없는 Context(Application 등)이면 null.
         */
        @JvmStatic
        fun findActivity(context: Context): Activity? {
            var current: Context? = context
            while (current is ContextWrapper) {
                if (current is Activity) return current
                current = current.baseContext
            }
            return null
        }

        /**
         * Context 에서 ComponentActivity 를 찾는다. 광고 View 처럼 Activity 수명주기가 필요한 기능에서 사용한다.
         * - ComponentActivity(AppCompatActivity 등): 그대로 반환
         * - ContextWrapper(ContextThemeWrapper, Dialog 의 Context 등): 감싸진 Activity 를 찾아 판단한다
         * - android.app.Activity: ComponentActivity 로 바꿀 방법이 없으므로 null
         * - Activity 가 없는 Context(Application 등): null
         * null 이면 호출부에서 실패 콜백으로 처리한다.
         */
        @JvmStatic
        fun findComponentActivity(context: Context): ComponentActivity? {
            val activity = findActivity(context) ?: run {
                LogUtil.e("No Activity found in ${context.javaClass.name}. Use ComponentActivity (e.g. AppCompatActivity).")
                return null
            }
            if (activity !is ComponentActivity) {
                LogUtil.e("${activity.javaClass.name} is android.app.Activity. Use ComponentActivity (e.g. AppCompatActivity).")
                return null
            }
            return activity
        }
    }
}
