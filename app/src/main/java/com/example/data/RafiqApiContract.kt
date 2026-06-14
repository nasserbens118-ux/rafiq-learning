package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.coroutines.delay
import retrofit2.http.*

// ==========================================
// 1. DATA TRANSFER OBJECTS (DTOs)
// ==========================================

// --- AUTH DTOs ---

@JsonClass(generateAdapter = true)
data class UserAccountDto(
    @Json(name = "id") val id: Int,
    @Json(name = "user_id") val userId: String,
    @Json(name = "email") val email: String,
    @Json(name = "role") val role: String,
    @Json(name = "full_name") val fullName: String,
    @Json(name = "linked_student_name") val linkedStudentName: String?,
    @Json(name = "school_code") val schoolCode: String?,
    @Json(name = "is_premium_subscriber") val isPremiumSubscriber: Boolean,
    @Json(name = "tenant_id") val tenantId: String?,
    @Json(name = "school_id") val schoolId: String?
)

@JsonClass(generateAdapter = true)
data class StudentProfileDto(
    @Json(name = "id") val id: Int,
    @Json(name = "student_id") val studentId: String,
    @Json(name = "name") val name: String,
    @Json(name = "score") val score: Int,
    @Json(name = "level") val level: Int,
    @Json(name = "streak") val streak: Int,
    @Json(name = "avatar_url") val avatarUrl: String,
    @Json(name = "active_subject") val activeSubject: String,
    @Json(name = "parent_id") val parentId: String?,
    @Json(name = "school_id") val schoolId: String?,
    @Json(name = "class_id") val classId: String?,
    @Json(name = "tenant_id") val tenantId: String?,
    @Json(name = "memory_score") val memoryScore: Float,
    @Json(name = "logic_score") val logicScore: Float,
    @Json(name = "reading_speed_score") val readingSpeedScore: Float,
    @Json(name = "attention_score") val attentionScore: Float,
    @Json(name = "application_score") val applicationScore: Float
)

@JsonClass(generateAdapter = true)
data class TeacherProfileDto(
    @Json(name = "teacher_id") val teacherId: String,
    @Json(name = "user_id") val userId: String,
    @Json(name = "full_name") val fullName: String,
    @Json(name = "school_id") val schoolId: String,
    @Json(name = "class_count") val classCount: Int,
    @Json(name = "tenant_id") val tenantId: String
)

@JsonClass(generateAdapter = true)
data class LoginRequest(
    @Json(name = "email") val email: String,
    @Json(name = "password_hash") val passwordHash: String
)

@JsonClass(generateAdapter = true)
data class LoginResponse(
    @Json(name = "token") val token: String,
    @Json(name = "user_session") val userSession: UserAccountDto
)

@JsonClass(generateAdapter = true)
data class RegisterParentRequest(
    @Json(name = "full_name") val fullName: String,
    @Json(name = "email") val email: String,
    @Json(name = "password_hash") val passwordHash: String
)

@JsonClass(generateAdapter = true)
data class RegisterParentResponse(
    @Json(name = "token") val token: String,
    @Json(name = "user_session") val userSession: UserAccountDto
)

@JsonClass(generateAdapter = true)
data class CreateChildRequest(
    @Json(name = "name") val name: String,
    @Json(name = "level") val level: Int,
    @Json(name = "parent_id") val parentId: String
)

@JsonClass(generateAdapter = true)
data class CreateChildResponse(
    @Json(name = "student_profile") val studentProfile: StudentProfileDto
)

@JsonClass(generateAdapter = true)
data class RegisterTeacherRequest(
    @Json(name = "full_name") val fullName: String,
    @Json(name = "email") val email: String,
    @Json(name = "password_hash") val passwordHash: String,
    @Json(name = "school_code") val schoolCode: String
)

@JsonClass(generateAdapter = true)
data class RegisterTeacherResponse(
    @Json(name = "token") val token: String,
    @Json(name = "teacher_profile") val teacherProfile: TeacherProfileDto
)

@JsonClass(generateAdapter = true)
data class SessionResponse(
    @Json(name = "user_account") val userAccount: UserAccountDto,
    @Json(name = "token") val token: String,
    @Json(name = "role") val role: String
)

