package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_accounts")
data class UserAccount(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String = "", // UUID or Auth ID for cloud synchronization
    val email: String,
    val passwordHash: String,
    val role: String, // "student", "parent", "teacher", "admin", "super_admin"
    val fullName: String,
    val linkedStudentName: String? = null, // Used by parents to link their child
    val schoolCode: String? = null, // Link code
    val isPremiumSubscriber: Boolean = false, // Track parent VIP 800 DZ plan subscription
    val tenantId: String? = null, // Multi-tenant dynamic scaling ID
    val schoolId: String? = null // Associated school ID if nested inside tenant
)

@Entity(tableName = "student_profiles")
data class StudentProfile(
    @PrimaryKey val id: Int = 1,
    val studentId: String = "std_default", // Cloud SaaS UID
    val name: String = "شيماء",
    val score: Int = 120,
    val level: Int = 1,
    val streak: Int = 4,
    val avatarUrl: String = "ic_student",
    val activeSubject: String = "اللغة العربية", // Or "الرياضيات"
    val parentId: String? = null, // Links to ParentProfile
    val schoolId: String? = null, // Multi-tenant School identifier
    val classId: String? = null, // Under Teacher direction
    val tenantId: String? = null, // Billing SaaS isolation
    // --- LearningDNA Dimensions (بصمة المتعلم) ---
    val memoryScore: Float = 0.75f,      // الذاكرة والحفظ
    val logicScore: Float = 0.60f,       // المنطق والتحليل
    val readingSpeedScore: Float = 0.55f, // القراءة والاستيعاب
    val attentionScore: Float = 0.70f,   // التركيز والانتباه
    val applicationScore: Float = 0.65f  // الفهم والتطبيق
)

@Entity(tableName = "saas_metrics")
data class SaaSMetric(
    @PrimaryKey val id: Int = 1,
    val mrrDzd: Double = 125000.0,      // Monthly Recurring Revenue
    val activeUsers: Int = 450,
    val trialCount: Int = 1500,
    val schoolCount: Int = 8,           // Rafiq School subscriptions
    val conversionRate: Float = 0.08f,  // Conversion from Free to Premium (8%)
    val churnRate: Float = 0.03f        // Churn (3%)
)

@Entity(tableName = "learning_tasks")
data class LearningTask(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subject: String,                  // "اللغة العربية" or "الرياضيات"
    val level: Int,
    val title: String,
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val correctOption: String,            // "A", "B", "C"
    val hint: String,
    val isDiagnostic: Boolean = false,
    val isCompleted: Boolean = false,
    val studentSelectedOption: String? = null,
    val predictiveAnswer: String? = null, // "ماذا تتوقع؟" prompt response
    val errorType: String? = null,        // e.g. "تسرع في القراءة", "صعوبة مفاهيمية", "تشتت انتباه"
    val errorExplanation: String? = null, // AI explanation or simulated feedback
    val isSyncedWithCloud: Boolean = true // Flag to determine online/offline synchronization with WorkManager
)

@Entity(tableName = "teacher_feedbacks")
data class TeacherFeedback(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentName: String,
    val averageScore: Int,
    val alertLevel: String,               // "low", "medium", "high"
    val commonMisconception: String,
    val suggestedExercise: String,
    val solveTimeSeconds: Int = 22,       // average time taken to resolve questions in seconds
    val concentrationTroubleDetected: Boolean = false // auto concentration / hyperactivity detection
)

// --- Expanded SaaS Enterprise Schemas ---

@Entity(tableName = "parent_profiles")
data class ParentProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val parentId: String, // Cloud SaaS UUID
    val userId: String, // Relates to UserAccount
    val fullName: String,
    val phoneNumber: String? = null,
    val childrenCount: Int = 1,
    val tenantId: String? = null,
    val subscriptionId: String? = null
)

@Entity(tableName = "teacher_profiles")
data class TeacherProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val teacherId: String, // Cloud SaaS UUID
    val userId: String, // Relates to UserAccount
    val fullName: String,
    val schoolId: String? = null, // Belongs to
    val classCount: Int = 0,
    val employeeNumber: String? = null,
    val tenantId: String? = null
)

@Entity(tableName = "schools")
data class School(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val schoolId: String, // SaaS unique multi-tenant school code
    val name: String,
    val branchName: String? = null,
    val licenseKey: String? = null, // B2B SaaS custom school subscription license
    val contractValueDzd: Double = 0.0,
    val tenantId: String, // Top level isolation
    val membershipLimit: Int = 500,
    val isVerified: Boolean = true
)

@Entity(tableName = "class_groups")
data class ClassGroup(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val classId: String, // UUID
    val schoolId: String, // Belonging School
    val name: String, // e.g. "الصف الثالث - أ"
    val gradeLevel: Int = 3,
    val teacherId: String? = null, // Supervised by
    val studentCount: Int = 0,
    val tenantId: String // SaaS isolation tenant
)

@Entity(tableName = "school_memberships")
data class SchoolMembership(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val schoolId: String,
    val userId: String,
    val memberRole: String, // "STUDENT", "TEACHER", "CLASS_ADMIN"
    val enrollmentDate: Long = System.currentTimeMillis(),
    val isActive: Boolean = true,
    val tenantId: String
)

@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectId: String,
    val name: String, // e.g., "رياضيات", "لغة عربية"
    val gradeLevel: Int,
    val orderIndex: Int = 0,
    val tenantId: String? = null
)

@Entity(tableName = "lessons")
data class Lesson(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val lessonId: String,
    val subjectId: String,
    val title: String,
    val bulletPointsJson: String, // Escaped bullet points
    val difficultyLevel: Int = 1,
    val schoolId: String? = null, // Set if it is school-custom lesson syllabus
    val tenantId: String? = null
)

