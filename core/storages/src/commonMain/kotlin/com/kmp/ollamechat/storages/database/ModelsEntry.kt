package com.kmp.ollamechat.storages.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.kmp.ollamechat.domain.model.AiSource

@Entity(tableName = "Models", primaryKeys = ["aisource", "name"])
data class ModelsEntity(

    @ColumnInfo("aisource") val aiSource: AiSource,
    @ColumnInfo("name") val name: String,
    @ColumnInfo("model")  val model: String,
    @ColumnInfo("modified_at") val modifiedAt: String,
    @ColumnInfo("size") val size: Long,
    @ColumnInfo("digest") val digest: String,
    @ColumnInfo("is_selected") val isSelected: Boolean

//    @ColumnInfo(val details: OllamaModelDetails? = null
)