@JsonClass(generateAdapter = true)
data class BaseResponseDto(
    @Json(name = "success") val success: Boolean,
    @Json(name = "message") val message: String
)


// --- LEARNING DTOs ---

@JsonClass(generateAdapter = true)
data class StudentDashboardDto(
    @Json(name = "student_id") val studentId: String,
    @Json(name = "score") val score: Int,
    @Json(name = "level") val level: Int,
    @Json(name = "streak") val streak: Int,
    @Json(name = "memory_score") val memoryScore: Float,
    @Json(name = "logic_score") val logicScore: Float,
    @Json(name = "reading_speed_score") val readingSpeedScore: Float,
    @Json(name = "attention_score") val attentionScore: Float,
    @Json(name = "application_score") val applicationScore: Float,
    @Json(name = "active_subject") val activeSubject: String
)

@JsonClass(generateAdapter = true)
data class SubmitAnswerRequest(
    @Json(name = "student_id") val studentId: String,
    @Json(name = "task_id") val taskId: Int,
    @Json(name = "is_correct") val isCorrect: Boolean,
    @Json(name = "time_spent_seconds") val timeSpentSeconds: Int,
    @Json(name = "user_selection") val userSelection: String
)

@JsonClass(generateAdapter = true)
data class SubmitAnswerResponse(
    @Json(name = "updated_score") val updatedScore: Int,
    @Json(name = "streak") val streak: Int,
    @Json(name = "level_up") val levelUp: Boolean,
    @Json(name = "feedback") val feedback: String
)

@JsonClass(generateAdapter = true)
data class UpdateLearningDnaRequest(
    @Json(name = "student_id") val studentId: String,
    @Json(name = "memory_score") val memoryScore: Float,
    @Json(name = "logic_score") val logicScore: Float,
    @Json(name = "reading_speed_score") val readingSpeedScore: Float,
    @Json(name = "attention_score") val attentionScore: Float,
    @Json(name = "application_score") val applicationScore: Float
)

@JsonClass(generateAdapter = true)
data class LearningDnaDto(
    @Json(name = "memory_score") val memoryScore: Float,
    @Json(name = "logic_score") val logicScore: Float,
    @Json(name = "reading_speed_score") val readingSpeedScore: Float,
    @Json(name = "attention_score") val attentionScore: Float,
    @Json(name = "application_score") val applicationScore: Float
)

@JsonClass(generateAdapter = true)
data class UpdateLearningDnaResponse(
    @Json(name = "success") val success: Boolean,
    @Json(name = "message") val message: String,
    @Json(name = "updated_dna") val updatedDna: LearningDnaDto
)

@JsonClass(generateAdapter = true)
data class SubjectReportDto(
    @Json(name = "subject_name") val subjectName: String,
    @Json(name = "lessons_completed") val lessonsCompleted: Int,
    @Json(name = "academic_score") val academicScore: Int
)

@JsonClass(generateAdapter = true)
data class WeeklyReportDto(
    @Json(name = "student_id") val studentId: String,
    @Json(name = "week_start_date") val weekStartDate: String,
    @Json(name = "overall_performance") val overallPerformance: Int,
    @Json(name = "ai_evaluation_feedback") val aiEvaluationFeedback: String,
    @Json(name = "subject_breakdown") val subjectBreakdown: List<SubjectReportDto>
)


// --- TEACHER DTOs ---

@JsonClass(generateAdapter = true)
data class ClassGroupDto(
    @Json(name = "class_id") val classId: String,
    @Json(name = "school_id") val schoolId: String,
    @Json(name = "name") val name: String,
    @Json(name = "grade_level") val gradeLevel: Int,
    @Json(name = "teacher_id") val teacherId: String,
    @Json(name = "tenant_id") val tenantId: String
)

@JsonClass(generateAdapter = true)
data class RiskAlertDto(
    @Json(name = "student_id") val studentId: String,
    @Json(name = "name") val name: String,
    @Json(name = "risk_factor") val riskFactor: Float,
    @Json(name = "risk_type") val riskType: String,
    @Json(name = "remedial_action_suggested") val remedialActionSuggested: String
)

@JsonClass(generateAdapter = true)
data class GenerateRemediationRequest(
    @Json(name = "class_id") val classId: String,
    @Json(name = "topic") val topic: String,
    @Json(name = "severity_level") val severityLevel: String
)

