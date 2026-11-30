package kr.co.playbridge.commonsdk.internal.dto

interface AdErrorTypeSpec {
    val statusCode: Int
    val statusMessage: String
    val errorType: ErrorType

    /** 에러 종류. sealed 이므로 when 에서 else 없이 모든 경우를 강제로 처리하게 된다. */
    sealed interface ErrorType {
        data object INTERNAL_SDK_ERROR_100 : ErrorType
        data object INTERNAL_SDK_ERROR_200 : ErrorType
        data object INTERNAL_SDK_ERROR_300 : ErrorType
        data object INTERNAL_SDK_ERROR_400 : ErrorType
        data object INTERNAL_SDK_ERROR_500 : ErrorType

        data object THIRD_PARTY_SDK_ERROR_100 : ErrorType
        data object THIRD_PARTY_SDK_ERROR_200 : ErrorType
        data object THIRD_PARTY_SDK_ERROR_300 : ErrorType
        data object THIRD_PARTY_SDK_ERROR_400 : ErrorType
        data object THIRD_PARTY_SDK_ERROR_500 : ErrorType

        data object NETWORK_ERROR_100 : ErrorType
        data object NETWORK_ERROR_200 : ErrorType
        data object NETWORK_ERROR_300 : ErrorType
        data object NETWORK_ERROR_400 : ErrorType
        data object NETWORK_ERROR_500 : ErrorType
    }
}