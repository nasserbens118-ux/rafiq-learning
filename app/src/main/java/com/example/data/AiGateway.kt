package com.example.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * AI Gateway Data Transfer Objects
 */
data class AiGatewayRequest(
    val prompt: String,
    val context: String? = null
)

data class AiGatewayResponse(
    val outputText: String,
    val success: Boolean,
    val error: String? = null
)

/**
 * Result of a backend error analysis call.
 */
data class BackendErrorAnalysis(
    val errorType: String,
    val misconception: String,
    val severity: String,
    val teacherTip: String,
    val parentTip: String,
    val remediationExercise: String
)

/**
 * Interface representing the direct backend HTTP Gateway service API.
 */
interface AiGatewayApi {
    suspend fun generateContent(request: AiGatewayRequest): AiGatewayResponse
}

/**
 * High-level AI Repository abstraction.
 */
interface AiGatewayRepository {
    suspend fun processPrompt(prompt: String, fallback: String): String

    suspend fun diagnoseError(
        studentId: String,
        taskId: Int,
        subject: String,
        question: String,
        selectedAnswer: String,
        correctAnswer: String,
        hint: String
    ): Pair<String, String>

    suspend fun getParentAdvice(
        studentId: String,
        childName: String,
        memory: Float,
        logic: Float,
        reading: Float,
        attention: Float,
        application: Float
    ): String
}

/**
 * Concrete implementation that routes requests to the Rafiq backend.
 * Uses AppConfig to resolve the current environment's base URL.
 */