@JsonClass(generateAdapter = true)
data class GenerateRemediationResponse(
    @Json(name = "remediation_plan_id") val remediationPlanId: String,
    @Json(name = "exercise_list") val exerciseList: List<String>,
    @Json(name = "title") val title: String,
    @Json(name = "ai_instructions") val aiInstructions: String
)


// --- AI DTOs ---

@JsonClass(generateAdapter = true)
data class AnalyzeErrorRequest(
    @Json(name = "student_id") val studentId: String,
    @Json(name = "task_id") val taskId: Int,
    @Json(name = "incorrect_answer_text") val incorrectAnswerText: String,
    @Json(name = "topic") val topic: String
)

@JsonClass(generateAdapter = true)
data class AnalyzeErrorResponse(
    @Json(name = "misconception_identified") val misconceptionIdentified: String,
    @Json(name = "pedagogical_tip") val pedagogicalTip: String,
    @Json(name = "severity_level") val severityLevel: String
)

@JsonClass(generateAdapter = true)
data class ParentAdviceRequest(
    @Json(name = "student_id") val studentId: String,
    @Json(name = "language_style") val languageStyle: String // "arabic_fusha" or "algerian_darja"
)

@JsonClass(generateAdapter = true)
data class ParentAdviceResponse(
    @Json(name = "advice_text") val adviceText: String,
    @Json(name = "takeaways") val takeaways: List<String>
)

@JsonClass(generateAdapter = true)
data class RemediationSheetRequest(
    @Json(name = "student_id") val studentId: String,
    @Json(name = "active_subject") val activeSubject: String,
    @Json(name = "grade_level") val gradeLevel: Int
)

@JsonClass(generateAdapter = true)
data class RemediationSheetResponse(
    @Json(name = "sheet_id") val sheetId: String,
    @Json(name = "worksheet_html") val worksheetHtml: String,
    @Json(name = "recommended_questions") val recommendedQuestions: List<String>
)


// --- BILLING DTOs ---

@JsonClass(generateAdapter = true)
data class SubscriptionPlanDto(
    @Json(name = "plan_id") val planId: String,
    @Json(name = "name") val name: String,
    @Json(name = "price_dzd") val priceDzd: Double,
    @Json(name = "max_students") val maxStudents: Int,
    @Json(name = "billing_period_days") val billingPeriodDays: Int,
    @Json(name = "is_enterprise") val isEnterprise: Boolean
)

@JsonClass(generateAdapter = true)
data class StartSubscriptionRequest(
    @Json(name = "tenant_id") val tenantId: String,
    @Json(name = "plan_id") val planId: String,
    @Json(name = "coupon_code") val couponCode: String?
)

@JsonClass(generateAdapter = true)
data class StartSubscriptionResponse(
    @Json(name = "subscription_id") val subscriptionId: String,
    @Json(name = "starts_at") val startsAt: Long,
    @Json(name = "expires_at") val expiresAt: Long,
    @Json(name = "status") val status: String
)

@JsonClass(generateAdapter = true)
data class CreateCheckoutSessionRequest(
    @Json(name = "plan_id") val planId: String,
    @Json(name = "tenant_id") val tenantId: String,
    @Json(name = "success_url") val successUrl: String,
    @Json(name = "cancel_url") val cancelUrl: String
)

@JsonClass(generateAdapter = true)
data class CreateCheckoutSessionResponse(
    @Json(name = "checkout_url") val checkoutUrl: String,
    @Json(name = "session_id") val sessionId: String
)

@JsonClass(generateAdapter = true)
data class BillingWebhookRequest(
    @Json(name = "event") val event: String,
    @Json(name = "payload") val payload: Map<String, String>
)

@JsonClass(generateAdapter = true)
data class InvoiceDto(
    @Json(name = "invoice_id") val invoiceId: String,
    @Json(name = "amount_dzd") val amountDzd: Double,
    @Json(name = "issued_at") val issuedAt: Long,
    @Json(name = "status") val status: String,
    @Json(name = "plan_id") val planId: String
)


// --- ADMIN DTOs ---

