package kr.co.playbridge.commonsdk.api.utils

import kr.co.playbridge.commonsdk.api.utils.VolumeUtils.appVolume
import kr.co.playbridge.commonsdk.api.utils.VolumeUtils.isAppMuted
import kotlin.concurrent.Volatile


/**
 * 앱의 음소거 및 볼륨 설정을 관리하는 유틸리티 클래스
 * Thread-safe를 보장하기 위해 volatile 키워드를 사용
 */
object VolumeUtils {
    /**
     * 현재 앱 음소거 상태를 반환
     * @return true: 음소거, false: 음소거 해제
     */
    /**
     * 앱 음소거 상태를 설정
     * @param isAppMuted true: 음소거, false: 음소거 해제
     */
    /**
     * 앱 음소거 상태
     * volatile: 다른 스레드에서 변경된 값이 즉시 보이도록 보장
     */
    @set:Synchronized
    @Volatile
    var isAppMuted: Boolean = false // 기본값 false(mute 해제)

    /**
     * 현재 앱 볼륨을 반환
     * @return 볼륨 값 (0.0 ~ 1.0)
     */
    /**
     * 앱 볼륨 (0.0 ~ 1.0)
     * volatile: 다른 스레드에서 변경된 값이 즉시 보이도록 보장
     */
    @set:Synchronized
    @Volatile
    var appVolume: Float = 1.0f // 기본값(디바이스 볼륨)
        /**
         * 앱 볼륨을 설정
         * @param appVolume 볼륨 값 (0.0 ~ 1.0)
         */
        set(appVolume) {
            // 범위 검증
            var appVolume = appVolume
            if (appVolume < 0.0f) {
                LogUtil.w("setAppVolume: input value out of range (received: ${appVolume}). Converted value to 0.0 automatically. Valid range is 0.0 ~ 1.0.")
                appVolume = 0.0f
            } else if (appVolume > 1.0f) {
                LogUtil.w("setAppVolume: input value out of range (received: ${appVolume}). Converted value to 1.0 automatically. Valid range is 0.0 ~ 1.0.")
                appVolume = 1.0f
            }
            field = appVolume
        }
}