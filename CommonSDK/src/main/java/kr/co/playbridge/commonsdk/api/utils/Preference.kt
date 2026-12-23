package kr.co.playbridge.commonsdk.api.utils

import android.content.Context
import kr.co.playbridge.commonsdk.internal.Const
import kr.co.playbridge.commonsdk.internal.PreferenceImpl

/**
 * SDK 전용 SharedPreferences 저장소. 다른 모듈(PlayBridgeSDK 등)에 공개되는 stub 으로, 실제 처리는 PreferenceImpl 에 위임한다.
 *
 * 다른 모듈은 별도로 난독화된 AAR 로 배포되므로, 모듈 경계를 넘는 이 클래스는 이름이 유지된다.
 * 그래서 다른 모듈이 실제로 사용하는 메서드만 여기에 공개한다.
 * (clear, getAll 등 CommonSDK 내부용 기능은 PreferenceImpl 에만 둔다. 필요해지면 하나씩 추가한다)
 */
object Preference {

    fun setBoolean(context: Context, key: String?, value: Boolean) =
        PreferenceImpl.setBoolean(context, key, value)

    fun getBoolean(context: Context, key: String?, defaultValue: Boolean = Const.DEFAULT_VALUE_BOOLEAN): Boolean =
        PreferenceImpl.getBoolean(context, key, defaultValue)

    fun setInt(context: Context, key: String?, value: Int) =
        PreferenceImpl.setInt(context, key, value)

    fun getInt(context: Context, key: String?, defaultValue: Int = Const.DEFAULT_VALUE_INT): Int =
        PreferenceImpl.getInt(context, key, defaultValue)

    fun setString(context: Context, key: String?, value: String?) =
        PreferenceImpl.setString(context, key, value)

    fun getString(context: Context, key: String?, defaultValue: String? = Const.DEFAULT_VALUE_STRING): String? =
        PreferenceImpl.getString(context, key, defaultValue)

    fun setStringSet(context: Context, key: String?, value: MutableSet<String?>?) =
        PreferenceImpl.setStringSet(context, key, value)

    fun getStringSet(
        context: Context,
        key: String?,
        defaultValue: MutableSet<String?>? = Const.DEFAULT_VALUE_STRING_NULL,
    ): MutableSet<String?>? = PreferenceImpl.getStringSet(context, key, defaultValue)

    /** key 에 저장된 값이 있는지 여부 */
    fun contains(context: Context, key: String?): Boolean =
        PreferenceImpl.contains(context, key)

    fun deleteKey(context: Context, key: String?) =
        PreferenceImpl.deleteKey(context, key)
}