@JsonClass(generateAdapter = true)
data class SaaSMetricsResponseDto(
    @Json(name = "mrr_dzd") val mrrDzd: Double,
    @Json(name = "active_users") val activeUsers: Int,
    @Json(name = "trial_count") val trialCount: Int,
    @Json(name = "school_count") val schoolCount: Int,
    @Json(name = "conversion_rate") val conversionRate: Float,
    @Json(name = "churn_rate") val churnRate: Float
)

@JsonClass(generateAdapter = true)
data class SchoolResponseDto(
    @Json(name = "school_id") val schoolId: String,
    @Json(name = "name") val name: String,
    @Json(name = "branch_name") val branchName: String,
    @Json(name = "tenant_id") val tenantId: String,
    @Json(name = "active_teachers_count") val activeTeachersCount: Int,
    @Json(name = "active_students_count") val activeStudentsCount: Int
)

@JsonClass(generateAdapter = true)
data class SubscriptionResponseDto(
    @Json(name = "subscription_id") val subscriptionId: String,
    @Json(name = "tenant_id") val tenantId: String,
    @Json(name = "school_id") val schoolId: String?,
    @Json(name = "plan_id") val planId: String,
    @Json(name = "status") val status: String,
    @Json(name = "starts_at") val startsAt: Long,
    @Json(name = "expires_at") val expiresAt: Long
)


@JsonClass(generateAdapter = true)
data class BackendTaskDto(
    @Json(name = "task_id") val taskId: String,
    @Json(name = "subject") val subject: String,
    @Json(name = "grade_level") val gradeLevel: Int,
    @Json(name = "topic") val topic: String,
    @Json(name = "question_text") val questionText: String,
    @Json(name = "option_a") val optionA: String,
    @Json(name = "option_b") val optionB: String,
    @Json(name = "option_c") val optionC: String,
    @Json(name = "correct_option") val correctOption: String,
    @Json(name = "cognitive_skill") val cognitiveSkill: String?,
    @Json(name = "error_type_hint") val errorTypeHint: String?
)

@JsonClass(generateAdapter = true)
data class DailyTasksResponse(
    @Json(name = "tasks") val tasks: List<BackendTaskDto>,
    @Json(name = "focus_skill") val focusSkill: String?,
    @Json(name = "grade_applied") val gradeApplied: Int?
)

// ==========================================
// 2. RETROFIT API SERVICE INTERFACES
// ==========================================

interface AuthService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("auth/register-parent")
    suspend fun registerParent(@Body request: RegisterParentRequest): RegisterParentResponse

    @POST("auth/create-child")
    suspend fun createChild(
        @Header("Authorization") token: String,
        @Body request: CreateChildRequest
    ): CreateChildResponse

    @POST("auth/register-teacher")
    suspend fun registerTeacher(@Body request: RegisterTeacherRequest): RegisterTeacherResponse

    @POST("auth/logout")
    suspend fun logout(@Header("Authorization") token: String): BaseResponseDto

    @GET("auth/session")
    suspend fun fetchSession(@Header("Authorization") token: String): SessionResponse
}

interface LearningService {
    @GET("students/{id}/dashboard")
    suspend fun getStudentDashboard(
        @Header("Authorization") token: String,
        @Path("id") studentId: String
    ): StudentDashboardDto

    @POST("answers")
    suspend fun submitAnswer(
        @Header("Authorization") token: String,
        @Body request: SubmitAnswerRequest
    ): SubmitAnswerResponse

    @POST("learning-dna/update")
    suspend fun updateLearningDna(
        @Header("Authorization") token: String,
        @Body request: UpdateLearningDnaRequest
    ): UpdateLearningDnaResponse

    @GET("reports/weekly/{studentId}")
    suspend fun getWeeklyReport(
        @Header("Authorization") token: String,
        @Path("studentId") studentId: String
    ): WeeklyReportDto

    @GET("tasks/daily/{studentId}")
    suspend fun getDailyTasks(
        @Header("Authorization") token: String,
        @Path("studentId") studentId: String,
        @Query("count") count: Int = 5
    ): DailyTasksResponse
}

interface TeacherService {
    @GET("schools/{schoolId}/classes")
    suspend fun getSchoolClasses(
        @Header("Authorization") token: String,
        @Path("schoolId") schoolId: String
    ): List<ClassGroupDto>

    @GET("classes/{classId}/students")
    suspend fun getClassStudents(
        @Header("Authorization") token: String,
        @Path("classId") classId: String
    ): List<StudentProfileDto>

