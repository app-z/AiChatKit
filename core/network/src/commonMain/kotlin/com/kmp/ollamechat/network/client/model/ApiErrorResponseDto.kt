package com.kmp.ollamechat.network.client.model

import kotlinx.serialization.Serializable

@Serializable
data class ApiErrorResponseDto(
    val error: ApiErrorDetailDto? = null
)

@Serializable
data class ApiErrorDetailDto(
    val message: String? = null,
    val type: String? = null,
    val code: String? = null
)
