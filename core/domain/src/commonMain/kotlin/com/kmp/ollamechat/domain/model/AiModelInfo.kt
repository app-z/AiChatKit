package com.kmp.ollamechat.domain.model

data class AiModelInfo(
    val aiSource: AiSource,
    val name: String,
    val model: String,
    val size: Long,
    val digest: String,
    val modifiedAt: String,
    val isSelected: Boolean = false
)
