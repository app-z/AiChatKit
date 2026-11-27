package com.kmp.ollamechat.network.client

import com.kmp.ollamechat.domain.model.OllamaMessage
import com.kmp.ollamechat.domain.model.StreamOllamaEvent
import com.kmp.ollamechat.network.client.model.OllamaChatChunk
import io.ktor.client.*
import io.ktor.client.engine.mock.*
import io.ktor.http.*
import io.ktor.utils.io.*
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StreamOllamaClientTest {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    @Test
    fun `streamChat emits tokens and thinking when successful`() = runTest {
        val mockEngine = MockEngine { request ->
            respond(
                content = ByteReadChannel("""
                    {"model":"test","message":{"role":"assistant","content":"Thinking...","thinking":"I am thinking"},"done":false}
                    {"model":"test","message":{"role":"assistant","content":"Hello"},"done":false}
                    {"model":"test","message":{"role":"assistant","content":"","thinking":""},"done":true,"eval_count":10}
                """.trimIndent()),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val client = HttpClient(mockEngine) {
            install(io.ktor.client.plugins.contentnegotiation.ContentNegotiation) {
                // Note: I'm not using ContentNegotiation in the client itself, it uses Json.decodeFromString
            }
        }
        val streamClient = StreamOllamaClient(client, json)

        val events = streamClient.streamChat(
            serverUrl = "http://localhost:11434",
            ollamaMessages = listOf(OllamaMessage(role = com.kmp.ollamechat.domain.model.ChatRole.USER, content = "hi")),
            modelId = "test"
        ).toList()

        val thinkingEvents = events.filterIsInstance<StreamOllamaEvent.Thinking>()
        val tokenEvents = events.filterIsInstance<StreamOllamaEvent.Token>()
        val doneEvents = events.filterIsInstance<StreamOllamaEvent.Done>()

        assertEquals(1, thinkingEvents.size)
        assertEquals("I am thinking", thinkingEvents.first().text)
        assertEquals(1, tokenEvents.size)
        assertEquals("Hello", tokenEvents.first().text)
        assertEquals(1, doneEvents.size)
        assertEquals(10, doneEvents.first().evalCount)
    }

    @Test
    fun `streamChat emits error when server returns 500`() = runTest {
        val mockEngine = MockEngine {
            respond(
                content = "Internal Server Error",
                status = HttpStatusCode.InternalServerError,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Text.Plain.toString())
            )
        }
        val client = HttpClient(mockEngine)
        val streamClient = StreamOllamaClient(client, json)

        val events = streamClient.streamChat(
            serverUrl = "http://localhost:11434",
            ollamaMessages = listOf(OllamaMessage(role = com.kmp.ollamechat.domain.model.ChatRole.USER, content = "hi")),
            modelId = "test"
        ).toList()

        val errorEvents = events.filterIsInstance<StreamOllamaEvent.Error>()
        assertEquals(1, errorEvents.size)
        assertTrue(errorEvents.first().message.contains("500"))
    }

    @Test
    fun `streamChat emits error when JSON is malformed`() = runTest {
        val mockEngine = MockEngine {
            respond(
                content = ByteReadChannel("""
                    {"model":"test","message":{"role":"assistant","content":"part1"}
                    {"model":"test","message":{"role":"assistant","content":"part2","done":true}
                """.trimIndent()),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val client = HttpClient(mockEngine)
        val streamClient = StreamOllamaClient(client, json)

        val events = streamClient.streamChat(
            serverUrl = "http://localhost:11434",
            ollamaMessages = listOf(OllamaMessage(role = com.kmp.ollamechat.domain.model.ChatRole.USER, content = "hi")),
            modelId = "test"
        ).toList()

        val errorEvents = events.filterIsInstance<StreamOllamaEvent.Error>()
        assertTrue(errorEvents.isNotEmpty())
        assertTrue(errorEvents.first().message.contains("Failed to parse chunk"))
    }
}