    @GET("classes/{classId}/risk-alerts")
    suspend fun getClassRiskAlerts(
        @Header("Authorization") token: String,
        @Path("classId") classId: String
    ): List<RiskAlertDto>

    @POST("remediation/generate")
    suspend fun generateRemediation(
        @Header("Authorization") token: String,
        @Body request: GenerateRemediationRequest
    ): GenerateRemediationResponse
}

interface AiService {
    @POST("ai/analyze-error")
    suspend fun analyzeError(
        @Header("Authorization") token: String,
        @Body request: AnalyzeErrorRequest
    ): AnalyzeErrorResponse

    @POST("ai/parent-advice")
    suspend fun getParentAdvice(
        @Header("Authorization") token: String,
        @Body request: ParentAdviceRequest
    ): ParentAdviceResponse

    @POST("ai/remediation-sheet")
    suspend fun generateRemediationSheet(
        @Header("Authorization") token: String,
        @Body request: RemediationSheetRequest
    ): RemediationSheetResponse
}

interface BillingService {
    @GET("plans")
    suspend fun getPlans(): List<SubscriptionPlanDto>

    @POST("subscriptions/start")
    suspend fun startSubscription(
        @Header("Authorization") token: String,
        @Body request: StartSubscriptionRequest
    ): StartSubscriptionResponse

    @POST("payments/create-checkout-session")
    suspend fun createCheckoutSession(
        @Header("Authorization") token: String,
        @Body request: CreateCheckoutSessionRequest
    ): CreateCheckoutSessionResponse

    @POST("billing/webhook")
    suspend fun handleBillingWebhook(@Body request: BillingWebhookRequest): BaseResponseDto

    @GET("invoices")
    suspend fun getInvoices(@Header("Authorization") token: String): List<InvoiceDto>
}

interface AdminService {
    @GET("admin/saas-metrics")
    suspend fun getSaaSMetrics(@Header("Authorization") token: String): SaaSMetricsResponseDto

    @GET("admin/schools")
    suspend fun getSchools(@Header("Authorization") token: String): List<SchoolResponseDto>

    @GET("admin/subscriptions")
    suspend fun getSubscriptions(@Header("Authorization") token: String): List<SubscriptionResponseDto>
}

// ==========================================
// 3. MOCK REMOTE DATA SOURCE IMPLEMENTATION
// ==========================================

/**
 * Robust mock remote backend client executing simulated responses.
 * Provides high-fidelity local models for continuous, decoupled development.
 */
class MockRemoteDataSource : AuthService, LearningService, TeacherService, AiService, BillingService, AdminService {

    private val delayMs = 150L

    // --- AuthService ---

    override suspend fun login(request: LoginRequest): LoginResponse {
        delay(delayMs)
        val defaultUser = UserAccountDto(
            id = 42,
            userId = "usr_mock_001",
            email = request.email,
            role = "student",
            fullName = "تلميذ تجريبي",
            linkedStudentName = null,
            schoolCode = "school_a",
            isPremiumSubscriber = true,
            tenantId = "tenant_a",
            schoolId = "school_a"
        )
        return LoginResponse(
            token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.dummy_token_signature",
            userSession = defaultUser
        )
    }

    override suspend fun registerParent(request: RegisterParentRequest): RegisterParentResponse {
        delay(delayMs)
        val parentUser = UserAccountDto(
            id = 55,
            userId = "parent_mock_111",
            email = request.email,
            role = "parent",
            fullName = request.fullName,
            linkedStudentName = "شيماء",
            schoolCode = null,
            isPremiumSubscriber = false,
            tenantId = "tenant_parent_111",
            schoolId = null
        )
        return RegisterParentResponse(
            token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.dummy_token_signature",
            userSession = parentUser
        )
    }

    override suspend fun createChild(token: String, request: CreateChildRequest): CreateChildResponse {
        delay(delayMs)
        return CreateChildResponse(
            studentProfile = StudentProfileDto(
                id = 202,
                studentId = "std_child_mock",
                name = request.name,
                score = 100,
                level = request.level,
                streak = 1,
                avatarUrl = "ic_student",
                activeSubject = "اللغة العربية",
                parentId = request.parentId,
                schoolId = "school_a",
                classId = "class_a1",
                tenantId = "tenant_a",
                memoryScore = 0.5f,
                logicScore = 0.5f,
                readingSpeedScore = 0.5f,
                attentionScore = 0.5f,
                applicationScore = 0.5f
            )
        )
    }

