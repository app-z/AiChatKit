package com.kmp.ollamechat.domain.usecase

import com.kmp.ollamechat.domain.datasource.CloudRuRepository
import com.kmp.ollamechat.domain.datasource.OllamaRepository
import com.kmp.ollamechat.domain.model.AiModelInfo
import com.kmp.ollamechat.domain.model.AiSource
import com.kmp.ollamechat.domain.model.OllamaMessage
import com.kmp.ollamechat.domain.model.StreamChatEvent
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OllamaModelsUseCaseTest {

    private lateinit var useCase: OllamaModelsUseCase
    private lateinit var fakeOllamaRepository: FakeOllamaRepository
    private lateinit var fakeCloudRuRepository: FakeCloudRuRepository

    @BeforeTest
    fun setup() {
        fakeOllamaRepository = FakeOllamaRepository()
        fakeCloudRuRepository = FakeCloudRuRepository()
        useCase = OllamaModelsUseCase(fakeOllamaRepository, fakeCloudRuRepository)
    }

    @Test
    fun `getOllamaModels returns models from repository`() = runTest {
        val expectedModels = listOf(
            AiModelInfo(aiSource = AiSource.Ollama, name = "Model 1", model = "model1", size = 100L, digest = "d1", modifiedAt = "2023-01-01"),
            AiModelInfo(aiSource = AiSource.Ollama, name = "Model 2", model = "model2", size = 200L, digest = "d2", modifiedAt = "2023-01-02")
        )
        fakeOllamaRepository.models = expectedModels

        val result = useCase.getModels(AiSource.Ollama)

        assertEquals(Result.success(expectedModels), result)
    }

    @Test
    fun `getCloudRuModels returns models from repository`() = runTest {
        val expectedModels = listOf(
            AiModelInfo(aiSource = AiSource.CloudRu, name = "Cloud Model 1", model = "cloud1", size = 150L, digest = "c1", modifiedAt = "2023-01-03"),
        )
        fakeCloudRuRepository.models = expectedModels

        val result = useCase.getModels(AiSource.CloudRu)

        assertEquals(Result.success(expectedModels), result)
    }

    @Test
    fun `getOllamaModels returns error when repository fails`() = runTest {
        val exception = Exception("Repository error")
        fakeOllamaRepository.shouldFail = true

        val result = useCase.getModels(AiSource.Ollama)

        assertTrue(result.isFailure)
        assertEquals(exception.message, result.exceptionOrNull()?.message)
    }

    private class FakeOllamaRepository : OllamaRepository {
        var models: List<AiModelInfo> = emptyList()
        var shouldFail: Boolean = false

        override suspend fun getModels(): Result<List<AiModelInfo>> {
            return if (shouldFail) {
                Result.failure(Exception("Repository error"))
            } else {
                Result.success(models)
            }
        }

        override fun sendPrompt(ollamaMessages: List<OllamaMessage>, modelName: String) = flowOf(
            StreamChatEvent.Done(null)
        )
    }

    private class FakeCloudRuRepository : CloudRuRepository {
        var models: List<AiModelInfo> = emptyList()
        var shouldFail: Boolean = false

        override suspend fun getModels(): Result<List<AiModelInfo>> {
            return if (shouldFail) {
                Result.failure(Exception("Repository error"))
            } else {
                Result.success(models)
            }
        }

        override fun sendPrompt(modelName: String, chatRequestMessages: List<com.kmp.ollamechat.domain.model.ChatRequestMessage>) = flowOf(
            StreamChatEvent.Done(null)
        )
    }
}
