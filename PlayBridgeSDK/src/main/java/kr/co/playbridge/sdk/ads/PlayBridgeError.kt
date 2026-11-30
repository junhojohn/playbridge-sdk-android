package kr.co.playbridge.sdk.ads

import kr.co.playbridge.commonsdk.internal.dto.AdErrorTypeSpec
import kr.co.playbridge.commonsdk.internal.dto.AdErrorTypeSpec.ErrorType

enum class PlayBridgeError(
    val statusCode: Int,
    val statusMessage: String
) {
    ERROR_100(100, "100"),
    ERROR_200(200, "200"),
    ERROR_300(300, "300"),
    ERROR_400(400, "400"),
    ERROR_500(500, "500");

    override fun toString(): String =
        "PlayBridgeError(statusCode=$statusCode, statusMessage='$statusMessage')"

    companion object {

        /**
         * AdapterSDK 에서 넘어온 AdErrorTypeSpec 을 공개 에러 코드로 변환한다.
         * INTERNAL_SDK / THIRD_PARTY_SDK / NETWORK 계열은 같은 번호대의 ERROR_xxx 하나로 묶는다.
         * ErrorType 이 sealed 이므로 새 타입이 추가되면 여기서 컴파일 에러로 알려준다.
         */
        fun from(bError: AdErrorTypeSpec): PlayBridgeError = when (bError.errorType) {
            ErrorType.INTERNAL_SDK_ERROR_100,
            ErrorType.THIRD_PARTY_SDK_ERROR_100,
            ErrorType.NETWORK_ERROR_100 -> ERROR_100

            ErrorType.INTERNAL_SDK_ERROR_200,
            ErrorType.THIRD_PARTY_SDK_ERROR_200,
            ErrorType.NETWORK_ERROR_200 -> ERROR_200

            ErrorType.INTERNAL_SDK_ERROR_300,
            ErrorType.THIRD_PARTY_SDK_ERROR_300,
            ErrorType.NETWORK_ERROR_300 -> ERROR_300

            ErrorType.INTERNAL_SDK_ERROR_400,
            ErrorType.THIRD_PARTY_SDK_ERROR_400,
            ErrorType.NETWORK_ERROR_400 -> ERROR_400

            ErrorType.INTERNAL_SDK_ERROR_500,
            ErrorType.THIRD_PARTY_SDK_ERROR_500,
            ErrorType.NETWORK_ERROR_500 -> ERROR_500
        }
    }
}
