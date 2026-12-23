package kr.co.playbridge.commonsdk.internal

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kr.co.playbridge.commonsdk.api.utils.LogUtil

/**
 * Preference 의 실제 구현. (Kotlin internal + release 빌드에서 난독화됨)
 * 다른 모듈은 api.utils.Preference(stub)를 통해 필요한 메서드만 사용한다.
 */
internal object PreferenceImpl {

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(Const.PREFERENCE_NAME, Context.MODE_PRIVATE)

    /**
     * SDK-90: 지면(placementUid)별 캐시 격리를 위한 키 네임스페이스 헬퍼.
     * 한 지면에 여러 애드폼/인스턴스가 함께 있을 때 설정이 서로 덮이지 않도록,
     * 지면 종속 값(mediations, ad_reload_sec, config_reload_sec, timeout_sec, enable_debug)은
     * baseKey + "__" + placementUid 형태로 저장/조회한다.
     * placementUid가 없으면 하위호환을 위해 기존 전역 키를 그대로 사용한다.
     */
    fun keyForPlacement(baseKey: String?, placementUid: String?): String? =
        if (placementUid.isNullOrEmpty()) baseKey else "${baseKey}__$placementUid"

    fun setBoolean(context: Context, key: String?, value: Boolean) =
        prefs(context).edit(commit = true) { putBoolean(key, value) }

    fun setInt(context: Context, key: String?, value: Int) =
        prefs(context).edit(commit = true) { putInt(key, value) }

    fun setLong(context: Context, key: String?, value: Long) =
        prefs(context).edit(commit = true) { putLong(key, value) }

    fun setFloat(context: Context, key: String?, value: Float) =
        prefs(context).edit(commit = true) { putFloat(key, value) }

    fun setString(context: Context, key: String?, value: String?) =
        prefs(context).edit { putString(key, value) }

    fun setStringSet(context: Context, key: String?, value: MutableSet<String?>?) =
        prefs(context).edit { putStringSet(key, value) }

    fun getBoolean(
        context: Context,
        key: String?,
        defaultValue: Boolean = Const.DEFAULT_VALUE_BOOLEAN,
    ): Boolean = prefs(context).getBoolean(key, defaultValue)

    fun getInt(context: Context, key: String?, defaultValue: Int = Const.DEFAULT_VALUE_INT): Int =
        prefs(context).getInt(key, defaultValue)

    fun getLong(context: Context, key: String?, defaultValue: Long = Const.DEFAULT_VALUE_LONG): Long =
        prefs(context).getLong(key, defaultValue)

    fun getFloat(context: Context, key: String?, defaultValue: Float = Const.DEFAULT_VALUE_FLOAT): Float =
        prefs(context).getFloat(key, defaultValue)

    fun getString(
        context: Context,
        key: String?,
        defaultValue: String? = Const.DEFAULT_VALUE_STRING,
    ): String? = prefs(context).getString(key, defaultValue)

    fun getStringSet(
        context: Context,
        key: String?,
        defaultValue: MutableSet<String?>? = Const.DEFAULT_VALUE_STRING_NULL,
    ): MutableSet<String?>? = prefs(context).getStringSet(key, defaultValue)

    /** key 에 저장된 값이 있는지 여부 */
    fun contains(context: Context, key: String?): Boolean =
        prefs(context).contains(key)

    fun deleteKey(context: Context, key: String?) =
        prefs(context).edit(commit = true) { remove(key) }

    fun clear(context: Context) =
        prefs(context).edit(commit = true) { clear() }

    /** 저장된 모든 값을 디버그 로그로 출력한다. */
    fun getAll(context: Context) =
        prefs(context).all.forEach { (key, value) -> LogUtil.d("$key : $value") }
}
