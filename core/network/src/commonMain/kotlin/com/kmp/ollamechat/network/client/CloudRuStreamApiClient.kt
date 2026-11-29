package com.kmp.ollamechat.network.client

import com.kmp.aichatkit.BuildKonfig
import com.kmp.aichatkit.Logger
import com.kmp.ollamechat.domain.model.StreamChatEvent
import com.kmp.ollamechat.network.client.model.ApiErrorResponseDto
import com.kmp.ollamechat.network.datasource.model.CloudRuChatRequestDto
import com.kmp.ollamechat.network.datasource.model.StreamChatResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.accept
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.utils.io.readLine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json



class CloudRuStreamApiClient(
    private val httpClient: HttpClient,
    private val serversConfig: ServersConfig,
    private val apiKey: String = BuildKonfig.CLOUD_RU_API_KEY,
) {

    fun sendChatMessageStreaming(
        serverUrl: String = serversConfig.getCloudRuServerUrl(),
        request: CloudRuChatRequestDto
    ): Flow<StreamChatEvent> = flow {

        val response = try {
            httpClient.post("$serverUrl/v1/chat/completions") {
                header("Authorization", "Bearer $apiKey")
                contentType(ContentType.Application.Json)
                accept(ContentType.Text.EventStream)
                setBody(request.copy(stream = true))
            }
        } catch (ex: Exception) {
            if (ex is CancellationException) throw ex
            emit(StreamChatEvent.Error("Network error: ${ex.message}", ex))
            return@flow
        }

        if (!response.status.isSuccess()) {
            val errorBody = response.bodyAsText()
            val errorMessage = parseApiError(errorBody, response.status.value)
            Logger.d("API Error (${response.status.value}): $errorBody")
            emit(StreamChatEvent.Error(errorMessage))
            return@flow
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
            if (ex is CancellationException) throw ex
            else {
                Logger.d("Parse error: ${ex.message} for JSON: $cleanJson")
                return StreamChatEvent.Error(
                    "Parse error: ${ex.message} for JSON: $cleanJson",
                    ex
                )
            }
        }
    }

    private fun parseApiError(rawBody: String, statusCode: Int): String {
        return try {
            val errorResponse = json.decodeFromString<ApiErrorResponseDto>(rawBody)
            val detail = errorResponse.error
            if (detail != null) {
                // Можно маппить конкретные коды в понятные пользователю сообщения
                when (detail.code) {
                    "model_not_found" -> "Выбранная модель не найдена или недоступна (${detail.message})"
                    else -> detail.message ?: "Ошибка API (код: ${detail.code ?: statusCode})"
                }
            } else {
                "Ошибка сервера ($statusCode): $rawBody"
            }
        } catch (ex: Exception) {
            "Ошибка сервера ($statusCode): $rawBody"
        }
    }
}
