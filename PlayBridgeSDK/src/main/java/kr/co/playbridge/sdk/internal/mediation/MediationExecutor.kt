package kr.co.playbridge.sdk.internal.mediation

import kr.co.playbridge.sdk.internal.dto.MediationDto

/**
 * 미디에이션 하나를 실제로 실행하는 쪽. (MediationWaterfall 이 의존하는 유일한 실행 수단)
 * Android/어댑터 의존은 구현체(AdapterMediationExecutor)에 두고, 워터폴은 이 인터페이스만 안다.
 * 덕분에 MediationWaterfall 은 가짜 구현체로 JVM 단위 테스트를 할 수 있다.
 */
internal interface MediationExecutor {

    /**
     * 미디에이션 하나를 실행한다. 결과와 광고 이벤트는 listener 로 알려준다.
     * listener 는 execute() 안에서 동기로 호출될 수도 있다.
     * @return 실행 중이거나 로드된 광고를 정리할 핸들
     */
    fun execute(mediation: MediationDto, mediationExecutorListener: MediationExecutorListener): Handle

    fun interface Handle {
        /** 어댑터를 정리한다. 여러 번 호출해도 안전해야 한다. */
        fun release()
    }
}
