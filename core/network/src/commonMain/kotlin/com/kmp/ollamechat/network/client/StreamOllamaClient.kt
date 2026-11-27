package com.kmp.ollamechat.network.client

import com.kmp.ollamechat.domain.model.OllamaMessage
import com.kmp.ollamechat.domain.model.StreamOllamaEvent
import com.kmp.ollamechat.network.client.mapper.toChatMessageDtoList
import com.kmp.ollamechat.network.client.model.OllamaChatChunk
import com.kmp.ollamechat.network.datasource.model.OllamaChatRequest
import io.ktor.client.HttpClient
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.preparePost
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

class StreamOllamaClient(
    private val client: HttpClient,
    private val json: Json
) {
    fun streamChat(
        serverUrl: String,
        ollamaMessages: List<OllamaMessage>,
        modelId: String,
    ): Flow<StreamOllamaEvent> = flow {
        val cleanUrl = serverUrl.trimEnd('/')

        try {
            client.preparePost("$cleanUrl/api/chat") {
                contentType(ContentType.Application.Json)
                setBody(
                    OllamaChatRequest(
                        model = modelId,
                        messages = ollamaMessages.toChatMessageDtoList(),
                        keepAlive = "10m",
                        stream = true
                    )
                )
            }.execute { response ->
                if (!response.status.isSuccess()) {
                    val errorBody = runCatching { response.bodyAsText() }.getOrNull()
                    emit(
                        StreamOllamaEvent.Error(
                            "HTTP ${response.status.value}: ${errorBody ?: response.status.description}"
                        )
                    )
                    return@execute
                }

                val channel = response.bodyAsChannel()
                var isDone = false

                while (!channel.isClosedForRead) {
                    val line = channel.readLine() ?: break
                    if (line.isBlank()) continue

                    val chunk = try {
                        json.decodeFromString<OllamaChatChunk>(line)
                    } catch (e: Exception) {
                        emit(StreamOllamaEvent.Error("Failed to parse chunk: $line", e))
                        return@execute
                    }

                    if (chunk.error != null) {
                        emit(StreamOllamaEvent.Error(chunk.error))
                        return@execute
                    }

                    chunk.message?.thinking?.takeIf { it.isNotEmpty() }?.let {
                        emit(StreamOllamaEvent.Thinking(it))
                    }

                    chunk.message?.content?.takeIf { it.isNotEmpty() }?.let {
                        emit(StreamOllamaEvent.Token(it))
                    }

                    if (chunk.done) {
                        isDone = true
                        emit(StreamOllamaEvent.Done(chunk.evalCount))
                        break
                    }
                }

                // Is connection broken ?
                if (!isDone) {
                    emit(StreamOllamaEvent.Error("Stream closed unexpectedly before completion"))
                }
            }
        } catch (ex: CancellationException) {
            throw ex
        } catch (ex: ResponseException) {
            emit(StreamOllamaEvent.Error("HTTP ${ex.response.status.value}", ex))
        } catch (ex: Exception) {
            emit(StreamOllamaEvent.Error(ex.message ?: "Unknown error", ex))
        }
    }
}
