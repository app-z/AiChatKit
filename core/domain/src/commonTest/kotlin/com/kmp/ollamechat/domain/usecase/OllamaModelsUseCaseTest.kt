package com.kmp.ollamechat.domain.usecase

import com.kmp.ollamechat.domain.datasource.OllamaRepository
import com.kmp.ollamechat.domain.model.OllamaModel
import com.kmp.ollamechat.domain.model.OllamaMessage
import com.kmp.ollamechat.domain.model.StreamOllamaEvent
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OllamaModelsUseCaseTest {

    private lateinit var useCase: OllamaModelsUseCase
    private lateinit var fakeRepository: FakeOllamaRepository

    @BeforeTest
    fun setup() {
        fakeRepository = FakeOllamaRepository()
        useCase = OllamaModelsUseCase(fakeRepository)
    }

    @Test
    fun `getOllamaModels returns models from repository`() = runTest {
        val expectedModels = listOf(
            OllamaModel(name = "Model 1", model = "model1", size = 100L, digest = "d1", modifiedAt = "2023-01-01"),
            OllamaModel(name = "Model 2", model = "model2", size = 200L, digest = "d2", modifiedAt = "2023-01-02")
        )
        fakeRepository.models = expectedModels

        val result = useCase.getOllamaModels()

        assertEquals(Result.success(expectedModels), result)
    }

    @Test
    fun `getOllamaModels returns error when repository fails`() = runTest {
        val exception = Exception("Repository error")
        fakeRepository.shouldFail = true

        val result = useCase.getOllamaModels()

        assertTrue(result.isFailure)
        assertEquals(exception.message, result.exceptionOrNull()?.message)
    }

    private class FakeOllamaRepository : OllamaRepository {
        var models: List<OllamaModel> = emptyList()
        var shouldFail: Boolean = false

        override suspend fun getModels(): Result<List<OllamaModel>> {
            return if (shouldFail) {
                Result.failure(Exception("Repository error"))
            } else {
                Result.success(models)
            }
        }

        override fun sendPrompt(ollamaMessages: List<OllamaMessage>, modelName: String) = flowOf(
            StreamOllamaEvent.Done(null)
        )
    }
}
