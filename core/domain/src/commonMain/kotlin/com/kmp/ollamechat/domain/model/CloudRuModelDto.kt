package com.kmp.ollamechat.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CloudRuModelDto(
    @SerialName("id") val id: String,                                          // ID модели, например "GigaChat/GigaChat-2-Max"
    @SerialName("created") val created: Long? = null,                               // Unix timestamp создания (секунды)
    @SerialName("object") val objectType: String? = null,    // обычно "model"
    @SerialName("owned_by") val ownedBy: String? = null,     // организация-владелец
    @SerialName("shutdown_date") val shutdownDate: String? = null // дата прекращения поддержки (может отсутствовать)
)


@Serializable
data class CloudRuModelsResponse(
    @SerialName("object") val objectType: String? = null, // обычно "list"
    val data: List<CloudRuModelDto> = emptyList()
)