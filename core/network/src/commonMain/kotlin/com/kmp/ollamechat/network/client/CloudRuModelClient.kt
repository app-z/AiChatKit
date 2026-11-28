package com.kmp.ollamechat.network.client

import com.kmp.ollamechat.domain.model.CloudRuModelDto
import com.kmp.ollamechat.domain.model.CloudRuModelsResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class CloudRuModelClient(
    private val httpClient: HttpClient
) {
    suspend fun getModelsTag(
        serverUrl: String
    ): Result<List<CloudRuModelDto>> {
        val response: HttpResponse = httpClient.get("${serverUrl}/v1/models") {
            contentType(ContentType.Application.Json)
        }
        return try {
            if (response.status.isSuccess()) {
                Result.success(response.body<CloudRuModelsResponse>().data)
            } else {
                Result.failure(IOException("CloudRu returned ${response.status}"))
            }
        } catch (ex: Exception) {
            if (ex is CancellationException) throw ex else
                Result.failure(ex)
        }
    }
}
