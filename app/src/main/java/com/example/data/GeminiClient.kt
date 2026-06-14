package com.example.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Unified facade for all AI behaviors in Rafiq Learning.
 * Routes through AiGatewayRepository — no direct Gemini API key exposure.
 */
object GeminiClient {
    private const val TAG = "GeminiClient"

    var isUsingSecureBackendGateway: Boolean = true

    private val secureRepository: AiGatewayRepository = AiGatewayRepositoryImpl()
    private val mockRepository: AiGatewayRepository = MockAiGatewayRepository()

    private val currentRepository: AiGatewayRepository
        get() = if (isUsingSecureBackendGateway) secureRepository else mockRepository

    fun isApiKeyPresent(): Boolean = false

    suspend fun getGeminiResponse(prompt: String, fallbackResponse: String): String =
        withContext(Dispatchers.IO) {
            currentRepository.processPrompt(prompt, fallbackResponse)
        }

    /**
     * Diagnoses a student's wrong answer.
     * Now passes studentId + taskId so the backend can enrich the analysis
     * with curriculum context and LearningDNA.
     */
    suspend fun diagnoseError(
        studentId: String,
        taskId: Int,
        subject: String,
        question: String,
        selectedAnswer: String,
        correctAnswer: String,
        hint: String
    ): Pair<String, String> = withContext(Dispatchers.IO) {
        Log.d(TAG, "diagnoseError — student=$studentId task=$taskId")
        currentRepository.diagnoseError(
            studentId, taskId, subject, question, selectedAnswer, correctAnswer, hint
        )
    }

    suspend fun getParentAdvice(
        studentId: String,
        childName: String,
        memory: Float,
        logic: Float,
        reading: Float,
        attention: Float,
        application: Float
    ): String = withContext(Dispatchers.IO) {
        currentRepository.getParentAdvice(studentId, childName, memory, logic, reading, attention, application)
    }
}