    override suspend fun registerTeacher(request: RegisterTeacherRequest): RegisterTeacherResponse {
        delay(delayMs)
        return RegisterTeacherResponse(
            token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.dummy_token_signature",
            teacherProfile = TeacherProfileDto(
                teacherId = "teach_mock_01",
                userId = request.email,
                fullName = request.fullName,
                schoolId = request.schoolCode,
                classCount = 2,
                tenantId = "tenant_" + request.schoolCode
            )
        )
    }

    override suspend fun logout(token: String): BaseResponseDto {
        delay(delayMs)
        return BaseResponseDto(success = true, message = "تم تسجيل الخروج من جهاز رفيق بجميل المرافقة!")
    }

    override suspend fun fetchSession(token: String): SessionResponse {
        delay(delayMs)
        return SessionResponse(
            userAccount = UserAccountDto(
                id = 99,
                userId = "usr_session_active",
                email = "active@rafiq.com",
                role = "parent",
                fullName = "ولي الأمر النشط",
                linkedStudentName = "شيماء بوبكر",
                schoolCode = null,
                isPremiumSubscriber = true,
                tenantId = "tenant_parent_99",
                schoolId = null
            ),
            token = token,
            role = "parent"
        )
    }

    // --- LearningService ---

    override suspend fun getStudentDashboard(token: String, studentId: String): StudentDashboardDto {
        delay(delayMs)
        return StudentDashboardDto(
            studentId = studentId,
            score = 350,
            level = 4,
            streak = 6,
            memoryScore = 0.82f,
            logicScore = 0.73f,
            readingSpeedScore = 0.69f,
            attentionScore = 0.88f,
            applicationScore = 0.79f,
            activeSubject = "اللغة العربية"
        )
    }

    override suspend fun submitAnswer(token: String, request: SubmitAnswerRequest): SubmitAnswerResponse {
        delay(delayMs)
        return SubmitAnswerResponse(
            updatedScore = 360,
            streak = 7,
            levelUp = false,
            feedback = "أداء بلمعان جزائري وطني في النحو! استمر في الإملاء الرائع."
        )
    }

    override suspend fun updateLearningDna(token: String, request: UpdateLearningDnaRequest): UpdateLearningDnaResponse {
        delay(delayMs)
        return UpdateLearningDnaResponse(
            success = true,
            message = "تم حفظ بصمة الذكاء البيداغوجي (Rafiq Learning DNA) بنجاح فائق.",
            updatedDna = LearningDnaDto(
                memoryScore = request.memoryScore,
                logicScore = request.logicScore,
                readingSpeedScore = request.readingSpeedScore,
                attentionScore = request.attentionScore,
                applicationScore = request.applicationScore
            )
        )
    }

    override suspend fun getWeeklyReport(token: String, studentId: String): WeeklyReportDto {
        delay(delayMs)
        return WeeklyReportDto(
            studentId = studentId,
            weekStartDate = "2026-05-24",
            overallPerformance = 88,
            aiEvaluationFeedback = "تقرير ولي الأمر للذكاء التوليدي البيداغوجي: تظهر شيماء استيعاباً قوياً للجمل الاسمية وقسمة الأعداد الفردية، مع بطء نسبي في معارف التاء الفتوحة.",
            subjectBreakdown = listOf(
                SubjectReportDto("اللغة العربية", 4, 91),
                SubjectReportDto("الرياضيات", 3, 84)
            )
        )
    }

    override suspend fun getDailyTasks(token: String, studentId: String, count: Int): DailyTasksResponse {
        delay(delayMs)
        return DailyTasksResponse(tasks = emptyList(), focusSkill = "اللغة العربية", gradeApplied = 3)
    }

    // --- TeacherService ---

    override suspend fun getSchoolClasses(token: String, schoolId: String): List<ClassGroupDto> {
        delay(delayMs)
        return listOf(
            ClassGroupDto("class_a1", schoolId, "الصف الثالث ابتدائي - فوج أ", 3, "teach_a", "tenant_a"),
            ClassGroupDto("class_a2", schoolId, "الصف الرابع ابتدائي - فوج ب", 4, "teach_a", "tenant_a")
        )
    }