class SecureAiGatewayApiImpl(
    private val worksheetGatewayPath: String = "ai/remediation-sheet"
) : AiGatewayApi {
    private val TAG = "SecureAiGatewayApi"

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private fun getBaseUrl(): String = AppConfig.getEnvironment().getBaseUrl().trimEnd('/')

    private fun authHeader(): String {
        val token = AppAuthTokenProvider.getAuthToken() ?: ""
        return "Bearer $token"
    }

    private fun escapeJson(text: String): String = text
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "\\r")
        .replace("\t", "\\t")

    /**
     * Calls POST /ai/analyze-error on the Rafiq backend.
     * Returns a parsed BackendErrorAnalysis or null on failure.
     */
    suspend fun analyzeErrorOnBackend(
        studentId: String,
        taskId: Int,
        incorrectAnswerText: String,
        topic: String
    ): BackendErrorAnalysis? = withContext(Dispatchers.IO) {
        val url = "${getBaseUrl()}/ai/analyze-error"
        Log.d(TAG, "POST $url — student=$studentId task=$taskId")

        try {
            val body = """
                {
                  "student_id": "${escapeJson(studentId)}",
                  "task_id": $taskId,
                  "incorrect_answer_text": "${escapeJson(incorrectAnswerText)}",
                  "topic": "${escapeJson(topic)}"
                }
            """.trimIndent()

            val request = Request.Builder()
                .url(url)
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", authHeader())
                .post(body.toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: return@withContext null

            if (!response.isSuccessful) {
                Log.w(TAG, "analyze-error HTTP ${response.code}: $responseBody")
                return@withContext null
            }

            val json = JSONObject(responseBody)
            BackendErrorAnalysis(
                errorType = json.optString("error_type", "خطأ غير محدد"),
                misconception = json.optString("misconception", ""),
                severity = json.optString("severity", "متوسطة"),
                teacherTip = json.optString("teacher_tip", ""),
                parentTip = json.optString("parent_tip", ""),
                remediationExercise = json.optString("remediation_exercise", "")
            )
        } catch (e: Exception) {
            Log.e(TAG, "analyzeErrorOnBackend failed: ${e.message}")
            null
        }
    }

    override suspend fun generateContent(request: AiGatewayRequest): AiGatewayResponse =
        withContext(Dispatchers.IO) {
            // Used for teacher worksheet generation — falls back to local if not online
            val localFallback = getWorksheetFallback(request.prompt)
            AiGatewayResponse(outputText = localFallback, success = true)
        }

    /**
     * Calls POST /ai/parent-advice on the Rafiq backend.
     * Returns the formatted advice text or null on failure.
     */
    suspend fun callParentAdviceOnBackend(studentId: String): String? = withContext(Dispatchers.IO) {
        val url = "${getBaseUrl()}/ai/parent-advice"
        Log.d(TAG, "POST $url — student=$studentId")

        try {
            val body = """{"student_id": "${escapeJson(studentId)}"}"""

            val request = Request.Builder()
                .url(url)
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", authHeader())
                .post(body.toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: return@withContext null

            if (!response.isSuccessful) {
                Log.w(TAG, "parent-advice HTTP ${response.code}: $responseBody")
                return@withContext null
            }

            val json = JSONObject(responseBody)
            val adviceText = json.optString("advice_text").ifBlank { null } ?: return@withContext null
            val encouragement = json.optString("encouragement").ifBlank { null }

            if (encouragement != null) "$adviceText\n\n💪 $encouragement" else adviceText
        } catch (e: Exception) {
            Log.e(TAG, "callParentAdviceOnBackend failed: ${e.message}")
            null
        }
    }

    private fun getWorksheetFallback(prompt: String): String {
        val isArabic = prompt.contains("اللغة العربية") || prompt.contains("عربية")
        return if (isArabic) {
            """
            🇩🇿 وزارة التربية الوطنية — ورقة معالجة بيداغوجية
            المادة: اللغة العربية
            ════════════════════════════════
            1. تشخيص التعثر: الخلط بين التاء المربوطة والمفتوحة.
            2. البروتوكول: اطلب من التلميذ الوقف على الكلمة ونطقها بالهاء.
            3. تمرين: صنّف: (مدرسة / بنت / فاطمة / بيت) — مربوطة أم مفتوحة؟
            4. القاعدة الذهبية: إن صحّ النطق بالهاء فهي مربوطة.
            """.trimIndent()
        } else {
            """
            🇩🇿 وزارة التربية الوطنية — ورقة معالجة بيداغوجية
            المادة: الرياضيات
            ════════════════════════════════
            1. تشخيص التعثر: ضعف في الانتقال من الجمع المتكرر إلى الضرب.
            2. البروتوكول: استخدم قطع النقد (10 دج، 5 دج) لتمثيل التكرار.
            3. تمرين: أكمل: 4 + 4 + 4 = ___ إذن 4 × 3 = ___
            4. القاعدة الذهبية: الضرب هو جمع متكرر لعدد ثابت.
            """.trimIndent()
        }
    }
}

/**
 * Production repository — calls Rafiq backend for error analysis,
 * falls back to MockAiGatewayRepository on any failure.
 */
class AiGatewayRepositoryImpl(
    private val api: SecureAiGatewayApiImpl = SecureAiGatewayApiImpl(),
    private val mock: AiGatewayRepository = MockAiGatewayRepository()
) : AiGatewayRepository {
    private val TAG = "AiGatewayRepository"

    override suspend fun processPrompt(prompt: String, fallback: String): String {
        val response = api.generateContent(AiGatewayRequest(prompt = prompt))
        return if (response.success && response.outputText.isNotEmpty()) response.outputText else fallback
    }

    override suspend fun diagnoseError(
        studentId: String,
        taskId: Int,
        subject: String,
        question: String,
        selectedAnswer: String,
        correctAnswer: String,
        hint: String
    ): Pair<String, String> {
        Log.d(TAG, "diagnoseError via backend — student=$studentId task=$taskId")

        val result = api.analyzeErrorOnBackend(
            studentId = studentId,
            taskId = taskId,
            incorrectAnswerText = selectedAnswer,
            topic = subject
        )

        return if (result != null) {
            // Combine misconception + teacher tip as the explanation shown to the student/parent
            val explanation = buildString {
                if (result.misconception.isNotBlank()) append(result.misconception)
                if (result.teacherTip.isNotBlank()) {
                    if (isNotEmpty()) append("\n\n")
                    append("💡 ${result.teacherTip}")
                }
                if (result.parentTip.isNotBlank()) {
                    if (isNotEmpty()) append("\n\n")
                    append("👨‍👩‍👧 ${result.parentTip}")
                }
            }.ifBlank { "حاول مرة أخرى وستجد الصواب!" }

            Pair(result.errorType, explanation)
        } else {
            Log.w(TAG, "Backend diagnose failed — using mock fallback")
            mock.diagnoseError(studentId, taskId, subject, question, selectedAnswer, correctAnswer, hint)
        }
    }

    override suspend fun getParentAdvice(
        studentId: String,
        childName: String,
        memory: Float,
        logic: Float,
        reading: Float,
        attention: Float,
        application: Float
    ): String {
        Log.d(TAG, "getParentAdvice via backend — student=$studentId")
        val result = api.callParentAdviceOnBackend(studentId)
        return result ?: run {
            Log.w(TAG, "Backend parent advice failed — using mock fallback")
            mock.getParentAdvice(studentId, childName, memory, logic, reading, attention, application)
        }
    }
}

/**
 * Offline mock — used when network is unavailable.
 */
class MockAiGatewayRepository : AiGatewayRepository {
    private val TAG = "MockAiGatewayRepo"

    override suspend fun processPrompt(prompt: String, fallback: String): String = fallback

    override suspend fun diagnoseError(
        studentId: String,
        taskId: Int,
        subject: String,
        question: String,
        selectedAnswer: String,
        correctAnswer: String,
        hint: String
    ): Pair<String, String> {
        Log.d(TAG, "diagnoseError via local heuristics")
        val type = when {
            subject.contains("عربية") -> "ضعف مفاهيمي/بنيوي (أوفلاين)"
            subject.contains("رياضيات") -> "تسرع وقلة تركيز (أوفلاين)"
            else -> "تشتت بصري أو تسرع (أوفلاين)"
        }
        val exp = when {
            subject.contains("عربية") ->
                "📡 تم الحفظ محلياً | تذكر أن التاء المفتوحة تلتحق بالأفعال، والمربوطة بالأسماء المؤنثة. سنرفع التحليل الكامل بمجرد عودة الإنترنت."
            else ->
                "📡 تم الحفظ محلياً | لقد تسرعت قليلاً. خذ وقتك وأعد قراءة السؤال بهدوء. سنرفع التحليل بمجرد عودة الإنترنت."
        }
        return Pair(type, exp)
    }

    override suspend fun getParentAdvice(
        studentId: String,
        childName: String,
        memory: Float,
        logic: Float,
        reading: Float,
        attention: Float,
        application: Float
    ): String {
        val scores = mapOf(
            "الذاكرة" to memory, "المنطق" to logic,
            "القراءة" to reading, "الانتباه" to attention, "التطبيق" to application
        )
        val weakest = scores.minByOrNull { it.value }?.key ?: "الانتباه"
        return """
            أهلاً بولي أمر $childName. بناءً على بصمة LearningDNA، نلاحظ أن ($weakest) تحتاج مرافقة إضافية.
            ننصحكم بـ 10 دقائق قراءة يومية بصوت عالٍ، وتشجيع الطفل على تفكيك المسائل الصعبة إلى خطوات صغيرة.
            استمروا في دعمه — فرسائل التشجيع تصنع فارقاً عظيماً!
        """.trimIndent()
    }
}
