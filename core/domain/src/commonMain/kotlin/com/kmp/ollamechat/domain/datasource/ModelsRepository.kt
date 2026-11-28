package com.kmp.ollamechat.domain.datasource

import com.kmp.ollamechat.domain.model.AiModelInfo
import com.kmp.ollamechat.domain.model.AiSource
import kotlinx.coroutines.flow.Flow

interface ModelsRepository {

    suspend fun getModelList(): List<AiModelInfo>

    suspend fun getModelList(source: AiSource): List<AiModelInfo>

    suspend fun updateModelList(models: List<AiModelInfo>)

    fun observeModelList(): Flow<List<AiModelInfo>>

    suspend fun selectModel(modelName: String)
}