    override suspend fun getClassStudents(token: String, classId: String): List<StudentProfileDto> {
        delay(delayMs)
        return listOf(
            StudentProfileDto(
                id = 301,
                studentId = "std_101",
                name = "عبد القادر الجيلالي",
                score = 420,
                level = 3,
                streak = 5,
                avatarUrl = "ic_student",
                activeSubject = "اللغة العربية",
                parentId = "parent_001",
                schoolId = "school_a",
                classId = classId,
                tenantId = "tenant_a",
                memoryScore = 0.8f,
                logicScore = 0.7f,
                readingSpeedScore = 0.9f,
                attentionScore = 0.85f,
                applicationScore = 0.75f
            ),
            StudentProfileDto(
                id = 302,
                studentId = "std_102",
                name = "فاطمة الزهراء",
                score = 590,
                level = 3,
                streak = 12,
                avatarUrl = "ic_student",
                activeSubject = "الرياضيات",
                parentId = "parent_002",
                schoolId = "school_a",
                classId = classId,
                tenantId = "tenant_a",
                memoryScore = 0.95f,
                logicScore = 0.9f,
                readingSpeedScore = 0.8f,
                attentionScore = 0.9f,
                applicationScore = 0.88f
            )
        )
    }

    override suspend fun getClassRiskAlerts(token: String, classId: String): List<RiskAlertDto> {
        delay(delayMs)
        return listOf(
            RiskAlertDto(
                studentId = "std_101",
                name = "عبد القادر الجيلالي",
                riskFactor = 0.65f,
                riskType = "تاخر الإملاء والنحو ببطء الرد",
                remedialActionSuggested = "إجراء تمرين تفاعلي مخصص لحروف المد والهمزة المتوسطة"
            )
        )
    }

    override suspend fun generateRemediation(token: String, request: GenerateRemediationRequest): GenerateRemediationResponse {
        delay(delayMs)
        return GenerateRemediationResponse(
            remediationPlanId = "rem_plan_x99",
            exerciseList = listOf(
                "أكمل الفراغ بالتاء المربوطة والمفتوحة",
                "صنف الكلمات التالية إلى أفعال وأسماء",
                "تحديد الفاعل في الجملة المعطاة"
            ),
            title = "خطة الاستدراك بيداغوجي ذكي: موضوع ${request.topic}",
            aiInstructions = "توجيه ذكي توليدي: ركز على تمكين التلميذ من التعلم النشط ببطء ثم تسريع مهارة الرد الذاتي."
        )
    }

    // --- AiService ---

    override suspend fun analyzeError(token: String, request: AnalyzeErrorRequest): AnalyzeErrorResponse {
        delay(delayMs)
        return AnalyzeErrorResponse(
            misconceptionIdentified = "الخلط بين التاء المربوطة والتاء المفتوحة وصوت الهاء الساكنة بالوقف",
            pedagogicalTip = "اطلب من الطفل نطق الكلمة بهاء ساكنة في الوقف، فإن صح المعنى فهي تاء مربوطة مثل (مدرسة/مدرسه)، وإن اختل المعنى فهي تاء مفتوحة مثل (بنت/بنه).",
            severityLevel = "متوسطة الصعوبة"
        )
    }

    override suspend fun getParentAdvice(token: String, request: ParentAdviceRequest): ParentAdviceResponse {
        delay(delayMs)
        val isDarja = request.languageStyle == "algerian_darja"
        val text = if (isDarja) {
            "ربي يبارك في ولدك! راه مسحق مساندة خفيفة في جدول الضرب تاع 7 و 8. ما تضغطيش عليه بزاف، شوية لعب وتكرار باللوحة يشفه بربي إن شاء الله."
        } else {
            "أهلاً بكم يا ولي الأمر الكريم في رفيق الكونسول العائلي. يلاحظ رفيق تحسناً ملحوظاً في القراءة ومخارج الحروف، ونقترح تعريض التلميذ لقراءة الجمل المعقّدة لمدة 10 دقائق يومياً."
        }
        return ParentAdviceResponse(
            adviceText = text,
            takeaways = if (isDarja) {
                listOf("التكرار الفكاهي بالدرجة", "استخدام اللوحة والطبشور", "التشجيع المعنوي")
            } else {
                listOf("القراءة الصامتة والمثابرة", "التحفيز اللفظي والتقدير", "جلسات استماع بيداغوجية")
            }
        )
    }

