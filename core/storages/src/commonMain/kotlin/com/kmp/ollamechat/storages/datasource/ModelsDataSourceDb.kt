package com.kmp.ollamechat.storages.datasource

import com.kmp.ollamechat.domain.datasource.ModelsRepository
import com.kmp.ollamechat.domain.model.AiModelInfo
import com.kmp.ollamechat.domain.model.AiSource
import com.kmp.ollamechat.storages.database.ModelDao
import com.kmp.ollamechat.storages.database.toDomain
import com.kmp.ollamechat.storages.database.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ModelsDataSourceDb(
    private val modelDao: ModelDao,
) : ModelsRepository {
    override suspend fun getModelList(): List<AiModelInfo> {
        val modelsEntry =  modelDao.getModels()
        return modelsEntry.toDomain()
    }

    override suspend fun getModelList(source: AiSource): List<AiModelInfo> {
        val modelsEntry =  modelDao.getModels(source)
        return modelsEntry.toDomain()
    }

    override suspend fun updateModelList(models: List<AiModelInfo>) {
        modelDao.replaceAll(models.toEntity())
    }

    override fun observeModelList(): Flow<List<AiModelInfo>> = modelDao.observeModelList().map {
        modelsEntities -> modelsEntities.toDomain()
    }

    override suspend fun selectModel(modelName: String) {
        modelDao.selectExclusive(modelName)
    }

}
