package kr.co.playbridge.commonsdk.internal.interfaces

import android.content.Context


/**
 * AdMob Ad Inspector(광고 검사기) 기능을 네트워크별로 래핑하기 위한 인터페이스입니다.
 *
 *
 * mediation SDK는 이 인터페이스를 통해 특정 네트워크(예: AdMob)의 Inspector를 실행합니다.
 */
interface IAdInspector {
    /**
     * Ad Inspector를 실행합니다.
     *
     * @param context Activity Context 권장
     * @param adInspectorListener Inspector 종료/에러 콜백 리스너
     */
    fun openAdInspector(context: Context?, adInspectorListener: IAdInspectorListener?)
}