    override suspend fun generateRemediationSheet(token: String, request: RemediationSheetRequest): RemediationSheetResponse {
        delay(delayMs)
        return RemediationSheetResponse(
            sheetId = "rem_sheet_mock_88",
            worksheetHtml = "<html><body><h1>ورقة استدراك ذكية (رفيق) 🇩🇿</h1><p>مستوى: السنة ${request.gradeLevel} ابتدائي</p></body></html>",
            recommendedQuestions = listOf(
                "اكتب الكلمات بشكل صحيح بالنون الساكنة والتنوين",
                "أوجد المبتدأ والخبر في جملة (رفيق يعلم للتلميذ بذكاء)"
            )
        )
    }

    // --- BillingService ---

    override suspend fun getPlans(): List<SubscriptionPlanDto> {
        delay(delayMs)
        return listOf(
            SubscriptionPlanDto("plan_parent_premium", "حزمة الولي الجزائري المتميز", 800.0, 3, 30, false),
            SubscriptionPlanDto("plan_school_enterprise", "مؤسسة تعليمية - رخصة ذكية متكاملة", 9500.0, 150, 365, true)
        )
    }

    override suspend fun startSubscription(token: String, request: StartSubscriptionRequest): StartSubscriptionResponse {
        delay(delayMs)
        return StartSubscriptionResponse(
            subscriptionId = "sub_p_new_909",
            startsAt = System.currentTimeMillis(),
            expiresAt = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000,
            status = "active"
        )
    }

    override suspend fun createCheckoutSession(token: String, request: CreateCheckoutSessionRequest): CreateCheckoutSessionResponse {
        delay(delayMs)
        return CreateCheckoutSessionResponse(
            checkoutUrl = "https://pay.rafiq-learning.dz/checkout/session_9921_abc",
            sessionId = "session_9921_abc"
        )
    }

    override suspend fun handleBillingWebhook(request: BillingWebhookRequest): BaseResponseDto {
        delay(delayMs)
        return BaseResponseDto(success = true, message = "تمت معالجة إشعار الفوترة (Webhook) بنجاح")
    }

    override suspend fun getInvoices(token: String): List<InvoiceDto> {
        delay(delayMs)
        return listOf(
            InvoiceDto("inv_90112", 800.0, System.currentTimeMillis() - 10L * 24 * 60 * 60 * 1000, "paid", "plan_parent_premium"),
            InvoiceDto("inv_90155", 800.0, System.currentTimeMillis(), "paid", "plan_parent_premium")
        )
    }

    // --- AdminService ---

    override suspend fun getSaaSMetrics(token: String): SaaSMetricsResponseDto {
        delay(delayMs)
        return SaaSMetricsResponseDto(
            mrrDzd = 145000.0,
            activeUsers = 650,
            trialCount = 1800,
            schoolCount = 12,
            conversionRate = 0.095f,
            churnRate = 0.021f
        )
    }

    override suspend fun getSchools(token: String): List<SchoolResponseDto> {
        delay(delayMs)
        return listOf(
            SchoolResponseDto("school_a", "مدرسة النخبة - أ", "الجزائر العاصمة", "tenant_a", 5, 45),
            SchoolResponseDto("school_b", "مدرسة النور - ب", "وهران", "tenant_b", 3, 28)
        )
    }

    override suspend fun getSubscriptions(token: String): List<SubscriptionResponseDto> {
        delay(delayMs)
        return listOf(
            SubscriptionResponseDto("sub_a", "tenant_a", "school_a", "plan_school_enterprise", "active", System.currentTimeMillis() - 15L * 24 * 60 * 60 * 1000, System.currentTimeMillis() + 350L * 24 * 60 * 60 * 1000),
            SubscriptionResponseDto("sub_b", "tenant_b", "school_b", "plan_school_enterprise", "active", System.currentTimeMillis() - 2L * 24 * 60 * 60 * 1000, System.currentTimeMillis() + 363L * 24 * 60 * 60 * 1000)
        )
    }
}
