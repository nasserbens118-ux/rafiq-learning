package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RafiqDao {
    @Query("SELECT * FROM student_profiles WHERE id = 1 LIMIT 1")
    fun getStudentProfile(): Flow<StudentProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveStudentProfile(profile: StudentProfile)

    @Query("SELECT * FROM saas_metrics WHERE id = 1 LIMIT 1")
    fun getSaaSMetrics(): Flow<SaaSMetric?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSaaSMetrics(metrics: SaaSMetric)

    @Query("SELECT * FROM learning_tasks")
    fun getAllTasks(): Flow<List<LearningTask>>

    @Query("SELECT * FROM learning_tasks WHERE subject = :subject ORDER BY id ASC")
    fun getTasksBySubject(subject: String): Flow<List<LearningTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: LearningTask)

    @Update
    suspend fun updateTask(task: LearningTask)

    @Query("DELETE FROM learning_tasks")
    suspend fun clearTasks()

    @Query("SELECT * FROM teacher_feedbacks")
    fun getTeacherFeedbacks(): Flow<List<TeacherFeedback>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacherFeedback(feedback: TeacherFeedback)

    @Query("DELETE FROM teacher_feedbacks")
    suspend fun clearTeacherFeedbacks()

    @Query("SELECT * FROM user_accounts WHERE email = :email LIMIT 1")
    suspend fun getAccountByEmail(email: String): UserAccount?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: UserAccount)

    @Query("UPDATE user_accounts SET linkedStudentName = :studentName WHERE id = :userId")
    suspend fun linkStudentToParent(userId: Int, studentName: String)

    @Query("SELECT * FROM user_accounts")
    fun getAllAccounts(): Flow<List<UserAccount>>

    // --- SaaS Subscriptions ---
    @Query("SELECT * FROM subscriptions WHERE tenantId = :tenantId LIMIT 1")
    fun getSubscriptionByTenant(tenantId: String): Flow<Subscription?>

    @Query("SELECT * FROM subscriptions")
    suspend fun getAllSubscriptions(): List<Subscription>

    @Query("SELECT * FROM saas_metrics LIMIT 1")
    suspend fun getSaaSMetricsFirst(): SaaSMetric?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscription(subscription: Subscription)

    @Query("SELECT * FROM subscription_plans")
    fun getAllSubscriptionPlans(): Flow<List<SubscriptionPlan>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscriptionPlan(plan: SubscriptionPlan)

    @Query("SELECT * FROM invoices WHERE tenantId = :tenantId")
    fun getInvoicesByTenant(tenantId: String): Flow<List<Invoice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: Invoice)

    @Query("SELECT * FROM payment_records WHERE tenantId = :tenantId")
    fun getPaymentRecordsByTenant(tenantId: String): Flow<List<PaymentRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentRecord(record: PaymentRecord)

    // --- SaaS School & Academic Structures ---
    @Query("SELECT * FROM schools WHERE schoolId = :schoolId LIMIT 1")
    suspend fun getSchoolById(schoolId: String): School?

    @Query("SELECT * FROM schools")
    fun getAllSchools(): Flow<List<School>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchool(school: School)

    @Query("SELECT * FROM class_groups WHERE schoolId = :schoolId")
    fun getClassGroupsBySchool(schoolId: String): Flow<List<ClassGroup>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClassGroup(classGroup: ClassGroup)

    @Query("SELECT * FROM parent_profiles WHERE parentId = :parentId LIMIT 1")
    suspend fun getParentById(parentId: String): ParentProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParentProfile(parentProfile: ParentProfile)

    @Query("SELECT * FROM teacher_profiles WHERE teacherId = :teacherId LIMIT 1")
    suspend fun getTeacherById(teacherId: String): TeacherProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacherProfile(teacherProfile: TeacherProfile)

    @Query("SELECT * FROM teacher_profiles")
    fun getAllTeachers(): Flow<List<TeacherProfile>>

    @Query("SELECT * FROM class_groups")
    fun getAllClassGroups(): Flow<List<ClassGroup>>

    // --- SaaS Adaptive System Learning Tables ---
    @Query("SELECT * FROM student_answers WHERE studentId = :studentId")
    fun getStudentAnswers(studentId: String): Flow<List<StudentAnswer>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudentAnswer(answer: StudentAnswer)

    @Query("SELECT * FROM learning_dnas WHERE studentId = :studentId LIMIT 1")
    fun getLearningDNA(studentId: String): Flow<LearningDNA?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLearningDNA(dna: LearningDNA)

    @Query("SELECT * FROM learning_reports WHERE studentId = :studentId")
    fun getLearningReports(studentId: String): Flow<List<LearningReport>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLearningReport(report: LearningReport)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAiFeedbackLog(log: AiFeedbackLog)

    // --- Sync Queue & Notifications ---
    @Query("SELECT * FROM sync_queue_items ORDER BY queueTimestamp ASC")
    fun getSyncQueueItems(): Flow<List<SyncQueueItem>>

    @Query("SELECT * FROM sync_queue_items WHERE syncStatus = 'PENDING' OR syncStatus = 'FAILED' ORDER BY queueTimestamp ASC")
    suspend fun getUnsyncedQueueItems(): List<SyncQueueItem>

    @Query("UPDATE sync_queue_items SET syncStatus = :status WHERE itemId = :itemId")
    suspend fun updateSyncStatusByItemId(itemId: String, status: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyncQueueItem(item: SyncQueueItem)

    @Query("DELETE FROM sync_queue_items WHERE itemId = :id")
    suspend fun removeSyncQueueItem(id: String)

    @Query("SELECT * FROM notification_items WHERE userId = :userId ORDER BY createdAt DESC")
    fun getNotificationsByUser(userId: String): Flow<List<NotificationItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationItem)

    @Query("UPDATE notification_items SET isRead = 1 WHERE notificationId = :id")
    suspend fun markNotificationAsRead(id: String)

    // --- Multi-Tenant & School Isolation Filters ---
    @Query("SELECT * FROM student_profiles WHERE tenantId = :tenantId")
    fun getStudentProfilesByTenant(tenantId: String): Flow<List<StudentProfile>>

    @Query("SELECT * FROM user_accounts WHERE tenantId = :tenantId")
    fun getAccountsByTenant(tenantId: String): Flow<List<UserAccount>>

    @Query("SELECT * FROM user_accounts WHERE schoolId = :schoolId")
    fun getAccountsBySchool(schoolId: String): Flow<List<UserAccount>>

    @Query("SELECT * FROM class_groups WHERE schoolId = :schoolId AND tenantId = :tenantId")
    fun getClassGroupsBySchoolAndTenant(schoolId: String, tenantId: String): Flow<List<ClassGroup>>

    @Query("SELECT * FROM learning_reports WHERE schoolId = :schoolId AND tenantId = :tenantId")
    fun getLearningReportsBySchoolAndTenant(schoolId: String, tenantId: String): Flow<List<LearningReport>>

    @Query("SELECT * FROM subscriptions WHERE tenantId = :tenantId")
    fun getSubscriptionsBySchoolAndTenant(tenantId: String): Flow<List<Subscription>>

    @Query("SELECT * FROM student_profiles WHERE schoolId = :schoolId AND tenantId = :tenantId")
    fun getStudentProfilesBySchoolAndTenant(schoolId: String, tenantId: String): Flow<List<StudentProfile>>

    @Query("SELECT * FROM teacher_profiles WHERE schoolId = :schoolId AND tenantId = :tenantId")
    fun getTeacherProfilesBySchoolAndTenant(schoolId: String, tenantId: String): Flow<List<TeacherProfile>>

    @Query("DELETE FROM student_profiles WHERE id = :id")
    suspend fun deleteStudentProfileById(id: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConsentRecord(record: ConsentRecord)

    @Query("SELECT * FROM consent_records WHERE parentEmail = :email")
    fun getConsentRecords(email: String): Flow<List<ConsentRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrivacySettings(settings: PrivacySettings)

    @Query("SELECT * FROM privacy_settings WHERE parentEmail = :email LIMIT 1")
    fun getPrivacySettings(email: String): Flow<PrivacySettings?>
}