@Entity(tableName = "exercises")
data class Exercise(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val exerciseId: String,
    val lessonId: String,
    val title: String,
    val questionBody: String,
    val choicesJson: String, // ["A","B","C"]
    val correctAnswer: String, // "A","B" or "C"
    val pointsReward: Int = 10,
    val difficulty: Int = 1,
    val tenantId: String? = null
)

@Entity(tableName = "student_answers")
data class StudentAnswer(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: String,
    val exerciseId: String,
    val lessonId: String?,
    val selectedChoice: String,
    val isCorrect: Boolean,
    val durationSeconds: Int,
    val answeredAt: Long = System.currentTimeMillis(),
    val errorTypeMatched: String? = null, // e.g. "تسرع وقلة تركيز", "ضعف مفاهيمي"
    val tenantId: String? = null
)

@Entity(tableName = "learning_dnas")
data class LearningDNA(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: String, // Primary target profile 
    val memoryIndex: Float, // 0.0 to 1.0f
    val logicIndex: Float,
    val readingIndex: Float,
    val attentionIndex: Float,
    val applicationIndex: Float,
    val strengthsArabic: String, // JSON or comma-separated lists
    val weaknessesArabic: String,
    val updatedTimestamp: Long = System.currentTimeMillis(),
    val tenantId: String? = null
)

@Entity(tableName = "learning_reports")
data class LearningReport(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val reportId: String,
    val studentId: String,
    val classId: String? = null,
    val generatedAt: Long = System.currentTimeMillis(),
    val overallScore: Int,
    val aiEvaluationFeedback: String, // Comprehensive pedagogical tips
    val isSharedWithParent: Boolean = true,
    val isSharedWithSchool: Boolean = false,
    val tenantId: String? = null,
    val schoolId: String? = null
)

@Entity(tableName = "subscription_plans")
data class SubscriptionPlan(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val planId: String, // e.g. "plan_parent_premium", "plan_school_enterprise"
    val name: String, // "باقة ولي الأمر المميزة", "باقة المدارس المتكاملة"
    val priceDzd: Double, // price in Algerian DZD
    val billingCycleDays: Int = 30, // Monthly, annual
    val isEnterprise: Boolean = false,
    val maxSeats: Int = 1,
    val featuresJson: String // Escaped features representation
)

@Entity(tableName = "subscriptions")
data class Subscription(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subscriptionId: String, // SaaS cloud subscription ID
    val planId: String,
    val tenantId: String, // Bound tenant
    val status: String, // "active", "past_due", "canceled"
    val startsAt: Long = System.currentTimeMillis(),
    val expiresAt: Long,
    val couponCode: String? = null,
    val schoolId: String? = null
)

@Entity(tableName = "payment_records")
data class PaymentRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val paymentId: String, // pay_xyz
    val subscriptionId: String,
    val tenantId: String,
    val amountDzd: Double,
    val paymentMethod: String, // "BARIDIMOB", "EDAHABIA", "CIB", "CARD"
    val gatewayTransactionId: String?,
    val status: String, // "SUCCESS", "PENDING", "FAILED"
    val processedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "invoices")
data class Invoice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val invoiceId: String, // inv_abc
    val paymentId: String?,
    val subscriptionId: String,
    val tenantId: String,
    val amountDzd: Double,
    val billingDate: Long = System.currentTimeMillis(),
    val isPaid: Boolean = true,
    val pdfUrl: String? = null
)

@Entity(tableName = "ai_feedback_logs")
data class AiFeedbackLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val logId: String, // log_uid
    val studentId: String?,
    val exerciseId: String?,
    val promptSent: String,
    val responseReceived: String,
    val inputTokens: Int = 0,
    val outputTokens: Int = 0,
    val apiLatencyMs: Long = 0,
    val gatewayMode: String = "SECURE_GATEWAY", // CLOUD vs OFFLINE
    val wasSuccessful: Boolean = true,
    val loggedAt: Long = System.currentTimeMillis(),
    val tenantId: String? = null
)

@Entity(tableName = "sync_queue_items")
data class SyncQueueItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemId: String,
    val entityName: String, // e.g. "StudentAnswer", "LearningDNA"
    val actionType: String, // "CREATE", "UPDATE", "DELETE"
    val payloadJson: String, // Local Room offline JSON waiting for WorkManager synchronization
    val queueTimestamp: Long = System.currentTimeMillis(),
    val attemptCount: Int = 0,
    val lastError: String? = null,
    val tenantId: String? = null,
    val syncStatus: String = "PENDING" // "PENDING", "SYNCING", "SYNCED", "FAILED"
)

@Entity(tableName = "notification_items")
data class NotificationItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val notificationId: String,
    val userId: String, // Recipient
    val title: String,
    val bodyText: String,
    val isRead: Boolean = false,
    val actionDeepLink: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val tenantId: String? = null
)

@Entity(tableName = "consent_records")
data class ConsentRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val parentEmail: String,
    val consentType: String = "COPPA_COMPLIANT_PARENTAL_CONSENT",
    val ipAddress: String = "192.168.1.1",
    val isAccepted: Boolean = true,
    val acceptedAt: Long = System.currentTimeMillis(),
    val childProposedName: String = "",
    val notes: String = "No open chat, no targeted ads, no data sale"
)

@Entity(tableName = "privacy_settings")
data class PrivacySettings(
    @PrimaryKey val id: Int = 1,
    val parentEmail: String = "",
    val noOpenChat: Boolean = true,
    val noTargetedAdvertising: Boolean = true,
    val noSaleOfData: Boolean = true,
    val storeOnlyEducationalData: Boolean = true
)

