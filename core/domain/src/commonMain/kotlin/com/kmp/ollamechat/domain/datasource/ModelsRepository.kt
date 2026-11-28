package com.kmp.ollamechat.domain.datasource

import com.kmp.ollamechat.domain.model.AiModelInfo
import kotlinx.coroutines.flow.Flow

interface ModelsRepository {

    suspend fun getModelList(): List<AiModelInfo>

    suspend fun updateModelList(models: List<AiModelInfo>)

    fun observeModelList(): Flow<List<AiModelInfo>>

    suspend fun selectModel(modelName: String)
}