@Database(
    entities = [
        UserAccount::class,
        StudentProfile::class,
        SaaSMetric::class,
        LearningTask::class,
        TeacherFeedback::class,
        ParentProfile::class,
        TeacherProfile::class,
        School::class,
        ClassGroup::class,
        SchoolMembership::class,
        Subject::class,
        Lesson::class,
        Exercise::class,
        StudentAnswer::class,
        LearningDNA::class,
        LearningReport::class,
        SubscriptionPlan::class,
        Subscription::class,
        PaymentRecord::class,
        Invoice::class,
        AiFeedbackLog::class,
        SyncQueueItem::class,
        NotificationItem::class,
        ConsentRecord::class,
        PrivacySettings::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun rafiqDao(): RafiqDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "rafiq_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        // Method to seed initial data in standard coroutine scope
        suspend fun seedDatabase(dao: RafiqDao) {
            // 1. Seed Student Profile with deep cognitive indicators for Shaimaa (target sandbox student)
            dao.saveStudentProfile(
                StudentProfile(
                    id = 1,
                    studentId = "std_default",
                    name = "شيماء",
                    score = 235,
                    level = 3,
                    streak = 6,
                    avatarUrl = "ic_student",
                    activeSubject = "اللغة العربية",
                    memoryScore = 0.82f,      // Strong visual spelling memory
                    logicScore = 0.54f,       // Attention or procedural friction in mathematics
                    readingSpeedScore = 0.78f, // Excellent reading speed & fluency
                    attentionScore = 0.48f,   // Motor impulsivity / guessing hazard detected in fast answers
                    applicationScore = 0.62f  // Average structural sentence/concept application
                )
            )

            // 2. Seed SaaS Metrics with high-grade premium EdTech parameters showing B2B viability
            dao.saveSaaSMetrics(
                SaaSMetric(
                    id = 1,
                    mrrDzd = 215000.0,       // 215,000 DA MRR
                    activeUsers = 620,       // 620 paying premium parent accounts
                    trialCount = 1850,       // 1850 sandbox learner trials in Algeria
                    schoolCount = 12,        // 12 private primary schools on B2B SaaS contracts
                    conversionRate = 0.095f, // 9.5% free-to-premium subscription conversion rate
                    churnRate = 0.022f       // Low 2.2% monthly churn
                )
            )

            // 3. Seed SaaS Subscription Plans (B2C & B2B)
            dao.insertSubscriptionPlan(
                SubscriptionPlan(
                    id = 1,
                    planId = "plan_parent_premium",
                    name = "باقة الولي المتميز الفردية",
                    priceDzd = 800.0,
                    billingCycleDays = 30,
                    isEnterprise = false,
                    maxSeats = 1,
                    featuresJson = "[\"تقارير بصمة الذكاء المعرفي دقيقة\",\"توصيات الذكاء الاصطناعي للبيداغوجيا الشخصية\",\"اشعارات الغياب والمثابرة الفورية\",\"تمارين مخصصة لمعالجة التسرع وصعوبات الحساب\"]"
                )
            )
            dao.insertSubscriptionPlan(
                SubscriptionPlan(
                    id = 2,
                    planId = "plan_school_enterprise",
                    name = "باقة المؤسسة التعليمية المتكاملة",
                    priceDzd = 95000.0,
                    billingCycleDays = 365,
                    isEnterprise = true,
                    maxSeats = 500,
                    featuresJson = "[\"لوحة تحكم ذكية متكاملة للمدير والمشرفين\",\"متابعة ذكاء الفصول ونقاط الضعف الجماعية للأنصبة\",\"بصمة معرّفة مفصّلة لكل تلميذ بالطور الابتدائي\",\"توليد واجبات دعم مخصصة وصعوبات ADHD\"]"
                )
            )

            // 4. Seed COPPA/Privacy Regulatory Compliance logs for 'parent@rafiq.com'
            dao.insertConsentRecord(
                ConsentRecord(
                    id = 1,
                    parentEmail = "parent@rafiq.com",
                    consentType = "COPPA_COMPLIANT_PARENTAL_CONSENT",
                    ipAddress = "105.101.40.12",
                    isAccepted = true,
                    acceptedAt = System.currentTimeMillis() - 48L * 60 * 60 * 1000,
                    childProposedName = "شيماء",
                    notes = "اتصال آمن بيداغوجي بالكامل - مع تفعيل حماية سيادة البيانات التعليمية المحلية"
                )
            )
            dao.insertPrivacySettings(
                PrivacySettings(
                    id = 1,
                    parentEmail = "parent@rafiq.com",
                    noOpenChat = true,
                    noTargetedAdvertising = true,
                    noSaleOfData = true,
                    storeOnlyEducationalData = true
                )
            )

            // 5. Seed detailed Learning DNAs (بصمة المتعلم) for various students to illustrate classroom cognitive profiling
            dao.insertLearningDNA(
                LearningDNA(
                    id = 1,
                    studentId = "std_default",
                    memoryIndex = 0.82f,
                    logicIndex = 0.54f,
                    readingIndex = 0.78f,
                    attentionIndex = 0.48f,
                    applicationIndex = 0.62f,
                    strengthsArabic = "سرعة استرجاع القواعد الإملائية البصرية للتاء المفتوحة، تمثيل ممتاز للشواهد اللغوية من الذاكرة اللفظية الطويلة، طلاقة في القراءة والربط التفاعلي",
                    weaknessesArabic = "تسرّع ملحوظ وتخمين الأجوبة في مسائل الطرح بالاستعارة المكونة من رقمين، صعوبة في البقاء والمثابرة على فهم المسألة اللفظية المركبة",
                    updatedTimestamp = System.currentTimeMillis() - 2L * 60 * 60 * 1000,
                    tenantId = "tenant_student_sandbox"
                )
            )
            dao.insertLearningDNA(
                LearningDNA(
                    id = 2,
                    studentId = "student_a",
                    memoryIndex = 0.75f,
                    logicIndex = 0.82f,
                    readingIndex = 0.55f,
                    attentionIndex = 0.70f,
                    applicationIndex = 0.65f,
                    strengthsArabic = "تفكير منطقي صلب ومهارة متميزة بحساب الكسور وتوزيع الحبات الحسابية، ثبات بتركيز منضبط عند حل الألغاز المعرفية الرقمية",
                    weaknessesArabic = "تباطؤ في القراءة والاستيعاب الشامل لقصص الغلق والمفردات المستجدة، يحتاج إلى دعم تلويني في فرز نصوص الفهم المقروء",
                    updatedTimestamp = System.currentTimeMillis() - 1L * 24 * 60 * 60 * 1000,
                    tenantId = "tenant_a"
                )
            )
            dao.insertLearningDNA(
                LearningDNA(
                    id = 3,
                    studentId = "student_b",
                    memoryIndex = 0.88f,
                    logicIndex = 0.60f,
                    readingIndex = 0.92f,
                    attentionIndex = 0.65f,
                    applicationIndex = 0.80f,
                    strengthsArabic = "قراءة مسترسلة فصيحة مع استثنائية لربط الكناية بوضوح تام، فهم سريع للتاء المفتوحة والمربوطة في جمع المؤنث والمفرد المؤنث المعياري",
                    weaknessesArabic = "مستوى من القلق الرياضي عند حل اختبار طرح الاستعارة يرافقه تردد، يحتاج إلى دعم بأسئلة بصرية مبسطة لبناء الثقة",
                    updatedTimestamp = System.currentTimeMillis() - 1L * 24 * 60 * 60 * 1000,
                    tenantId = "tenant_b"
                )
            )

            // 6. Seed Student answer trace history showing diagnostic error classifications for "Shaimaa"
            dao.insertStudentAnswer(
                StudentAnswer(
                    id = 1,
                    studentId = "std_default",
                    exerciseId = "ex_arabic_1",
                    lessonId = "less_arabic_1",
                    selectedChoice = "A",
                    isCorrect = true,
                    durationSeconds = 14,
                    answeredAt = System.currentTimeMillis() - 4L * 60 * 60 * 1000,
                    errorTypeMatched = null,
                    tenantId = "tenant_student_sandbox"
                )
            )
            dao.insertStudentAnswer(
                StudentAnswer(
                    id = 2,
                    studentId = "std_default",
                    exerciseId = "ex_math_1",
                    lessonId = "less_math_1",
                    selectedChoice = "A", // Chose incorrect "طرح عشوائي" option
                    isCorrect = false,
                    durationSeconds = 4, // Fast response: 4s
                    answeredAt = System.currentTimeMillis() - 3L * 60 * 60 * 1000,
                    errorTypeMatched = "تسرّع وقلة تركيز وتخمين حركي",
                    tenantId = "tenant_student_sandbox"
                )
            )

            // 7. Seed Payments & Invoices to simulate B2B checkout logs
            dao.insertPaymentRecord(
                PaymentRecord(
                    id = 1,
                    paymentId = "pay_a_01",
                    subscriptionId = "sub_a",
                    tenantId = "tenant_a",
                    amountDzd = 95000.0,
                    paymentMethod = "BARIDIMOB",
                    gatewayTransactionId = "TXN_BARIDI_99217A",
                    status = "SUCCESS",
                    processedAt = System.currentTimeMillis() - 15L * 24 * 60 * 60 * 1000
                )
            )
            dao.insertPaymentRecord(
                PaymentRecord(
                    id = 2,
                    paymentId = "pay_b_01",
                    subscriptionId = "sub_b",
                    tenantId = "tenant_b",
                    amountDzd = 95000.0,
                    paymentMethod = "EDAHABIA",
                    gatewayTransactionId = "TXN_GOLD_44028B",
                    status = "SUCCESS",
                    processedAt = System.currentTimeMillis() - 2L * 24 * 60 * 60 * 1000
                )
            )
            dao.insertInvoice(
                Invoice(
                    id = 1,
                    invoiceId = "inv_a_01",
                    paymentId = "pay_a_01",
                    subscriptionId = "sub_a",
                    tenantId = "tenant_a",
                    amountDzd = 95000.0,
                    billingDate = System.currentTimeMillis() - 15L * 24 * 60 * 60 * 1000,
                    isPaid = true,
                    pdfUrl = "https://rafiq.com/billing/invoice/inv_a_01.pdf"
                )
            )
            dao.insertInvoice(
                Invoice(
                    id = 2,
                    invoiceId = "inv_b_01",
                    paymentId = "pay_b_01",
                    subscriptionId = "sub_b",
                    tenantId = "tenant_b",
                    amountDzd = 95000.0,
                    billingDate = System.currentTimeMillis() - 2L * 24 * 60 * 60 * 1000,
                    isPaid = true,
                    pdfUrl = "https://rafiq.com/billing/invoice/inv_b_01.pdf"
                )
            )

            // 8. Seed AI Security Gateway logs to display actual REST request analysis
            dao.insertAiFeedbackLog(
                AiFeedbackLog(
                    id = 1,
                    logId = "log_01",
                    studentId = "std_default",
                    exerciseId = "ex_math_1",
                    promptSent = "Analyze cognitive response and attention span for student Shaimaa on subtraction exercise. Duration took: 4 seconds (fast guessing). Core concept: 42-17.",
                    responseReceived = "{\n  \"diagnosis\": \"تسرّع حركي وتفتيت انتباه ملحوظ (ADHD/Guessing Hazard) مع ضعف مفاهيمي طفيف في استعارة العشرات.\",\n  \"remediations\": \"استخدام تمارين تفاعلية بصرية تفكك الرقم لمراتب أحاد وعشرات ملونة مع فواصل انتباه بصرية ثابتة.\"\n}",
                    inputTokens = 120,
                    outputTokens = 95,
                    apiLatencyMs = 620,
                    gatewayMode = "SECURE_GATEWAY",
                    wasSuccessful = true,
                    loggedAt = System.currentTimeMillis() - 3L * 60 * 60 * 1000,
                    tenantId = "tenant_student_sandbox"
                )
            )

            // --- Seed Multi-Tenant School A and School B ---
            
            // 1. School A: "مدرسة النخبة - أ"
            dao.insertSchool(
                School(
                    schoolId = "school_a",
                    name = "مدرسة النخبة - أ",
                    branchName = "الجزائر العاصمة",
                    tenantId = "tenant_a"
                )
            )
            // 2. School B: "مدرسة النور - ب"
            dao.insertSchool(
                School(
                    schoolId = "school_b",
                    name = "مدرسة النور - ب",
                    branchName = "وهران",
                    tenantId = "tenant_b"
                )
            )

            // Seed Admin Accounts
            dao.insertAccount(
                UserAccount(
                    email = "adminA@rafiq.com",
                    passwordHash = "adminA123",
                    role = "admin",
                    fullName = "مدير مدرسة النخبة (أ)",
                    schoolCode = "school_a",
                    schoolId = "school_a",
                    tenantId = "tenant_a"
                )
            )
            dao.insertAccount(
                UserAccount(
                    email = "adminB@rafiq.com",
                    passwordHash = "adminB123",
                    role = "admin",
                    fullName = "مدير مدرسة النور (ب)",
                    schoolCode = "school_b",
                    schoolId = "school_b",
                    tenantId = "tenant_b"
                )
            )

            // Seed Teacher Accounts & Profiles
            dao.insertAccount(
                UserAccount(
                    email = "teacherA@rafiq.com",
                    passwordHash = "teacherA123",
                    role = "teacher",
                    fullName = "الأستاذ بوبكر (أ)",
                    schoolCode = "school_a",
                    schoolId = "school_a",
                    tenantId = "tenant_a"
                )
            )
            dao.insertTeacherProfile(
                TeacherProfile(
                    teacherId = "teach_a",
                    userId = "teacherA@rafiq.com",
                    fullName = "الأستاذ بوبكر (أ)",
                    schoolId = "school_a",
                    classCount = 2,
                    tenantId = "tenant_a"
                )
            )

            dao.insertAccount(
                UserAccount(
                    email = "teacherB@rafiq.com",
                    passwordHash = "teacherB123",
                    role = "teacher",
                    fullName = "الأستاذ عثمان (ب)",
                    schoolCode = "school_b",
                    schoolId = "school_b",
                    tenantId = "tenant_b"
                )
            )
            dao.insertTeacherProfile(
                TeacherProfile(
                    teacherId = "teach_b",
                    userId = "teacherB@rafiq.com",
                    fullName = "الأستاذ عثمان (ب)",
                    schoolId = "school_b",
                    classCount = 1,
                    tenantId = "tenant_b"
                )
            )

            // Seed Classes
            dao.insertClassGroup(
                ClassGroup(
                    classId = "class_a1",
                    schoolId = "school_a",
                    name = "الثالثة ابتدائي - فوج أ",
                    gradeLevel = 3,
                    teacherId = "teach_a",
                    tenantId = "tenant_a"
                )
            )
            dao.insertClassGroup(
                ClassGroup(
                    classId = "class_a2",
                    schoolId = "school_a",
                    name = "الرابعة ابتدائي - فوج أ",
                    gradeLevel = 4,
                    teacherId = "teach_a",
                    tenantId = "tenant_a"
                )
            )
            dao.insertClassGroup(
                ClassGroup(
                    classId = "class_b1",
                    schoolId = "school_b",
                    name = "الثالثة ابتدائي - فوج ب",
                    gradeLevel = 3,
                    teacherId = "teach_b",
                    tenantId = "tenant_b"
                )
            )

            // Seed Student Profiles (with unique integer IDs)
            dao.saveStudentProfile(
                StudentProfile(
                    id = 101,
                    studentId = "student_a",
                    name = "سليم (تلميذ أ)",
                    score = 150,
                    level = 3,
                    activeSubject = "اللغة العربية",
                    schoolId = "school_a",
                    tenantId = "tenant_a",
                    classId = "class_a1"
                )
            )
            dao.saveStudentProfile(
                StudentProfile(
                    id = 102,
                    studentId = "student_b",
                    name = "منال (تلميذة ب)",
                    score = 180,
                    level = 3,
                    activeSubject = "الرياضيات",
                    schoolId = "school_b",
                    tenantId = "tenant_b",
                    classId = "class_b1"
                )
            )

            // Seed Learning Reports
            dao.insertLearningReport(
                LearningReport(
                    id = 11,
                    reportId = "report_a",
                    studentId = "student_a",
                    classId = "class_a1",
                    overallScore = 85,
                    aiEvaluationFeedback = "تقرير مدرسة النخبة (أ): أداء متميز في التاء المفتوحة والمبتدأ مع تقدير رائع.",
                    tenantId = "tenant_a",
                    schoolId = "school_a"
                )
            )
            dao.insertLearningReport(
                LearningReport(
                    id = 12,
                    reportId = "report_b",
                    studentId = "student_b",
                    classId = "class_b1",
                    overallScore = 95,
                    aiEvaluationFeedback = "تقرير مدرسة النور (ب): استيعاب استثنائي لمفاهيم الطرح بالاستعارة وصبر على التفكير.",
                    tenantId = "tenant_b",
                    schoolId = "school_b"
                )
            )

            // Seed Subscriptions
            dao.insertSubscription(
                Subscription(
                    id = 11,
                    subscriptionId = "sub_a",
                    planId = "plan_school_enterprise",
                    tenantId = "tenant_a",
                    schoolId = "school_a",
                    status = "active",
                    expiresAt = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000
                )
            )
            dao.insertSubscription(
                Subscription(
                    id = 12,
                    subscriptionId = "sub_b",
                    planId = "plan_school_enterprise",
                    tenantId = "tenant_b",
                    schoolId = "school_b",
                    status = "active",
                    expiresAt = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000
                )
            )

            // Seed default User Accounts
            dao.insertAccount(
                UserAccount(
                    email = "student@rafiq.com",
                    passwordHash = "student123",
                    role = "student",
                    fullName = "شيماء"
                )
            )
            dao.insertAccount(
                UserAccount(
                    email = "parent@rafiq.com",
                    passwordHash = "parent123",
                    role = "parent",
                    fullName = "أبو شيماء",
                    linkedStudentName = "شيماء"
                )
            )
            dao.insertAccount(
                UserAccount(
                    email = "teacher@rafiq.com",
                    passwordHash = "teacher123",
                    role = "teacher",
                    fullName = "الأستاذ القدير"
                )
            )
            dao.insertAccount(
                UserAccount(
                    email = "admin@rafiq.com",
                    passwordHash = "admin123",
                    role = "admin",
                    fullName = "مدير المجمع المدرسي"
                )
            )
            dao.insertAccount(
                UserAccount(
                    email = "super@rafiq.com",
                    passwordHash = "admin123",
                    role = "super_admin",
                    fullName = "المدير العام للمنصة"
                )
            )

            // Seed Teacher Feedbacks if empty
            dao.insertTeacherFeedback(
                TeacherFeedback(
                    studentName = "أمير بن عيسى",
                    averageScore = 85,
                    alertLevel = "low",
                    commonMisconception = "التسرع في حل الطرح بالاستعارة",
                    suggestedExercise = "تمرين الطرح التفصيلي مع تلوين الأرقام المستعارة",
                    solveTimeSeconds = 28,
                    concentrationTroubleDetected = false
                )
            )
            dao.insertTeacherFeedback(
                TeacherFeedback(
                    studentName = "شيماء بورديم",
                    averageScore = 92,
                    alertLevel = "low",
                    commonMisconception = "تمييز التاء المفتوحة عن المربوطة في الأسماء المؤنثة",
                    suggestedExercise = "بطاقات الإملاء التفاعلية",
                    solveTimeSeconds = 16,
                    concentrationTroubleDetected = false
                )
            )
            dao.insertTeacherFeedback(
                TeacherFeedback(
                    studentName = "إياد قدور",
                    averageScore = 55,
                    alertLevel = "high",
                    commonMisconception = "صعوبة في قراءة وفهم المسائل الرياضية اللفظية وطرح الحلول المتسرعة",
                    suggestedExercise = "تفكيك المسألة لثلاث خطوات ملونة مع رفيق التعلّم",
                    solveTimeSeconds = 6, // fast speed + low score = ADHD/concentration/guessing hazard
                    concentrationTroubleDetected = true
                )
            )

            // Seed Tasks for learning
            dao.clearTasks()

            // Subject: Arabic (اللغة العربية)
            // LEVEL 1 ARABIC (3 AP equivalent)
            dao.insertTask(
                LearningTask(
                    subject = "اللغة العربية",
                    level = 1,
                    title = "التشخيص الأول: التاء في الكلمة",
                    questionText = "اختر الكتابة الصحيحة لكلمة (بـيــت) في آخر الجملة:",
                    optionA = "بـيْـتٌ",
                    optionB = "بـيْـةٌ",
                    optionC = "بـيْـطٌ",
                    correctOption = "A",
                    hint = "التاء في الاسم الثلاثي ساكن الوسط تكتب دائماً مفتوحة.",
                    isDiagnostic = true
                )
            )
            dao.insertTask(
                LearningTask(
                    subject = "اللغة العربية",
                    level = 1,
                    title = "مهام اليوم: المبتدأ والخبر",
                    questionText = "في جملة (العِلْمُ نُورٌ)، ما هي علامة رفع الخبر (نُورٌ)؟",
                    optionA = "الفتحة الظاهرة على آخره",
                    optionB = "الضمة الظاهرة على آخره",
                    optionC = "الكسرة المقدرة لمناسبة حرف الرفع",
                    correctOption = "B",
                    hint = "الخبر يكون مرفوعاً في الجملة الاسمية وعلامة رفعه الأصلية هي الضمة.",
                    isDiagnostic = false
                )
            )
            dao.insertTask(
                LearningTask(
                    subject = "اللغة العربية",
                    level = 1,
                    title = "فهم المقروء: رحلة الطائرة",
                    questionText = "قرأ أحمد نصاً عن الطيران ثم سُئِل: متى أقلعت الطائرة؟ فجاوب بلحظة دون التثبت من النص. ما الذي يحتاجه لقرائته بشكل سليم؟",
                    optionA = "تلوين الكلمات المحورية والبحث عن التوقيت بدقة",
                    optionB = "تخمين الإجابة حسب معرفته السابقة بالطائرات",
                    optionC = "تخطي السؤال وحله بشكل عشوائي",
                    correctOption = "A",
                    hint = "حلول الفهم المقروء تتطلب التثبيت البصري والبحث الصبور.",
                    isDiagnostic = false
                )
            )
            dao.insertTask(
                LearningTask(
                    subject = "اللغة العربية",
                    level = 1,
                    title = "تحدي المفردات: المرادفات والأضداد",
                    questionText = "ما هو مرادف كلمة (شَاسِعَة) في جملة: 'تتميز الجزائر بمساحاتها الشاسعة'؟",
                    optionA = "ضيّقة جداً",
                    optionB = "واسعة وكبيرة",
                    optionC = "مرتفعة وجبلية",
                    correctOption = "B",
                    hint = "فكّر في مساحة الصحراء الجزائرية الكبرى.",
                    isDiagnostic = false
                )
            )

            // LEVEL 2 ARABIC (4 AP equivalent)
            dao.insertTask(
                LearningTask(
                    subject = "اللغة العربية",
                    level = 2,
                    title = "القواعد النحوية: الفاعل والمفعول به",
                    questionText = "حدّد المفعول به في الجملة التالية: 'كَتَبَ التِّلْمِيذُ الدَّرْسَ بِخَطٍّ جَمِيلٍ'.",
                    optionA = "التلميذُ",
                    optionB = "الدرسَ",
                    optionC = "كتبَ",
                    correctOption = "B",
                    hint = "المفعول به هو اسم منصوب يدل على من وقع عليه فعل الفاعل وتسأل عنه بـ 'ماذا كتبَ التلميذُ؟'.",
                    isDiagnostic = true
                )
            )
            dao.insertTask(
                LearningTask(
                    subject = "اللغة العربية",
                    level = 2,
                    title = "الإملاء: الهمزة المتوسطة على النبرة",
                    questionText = "لماذا كُتبت الهمزة على النبرة في كلمة (رِئَة)؟",
                    optionA = "لأنها ساكنة وما قبلها مفتوح",
                    optionB = "لأنها مفتوحة وما قبلها مكسور",
                    optionC = "لأنها مضمومة وما قبلها ساكن",
                    correctOption = "B",
                    hint = "الكسرة هي أقوى الحركات وتناسبها النبرة (ئـ).",
                    isDiagnostic = false
                )
            )
            dao.insertTask(
                LearningTask(
                    subject = "اللغة العربية",
                    level = 2,
                    title = "فهم النص: الشجرة الكريمة",
                    questionText = "في قصة الشجرة التي تبرعت بظل ثمارها للطيور والأطفال دون مقابل، ما هي القيمة الأخلاقية الأساسية المستخلصة من النص؟",
                    optionA = "السرعة والتسرع في الحصاد",
                    optionB = "الكرم والعطاء بدون مقابل وحماية البيئة",
                    optionC = "قطع الأشجار لبناء المصانع",
                    correctOption = "B",
                    hint = "العطاء دون انتظار مقابل يدل على الكرم بصفة واضحة.",
                    isDiagnostic = false
                )
            )
            dao.insertTask(
                LearningTask(
                    subject = "اللغة العربية",
                    level = 2,
                    title = "تحدي تراكيب الكلمات: حروف الجر",
                    questionText = "اختر حرف الجر المناسب لملء الفراغ: 'سَافَرَ عُمَرُ [...] طَائِرَةِ الخُطُوطِ الجَوِّيَّةِ الجزائرية'.",
                    optionA = "إلى",
                    optionB = "بـِ (بِطائرة)",
                    optionC = "عن",
                    correctOption = "B",
                    hint = "نستخدم الباء للاستعانة بأداة أو وسيلة نقل.",
                    isDiagnostic = false
                )
            )

            // LEVEL 3 ARABIC (5 AP equivalent - Shaimaa's Sandbox Level)
            dao.insertTask(
                LearningTask(
                    subject = "اللغة العربية",
                    level = 3,
                    title = "النحو والصرف: كان وأخواتها",
                    questionText = "أدخل الفعل الناقص (كَانَ) على الجملة الاسمية (الجوُّ باردٌ) واختر التغيير الصحيح الذي يحدث للخبر:",
                    optionA = "كان الجوُّ بارداً",
                    optionB = "كان الجوَّ باردٌ",
                    optionC = "كان الجوُّ باردٌ",
                    correctOption = "A",
                    hint = "كان وأخواتها ترفع المبتدأ ويسمى اسمها وتنصب الخبر ويسمى خبرها.",
                    isDiagnostic = true
                )
            )
            dao.insertTask(
                LearningTask(
                    subject = "اللغة العربية",
                    level = 3,
                    title = "النحو والصرف: إن وأخواتها",
                    questionText = "ما هو العمل البيداغوجي لـ (إِنَّ) عند دخولها على الجملة الاسمية؟",
                    optionA = "ترفع الاسم وتنصب الخبر",
                    optionB = "تنصب الاسم وترفع الخبر",
                    optionC = "تجر الاسم والخبر معاً",
                    correctOption = "B",
                    hint = "إن وأخواتها حروف مشبهة بالفعل عكس عمل كان وأخواتها تماماً.",
                    isDiagnostic = false
                )
            )
            dao.insertTask(
                LearningTask(
                    subject = "اللغة العربية",
                    level = 3,
                    title = "الإملاء: الهمزة المتطرفة في آخر الكلمة",
                    questionText = "كيف تُكتب الهمزة المتطرفة في نهاية كلمة (دِفْء)؟",
                    optionA = "على الألف (دفأ)",
                    optionB = "على السطر منفردة (دفء)",
                    optionC = "على الواو (دفؤ)",
                    correctOption = "B",
                    hint = "تُكتب الهمزة المتطرفة على السطر إذا سبقت بحرف ساكن أو حرف مد.",
                    isDiagnostic = false
                )
            )
            dao.insertTask(
                LearningTask(
                    subject = "اللغة العربية",
                    level = 3,
                    title = "قراءة وتحليل: تاريخ الجزائر المجيد",
                    questionText = "يتحدث النص عن تضحيات شهداء الثورة التحريرية الجزائرية المباركة ونيل الاستقلال. ما هو شعور القارئ عند إنهاء قراءة هذا النص؟",
                    optionA = "الفخر والاعتزاز بالوطن والمسؤولية تجاه الحفاظ على الجزائر",
                    optionB = "الرغبة في السفر فوراً دون هدف",
                    optionC = "تجاهل أهمية التاريخ والاستقلال",
                    correctOption = "A",
                    hint = "تضحيات الشهداء تلهم الأجيال قيم الفخر والاستبسال وحب الوطن.",
                    isDiagnostic = false
                )
            )
            dao.insertTask(
                LearningTask(
                    subject = "اللغة العربية",
                    level = 3,
                    title = "تحدي النخبة: الأسماء الخمسة",
                    questionText = "اختر الإعراب الصحيح للكلمة الملونة في: 'جَاءَ أَبُوكَ مِنَ السَّفَرِ'.",
                    optionA = "فاعل مرفوع وعلامة رفعه الواو لأنه من الأسماء الخمسة",
                    optionB = "فاعل مرفوع وعلامة رفعه الضمّة المقدرة",
                    optionC = "مفعول به منصوب وعلامة نصبه الألف",
                    correctOption = "A",
                    hint = "الأسماء الخمسة ترفع بالواو وتنصب بالألف وتجر بالياء.",
                    isDiagnostic = false
                )
            )

            // Subject: Mathematics (الرياضيات)
            // LEVEL 1 MATHEMATICS (3 AP equivalent)
            dao.insertTask(
                LearningTask(
                    subject = "الرياضيات",
                    level = 1,
                    title = "التشخيص الأول: القسمة المتساوية",
                    questionText = "يريد عمر توزيع 15 حبة تفاح على 3 من أصدقائه بالتساوي. كم يأخذ كل تلميذ؟",
                    optionA = "5 تفاحات",
                    optionB = "6 تفاحات",
                    optionC = "4 تفاحات",
                    correctOption = "A",
                    hint = "عملية التوزيع بالتساوي هي عملية قسمة: 15 تقسيم 3.",
                    isDiagnostic = true
                )
            )
            dao.insertTask(
                LearningTask(
                    subject = "الرياضيات",
                    level = 1,
                    title = "مهام اليوم: الطرح بالاستعارة",
                    questionText = "احسب ناتج العملية التالية: 42 - 17. ماذا نفعل في الخطوة الأولى لتجنب الخطأ الشائع؟",
                    optionA = "نطرح 2 من 7 فنكتب 5 (طرح عشوائي)",
                    optionB = "نستعير 10 من مرتبة العشرات لتصبح 12 ثم نطرح منها 7",
                    optionC = "نضرب الرقمين 2 في 7 مباشرة",
                    correctOption = "B",
                    hint = "في الطرح بالاستعارة، لا يمكن طرح عدد أكبر من عدد أصغر دون استعارة عشرة من المرتبة التالية.",
                    isDiagnostic = false
                )
            )
            dao.insertTask(
                LearningTask(
                    subject = "الرياضيات",
                    level = 1,
                    title = "تحدي الكسور البصرية والرموز",
                    questionText = "بيتزا مقسمة إلى 8 قِطَع متساوية. أكل أمير 3 قطع منها. ما الكسر الذي يُمثل الجزء المتبقي من البيتزا؟",
                    optionA = "3/8",
                    optionB = "5/8",
                    optionC = "8/5",
                    correctOption = "B",
                    hint = "احسب عدد القطع المتبقية: 8 ناقص 3 يساوي 5 قطع من أصل 8.",
                    isDiagnostic = false
                )
            )
            dao.insertTask(
                LearningTask(
                    subject = "الرياضيات",
                    level = 1,
                    title = "الهندسة الأساسية: محور التناظر",
                    questionText = "كم محور تناظر يوجد للمربع؟",
                    optionA = "محوران (2)",
                    optionB = "أربعة محاور (4)",
                    optionC = "لا يوجد أي محور تناظر",
                    correctOption = "B",
                    hint = "للمربع أقطار ومحاور تنصف أضلاعه المتقابلة لتجعل الشكل ينطبق تماماً.",
                    isDiagnostic = false
                )
            )

            // LEVEL 2 MATHEMATICS (4 AP equivalent)
            dao.insertTask(
                LearningTask(
                    subject = "الرياضيات",
                    level = 2,
                    title = "العمليات الحسابية: الضرب في رقمين",
                    questionText = "احسب ناتج حاصل ضرب: 25 × 12. ما هي النتيجة الصحيحة؟",
                    optionA = "300",
                    optionB = "250",
                    optionC = "150",
                    correctOption = "A",
                    hint = "يمكنك حسابها بضرب 25 في 10 (= 250) ثم إضافة 25 في 2 (= 50) للحصول على المجموع.",
                    isDiagnostic = true
                )
            )
            dao.insertTask(
                LearningTask(
                    subject = "الرياضيات",
                    level = 2,
                    title = "القسمة الإقليدية: الباقي والمقسوم",
                    questionText = "إذا قسمنا 27 حبة شوكولاتة على 5 علب بالتساوي، كم حبة تتبقى خارج العلب؟",
                    optionA = "حبّتان (2)",
                    optionB = "خمس حبات (5)",
                    optionC = "لا يتبقى شيء (الباقي صفر)",
                    correctOption = "A",
                    hint = "ابحث عن أقرب ضرب للعدد 5 أقل من 27 وهو: 5 × 5 = 25. ثم اطرحه من 27 لمعرفة الباقي.",
                    isDiagnostic = false
                )
            )
            dao.insertTask(
                LearningTask(
                    subject = "الرياضيات",
                    level = 2,
                    title = "هندسة الأشكال: التوازي والتعامد",
                    questionText = "إذا كان المستقيم (أ) يعامد المستقيم (ب)، وكان المستقيم (ب) يعامد المستقيم (ج)، فما هي العلاقة الهندسية بين المستقيمين (أ) و (ج)؟",
                    optionA = "متعامدان أيضاً",
                    optionB = "متوازيان تماماً",
                    optionC = "متقاطعان بزاوية غير قائمة",
                    correctOption = "B",
                    hint = "المستقيمان العموديان على نفس المستقيم هما مستقيمان متوازيان.",
                    isDiagnostic = false
                )
            )
            dao.insertTask(
                LearningTask(
                    subject = "الرياضيات",
                    level = 2,
                    title = "المقاييس والتحويل: الأوزان والأطوال",
                    questionText = "كم غراماً يوجد في 3.5 كيلوغرام؟",
                    optionA = "350 غرام",
                    optionB = "3500 غرام",
                    optionC = "35 غرام",
                    correctOption = "B",
                    hint = "1 كيلوغرام يساوي دائماً 1000 غرام. اضرب القيمة في 1000.",
                    isDiagnostic = false
                )
            )

            // LEVEL 3 MATHEMATICS (5 AP equivalent - Shaimaa's Sandbox Level)
            dao.insertTask(
                LearningTask(
                    subject = "الرياضيات",
                    level = 3,
                    title = "العمليات على الكسور: الجمع وتوحيد المقامات",
                    questionText = "احسب حاصل جمع الكسرين التاليين: (1/4) + (2/4). ما هي النتيجة المبسطة؟",
                    optionA = "3/8",
                    optionB = "3/4",
                    optionC = "2/8",
                    correctOption = "B",
                    hint = "في جمع الكسور ذات المقام المشترك، نجمع البسطين ونحتفظ بنفس المقام.",
                    isDiagnostic = true
                )
            )
            dao.insertTask(
                LearningTask(
                    subject = "الرياضيات",
                    level = 3,
                    title = "المفاهيم العشرية: المقارنة بين الأعداد العشرية",
                    questionText = "أي العلاقات التالية صحيحة للمقارنة بين العددين العشريين 14.5 و 14.05؟",
                    optionA = "14.5 أكبر من 14.05 (14.5 > 14.05)",
                    optionB = "14.5 أصغر من 14.05 (14.5 < 14.05)",
                    optionC = "العددان متساويان تماماً",
                    correctOption = "A",
                    hint = "قارن الجزء الصحيح أولاً (14 متساويان)، ثم قارن مرتبة الأعشار الأولى بعد الفاصلة (5 أعشار أكبر من 0 عشر).",
                    isDiagnostic = false
                )
            )
            dao.insertTask(
                LearningTask(
                    subject = "الرياضيات",
                    level = 3,
                    title = "التناسبية والنسبة المئوية",
                    questionText = "تخفيض في متجر بنسبة 20% على لعبة سعرها الأصلي 1000 دينار جزائري. كم يصبح قيمة التخفيض بالدينار؟",
                    optionA = "200 دج",
                    optionB = "100 دج",
                    optionC = "800 دج",
                    correctOption = "A",
                    hint = "لحساب قيمة التخفيض: اضرب 1000 في 20 ثم اقسم النتيجة على 100.",
                    isDiagnostic = false
                )
            )
            dao.insertTask(
                LearningTask(
                    subject = "الرياضيات",
                    level = 3,
                    title = "الهندسة والقياس: مساحة المستطيل",
                    questionText = "قطعة أرض مستطيلة الشكل طولها 20 متراً وعرضها 10 أمتار. ما هي مساحة هذه القطعة بالمتر المربع؟",
                    optionA = "60 متر مربع (المحيط)",
                    optionB = "200 متر مربع",
                    optionC = "150 متر مربع",
                    correctOption = "B",
                    hint = "مساحة المستطيل تساوي الطول مضروباً في العرض: الطول × العرض.",
                    isDiagnostic = false
                )
            )
            dao.insertTask(
                LearningTask(
                    subject = "الرياضيات",
                    level = 3,
                    title = "تحدي السعات: تحويل اللتر",
                    questionText = "وعاء يحتوي على 2 لتر من الماء الملون لتجربة علمية. كم ميليلتر (مل) يوجد بالوعاء؟",
                    optionA = "200 مل",
                    optionB = "2000 مل",
                    optionC = "20 مل",
                    correctOption = "B",
                    hint = "1 لتر يساوي 1000 ميليلتر. اضرب السعة باللتر في 1000 للتعبير عنها بالميليلتر.",
                    isDiagnostic = false
                )
            )

            // ── ARABIC LEVEL 1 — extra tasks (5 new) ────────────────────────────
            dao.insertTask(LearningTask(subject = "اللغة العربية", level = 1,
                title = "الهمزة في أول الكلمة",
                questionText = "أيٌّ من الكلمات التالية تُكتب همزتها على الألف؟",
                optionA = "إبرة", optionB = "أُسرة", optionC = "كلاهما صحيح",
                correctOption = "C",
                hint = "الهمزة في أول الكلمة تُكتب دائماً على الألف سواء كانت مضمومة أو مكسورة أو مفتوحة.",
                isDiagnostic = false))
            dao.insertTask(LearningTask(subject = "اللغة العربية", level = 1,
                title = "الفعل المضارع",
                questionText = "أيٌّ من الأفعال الآتية فعلٌ مضارع؟",
                optionA = "كَتَبَ", optionB = "يَكْتُبُ", optionC = "اكتُبْ",
                correctOption = "B",
                hint = "الفعل المضارع يدل على الحاضر أو المستقبل ويبدأ بأحد حروف (أنيت): أ، ن، ي، ت.",
                isDiagnostic = false))
            dao.insertTask(LearningTask(subject = "اللغة العربية", level = 1,
                title = "المذكر والمؤنث",
                questionText = "أيٌّ من الكلمات التالية مؤنثة؟",
                optionA = "قلمٌ", optionB = "كتابٌ", optionC = "شمسٌ",
                correctOption = "C",
                hint = "كلمة 'شمس' مؤنثة مجازاً وإن لم تنته بالتاء المربوطة، ويُقال 'الشمسُ طالعةٌ'.",
                isDiagnostic = false))
            dao.insertTask(LearningTask(subject = "اللغة العربية", level = 1,
                title = "حروف الجر",
                questionText = "أيٌّ من الكلمات الآتية حرفُ جرٍّ؟",
                optionA = "لأنَّ", optionB = "في", optionC = "إذا",
                correctOption = "B",
                hint = "حروف الجر تجرّ الاسم الذي يليها مثل: في، على، من، إلى، عن، الباء، الكاف، اللام.",
                isDiagnostic = false))
            dao.insertTask(LearningTask(subject = "اللغة العربية", level = 1,
                title = "الجمع السالم",
                questionText = "ما جمع كلمة (مُعلِّم) على وزن جمع المذكر السالم؟",
                optionA = "مَعالِم", optionB = "مُعلِّمون", optionC = "مُعلِّمات",
                correctOption = "B",
                hint = "جمع المذكر السالم يُجمع بإضافة واو ونون في حالة الرفع، وياء ونون في حالة النصب والجر.",
                isDiagnostic = false))

            // ── ARABIC LEVEL 2 — extra tasks (6 new) ────────────────────────────
            dao.insertTask(LearningTask(subject = "اللغة العربية", level = 2,
                title = "الفاعل في الجملة الفعلية",
                questionText = "في جملة (أَكَلَ التِّلميذُ التُّفاحةَ)، ما إعراب كلمة (التِّلميذُ)؟",
                optionA = "فاعل مرفوع", optionB = "مفعول به منصوب", optionC = "مبتدأ مرفوع",
                correctOption = "A",
                hint = "الفاعل هو من قام بالفعل وهو مرفوع دائماً. هنا التلميذ هو من أكل.",
                isDiagnostic = false))
            dao.insertTask(LearningTask(subject = "اللغة العربية", level = 2,
                title = "المفعول به",
                questionText = "في الجملة ذاتها (أَكَلَ التِّلميذُ التُّفاحةَ)، ما إعراب (التُّفاحةَ)؟",
                optionA = "فاعل مرفوع", optionB = "مفعول به منصوب", optionC = "خبر مرفوع",
                correctOption = "B",
                hint = "المفعول به هو الذي وقع عليه الفعل وعلامته النصب (الفتحة أو الفتحتان).",
                isDiagnostic = false))
            dao.insertTask(LearningTask(subject = "اللغة العربية", level = 2,
                title = "تاء التأنيث المربوطة والمبسوطة",
                questionText = "أيٌّ من الكلمتين تنتهي بتاء مبسوطة (ت) لا مربوطة (ة)؟",
                optionA = "فاطمة", optionB = "بيت", optionC = "مدرسة",
                correctOption = "B",
                hint = "التاء المبسوطة تلفظ تاءً عند الوصل والوقف، أما المربوطة فتلفظ هاءً عند الوقف.",
                isDiagnostic = false))
            dao.insertTask(LearningTask(subject = "اللغة العربية", level = 2,
                title = "الجملة الاسمية والفعلية",
                questionText = "أيٌّ من الجمل التالية جملةٌ فعلية؟",
                optionA = "الجوُّ صافٍ", optionB = "لعِبَ الأطفالُ في الحديقة", optionC = "الكتابُ مفيدٌ",
                correctOption = "B",
                hint = "الجملة الفعلية تبدأ بفعل. الجملة الاسمية تبدأ باسم (مبتدأ).",
                isDiagnostic = false))
            dao.insertTask(LearningTask(subject = "اللغة العربية", level = 2,
                title = "الضمائر المنفصلة",
                questionText = "أيٌّ من الضمائر الآتية يعود على جماعة الإناث الغائبات؟",
                optionA = "هُم", optionB = "هُنَّ", optionC = "أنتنَّ",
                correctOption = "B",
                hint = "هُنَّ: ضمير غائب لجماعة الإناث. أنتنَّ: مخاطَبات. هُم: جماعة الذكور الغائبون.",
                isDiagnostic = false))
            dao.insertTask(LearningTask(subject = "اللغة العربية", level = 2,
                title = "أسلوب الاستفهام",
                questionText = "أيٌّ من أدوات الاستفهام التالية تُستعمل للاستفهام عن العقلاء؟",
                optionA = "ما", optionB = "من", optionC = "أيّ",
                correctOption = "B",
                hint = "مَن: للعاقل. ما: لغير العاقل. أيّ: تصلح للعاقل وغير العاقل حسب السياق.",
                isDiagnostic = false))

            // ── ARABIC LEVEL 3 — extra tasks (6 new) ────────────────────────────
            dao.insertTask(LearningTask(subject = "اللغة العربية", level = 3,
                title = "الإعراب: النعت",
                questionText = "في عبارة (رأيتُ طالباً مجتهداً)، ما وظيفة كلمة (مجتهداً)؟",
                optionA = "حال منصوب", optionB = "نعت منصوب", optionC = "مفعول به",
                correctOption = "B",
                hint = "النعت (الصفة) يتبع منعوته في الإعراب والجنس والعدد والتعريف والتنكير.",
                isDiagnostic = false))
            dao.insertTask(LearningTask(subject = "اللغة العربية", level = 3,
                title = "المفعول المطلق",
                questionText = "أيٌّ من الجمل التالية تحتوي على مفعول مطلق؟",
                optionA = "قرأتُ الكتابَ كاملاً", optionB = "اجتهدتُ اجتهاداً كبيراً", optionC = "حضرتُ مبكراً",
                correctOption = "B",
                hint = "المفعول المطلق مصدر من لفظ الفعل يأتي بعده لتأكيد المعنى أو بيان نوعه أو عدده.",
                isDiagnostic = false))
            dao.insertTask(LearningTask(subject = "اللغة العربية", level = 3,
                title = "الأفعال الخمسة",
                questionText = "أيٌّ من الأفعال الآتية ينتمي إلى الأفعال الخمسة؟",
                optionA = "يكتبُ", optionB = "تكتبانِ", optionC = "نكتبُ",
                correctOption = "B",
                hint = "الأفعال الخمسة هي: يفعلانِ، تفعلانِ، يفعلونَ، تفعلونَ، تفعلينَ. تُرفع بثبوت النون وتُنصب وتُجزم بحذفها.",
                isDiagnostic = false))
            dao.insertTask(LearningTask(subject = "اللغة العربية", level = 3,
                title = "الفعل المبني للمجهول",
                questionText = "حوِّل الجملة (كتَبَ الطالبُ الدرسَ) إلى المبني للمجهول:",
                optionA = "كُتِبَ الدرسُ", optionB = "يُكتَبُ الدرسُ", optionC = "كتَبَ الدرسَ",
                correctOption = "A",
                hint = "المبني للمجهول: يُحذف الفاعل ويصبح المفعول به نائب فاعل مرفوعاً. يُضمّ أول الفعل ويُكسر ما قبل آخره.",
                isDiagnostic = false))
            dao.insertTask(LearningTask(subject = "اللغة العربية", level = 3,
                title = "الممنوع من الصرف",
                questionText = "أيٌّ من الكلمات التالية ممنوعة من الصرف؟",
                optionA = "كتابٌ", optionB = "أحمدُ", optionC = "بيتٌ",
                correctOption = "B",
                hint = "الأعلام الأجنبية أو التي على وزن الفعل ممنوعة من الصرف: لا تنوين ولا كسرة (تُجرّ بالفتحة).",
                isDiagnostic = false))
            dao.insertTask(LearningTask(subject = "اللغة العربية", level = 3,
                title = "الأساليب البلاغية: التشبيه",
                questionText = "في قول الشاعر: (العلمُ كالنورِ يُضيء الطريق)، ما أركان التشبيه؟",
                optionA = "المشبه: العلم، المشبه به: النور، الأداة: الكاف",
                optionB = "المشبه: النور، المشبه به: العلم، الأداة: يُضيء",
                optionC = "المشبه: الطريق، المشبه به: النور، الأداة: الكاف",
                correctOption = "A",
                hint = "أركان التشبيه: المشبَّه + أداة التشبيه + المشبَّه به + وجه الشبه (الإضاءة).",
                isDiagnostic = false))

            // ── MATH LEVEL 1 — extra tasks (2 new) ──────────────────────────────
            dao.insertTask(LearningTask(subject = "الرياضيات", level = 1,
                title = "الجمع بالاحتفاظ",
                questionText = "احسب: 47 + 35 = ؟",
                optionA = "72", optionB = "82", optionC = "92",
                correctOption = "B",
                hint = "7 + 5 = 12، اكتب 2 واحتفظ بـ1. ثم 4 + 3 + 1 (المحتفظ) = 8. النتيجة: 82.",
                isDiagnostic = false))
            dao.insertTask(LearningTask(subject = "الرياضيات", level = 1,
                title = "الطرح مع الاستلاف",
                questionText = "احسب: 63 - 28 = ؟",
                optionA = "45", optionB = "35", optionC = "41",
                correctOption = "B",
                hint = "3 أصغر من 8، نستلف من العشرات: 13 - 8 = 5. ثم 5 - 2 = 3 (بعد الاستلاف). النتيجة: 35.",
                isDiagnostic = false))

            // ── MATH LEVEL 2 — extra tasks (2 new) ──────────────────────────────
            dao.insertTask(LearningTask(subject = "الرياضيات", level = 2,
                title = "جدول الضرب: تطبيق",
                questionText = "في قاعة بها 6 صفوف، كل صف يحتوي على 8 مقاعد. كم مقعداً في القاعة؟",
                optionA = "42", optionB = "48", optionC = "56",
                correctOption = "B",
                hint = "المسائل الضربية: العدد × الكمية. 6 × 8 = 48 مقعداً.",
                isDiagnostic = false))
            dao.insertTask(LearningTask(subject = "الرياضيات", level = 2,
                title = "الكسور: المقارنة",
                questionText = "أيٌّ من الكسرين أكبر: ½ أم ¾؟",
                optionA = "½ أكبر", optionB = "¾ أكبر", optionC = "هما متساويان",
                correctOption = "B",
                hint = "نحوّل إلى مقام مشترك: ½ = 2/4 و ¾ = 3/4. بما أن 3 > 2، فـ¾ أكبر.",
                isDiagnostic = false))

            // ── MATH LEVEL 3 — extra tasks (3 new) ──────────────────────────────
            dao.insertTask(LearningTask(subject = "الرياضيات", level = 3,
                title = "محيط المستطيل",
                questionText = "مستطيل طوله 9 سم وعرضه 4 سم. ما محيطه؟",
                optionA = "36 سم", optionB = "26 سم", optionC = "13 سم",
                correctOption = "B",
                hint = "محيط المستطيل = 2 × (الطول + العرض) = 2 × (9 + 4) = 2 × 13 = 26 سم.",
                isDiagnostic = false))
            dao.insertTask(LearningTask(subject = "الرياضيات", level = 3,
                title = "مسألة القسمة مع الباقي",
                questionText = "قسّمنا 53 على 6. ما هو الخارج والباقي؟",
                optionA = "خارج 8 وباقٍ 5", optionB = "خارج 9 وباقٍ 1", optionC = "خارج 8 وباقٍ 4",
                correctOption = "A",
                hint = "6 × 8 = 48، و 53 - 48 = 5. إذن: 53 = 6 × 8 + 5.",
                isDiagnostic = false))
            dao.insertTask(LearningTask(subject = "الرياضيات", level = 3,
                title = "الكسور العشرية: الجمع",
                questionText = "احسب: 3,5 + 2,8 = ؟",
                optionA = "5,13", optionB = "6,3", optionC = "5,3",
                correctOption = "B",
                hint = "نُحاذي الفاصلة: 5 + 8 = 13 (احتفظ بـ1). 3 + 2 + 1 = 6. النتيجة: 6,3.",
                isDiagnostic = false))
        }
    }
}
