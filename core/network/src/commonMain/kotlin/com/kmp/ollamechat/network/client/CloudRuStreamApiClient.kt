package com.kmp.ollamechat.network.client

import com.kmp.aichatkit.BuildKonfig
import com.kmp.aichatkit.Logger
import com.kmp.ollamechat.domain.model.StreamChatEvent
import com.kmp.ollamechat.network.datasource.model.CloudRuChatRequestDto
import com.kmp.ollamechat.network.datasource.model.StreamChatResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.accept
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.utils.io.readLine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json

const val CLOUD_RU_CHAT_BASE_URL = "https://foundation-models.api.cloud.ru"


class CloudRuStreamApiClient(
    private val httpClient: HttpClient,
    private val apiKeyProvider: () -> String = { BuildKonfig.CLOUD_RU_API_KEY },
) {

    fun sendChatMessageStreaming(
        serverUrl: String = CLOUD_RU_CHAT_BASE_URL,
        request: CloudRuChatRequestDto
    ): Flow<StreamChatEvent> = flow {
        val apiKey = apiKeyProvider()

        val response = httpClient.post("$serverUrl/v1/chat/completions") {
            header("Authorization", "Bearer $apiKey")
            contentType(ContentType.Application.Json)
            accept(ContentType.Text.EventStream)
            setBody(request.copy(stream = true))
        }

        val channel = response.bodyAsChannel()

        while (!channel.isClosedForRead) {
            val line = channel.readLine() ?: break

            if (line.startsWith("data: ")) {
                val jsonChunk = line.removePrefix("data: ")
                if (jsonChunk == "[DONE]") {
                    emit(StreamChatEvent.Done(-1))
                    return@flow
                }

                val delta = parseDelta(jsonChunk)
                if (delta != null) {
                    emit(delta)
                    if (delta is StreamChatEvent.Done) {
                        return@flow
                    }
                }
            }
        }
        emit(StreamChatEvent.Done(-1))
    }

    private val json = Json { ignoreUnknownKeys = true }

    fun parseDelta(raw: String): StreamChatEvent? {
        val cleanJson = raw.removePrefix("data: ").trim()
        if (cleanJson.isEmpty()) return null

        if (cleanJson == "[DONE]") {
            return StreamChatEvent.Done(-1)
        }

        return try {
            val response = json.decodeFromString<StreamChatResponseDto>(cleanJson)

            val choice = response.choices.firstOrNull()
            if (choice == null && response.usage != null) {
                return StreamChatEvent.Done(response.usage.completionTokens ?: -1)
            }

            response.choices.firstOrNull()?.finishReason?.let {
                return StreamChatEvent.Done(response.usage?.completionTokens)
            }

            val msg = response.choices.firstOrNull()?.delta

            msg?.reasoningContent?.takeIf { it.isNotEmpty() }?.let {
                return StreamChatEvent.Thinking(it)
            }

            msg?.content?.takeIf { it.isNotEmpty() }?.let {
                return StreamChatEvent.Token(it)
            }

            null

        } catch (ex: Exception) {
            if(ex is CancellationException) throw ex
            else {
                Logger.d("Parse error: ${ex.message} for JSON: $cleanJson")
                return StreamChatEvent.Error(
                    "Parse error: ${ex.message} for JSON: $cleanJson",
                    ex
                )
            }
        }
    }
}
