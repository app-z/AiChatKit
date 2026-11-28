package com.kmp.ollamechat.storages.database

import com.kmp.ollamechat.domain.model.AiModelInfo

// Domain to Entity
fun AiModelInfo.toEntity(id: Long = 0L): ModelsEntity = ModelsEntity(
    aiSource = aiSource,
    name = name,
    model = model,
    modifiedAt = modifiedAt,
    size = size,
    digest = digest,
    isSelected = isSelected
)

fun List<AiModelInfo>.toEntity(): List<ModelsEntity> = map {it.toEntity()}

// Entity to Domain
fun ModelsEntity.toDomain(): AiModelInfo = AiModelInfo(
    aiSource = aiSource,
    name = name,
    model = model,
    modifiedAt = modifiedAt,
    size = size,
    digest = digest,
    isSelected = isSelected,
)

// List Entity to List Domain
fun List<ModelsEntity>.toDomain(): List<AiModelInfo> = map { it.toDomain() }