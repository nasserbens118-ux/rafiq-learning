package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class RafiqViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RafiqRepository
    private val authRepository: AuthRepository
    val authState: StateFlow<AuthState>

    // --- State Observables ---
    private val _activePersona = MutableStateFlow("student") // "student", "parent", "teacher", "admin"
    val activePersona: StateFlow<String> = _activePersona.asStateFlow()

    // --- Authentication & Sync States ---
    private val _currentUser = MutableStateFlow<UserAccount?>(null)
    val currentUser: StateFlow<UserAccount?> = _currentUser.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    fun setAuthError(msg: String?) {
        _authError.value = msg
    }

    private val _isCloudSyncing = MutableStateFlow(false)
    val isCloudSyncing: StateFlow<Boolean> = _isCloudSyncing.asStateFlow()

    // --- Industrial Real Integration States (Étape C) ---
    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _activeEnvironment = MutableStateFlow(AppConfig.getEnvironment())
    val activeEnvironment: StateFlow<AppEnvironment> = _activeEnvironment.asStateFlow()

    private val _isUsingSecureBackendGateway = MutableStateFlow(GeminiClient.isUsingSecureBackendGateway)
    val isUsingSecureBackendGateway: StateFlow<Boolean> = _isUsingSecureBackendGateway.asStateFlow()

    private val _isSyncingWithWorkManager = MutableStateFlow(false)
    val isSyncingWithWorkManager: StateFlow<Boolean> = _isSyncingWithWorkManager.asStateFlow()

    private val _syncStatusMessage = MutableStateFlow<String?>(null)
    val syncStatusMessage: StateFlow<String?> = _syncStatusMessage.asStateFlow()

    private val _pendingSyncCount = MutableStateFlow(0)
    val pendingSyncCount: StateFlow<Int> = _pendingSyncCount.asStateFlow()

    // Safe Tokenized Billing & Checkout States
    private val _checkoutSession = MutableStateFlow<CheckoutSessionResponse?>(null)
    val checkoutSession: StateFlow<CheckoutSessionResponse?> = _checkoutSession.asStateFlow()

    private val _checkoutPlan = MutableStateFlow<RafiqPlan?>(null)
    val checkoutPlan: StateFlow<RafiqPlan?> = _checkoutPlan.asStateFlow()

    private val _checkoutMethod = MutableStateFlow<String?>(null)
    val checkoutMethod: StateFlow<String?> = _checkoutMethod.asStateFlow()

    // Database Flows
    val studentProfile = MutableStateFlow<StudentProfile?>(null)
    val saasMetrics = MutableStateFlow<SaaSMetric?>(null)
    val teacherFeedbacks = MutableStateFlow<List<TeacherFeedback>>(emptyList())
    val tasksList = MutableStateFlow<List<LearningTask>>(emptyList())
    val allTasksList = MutableStateFlow<List<LearningTask>>(emptyList())
    val allSchools = MutableStateFlow<List<School>>(emptyList())
    val allTeachers = MutableStateFlow<List<TeacherProfile>>(emptyList())
    val allClassGroups = MutableStateFlow<List<ClassGroup>>(emptyList())

    val consentRecords = MutableStateFlow<List<ConsentRecord>>(emptyList())
    val privacySettings = MutableStateFlow<PrivacySettings?>(null)

    // --- Multi-Tenant & School Filtered Live States ---
    val filteredStudents = MutableStateFlow<List<StudentProfile>>(emptyList())
    val filteredClassGroups = MutableStateFlow<List<ClassGroup>>(emptyList())
    val filteredReports = MutableStateFlow<List<LearningReport>>(emptyList())
    val filteredSubscriptions = MutableStateFlow<List<Subscription>>(emptyList())
    val filteredAccounts = MutableStateFlow<List<UserAccount>>(emptyList())

    // Quiz and Task State
    private val _selectedTask = MutableStateFlow<LearningTask?>(null)
    val selectedTask: StateFlow<LearningTask?> = _selectedTask.asStateFlow()

    private val _predictiveChoice = MutableStateFlow<String?>(null)
    val predictiveChoice: StateFlow<String?> = _predictiveChoice.asStateFlow()

    private val _isDiagnosing = MutableStateFlow(false)
    val isDiagnosing: StateFlow<Boolean> = _isDiagnosing.asStateFlow()

    @Volatile private var _backendTasksLoaded = false
    @Volatile private var _sessionCorrectCount = 0

    private val _notifications = MutableStateFlow<List<com.example.data.NotificationItem>>(emptyList())
    val notifications: StateFlow<List<com.example.data.NotificationItem>> = _notifications.asStateFlow()

    private val _isDemoSession = MutableStateFlow(false)
    val isDemoSession: StateFlow<Boolean> = _isDemoSession.asStateFlow()

    private val _customAdvice = MutableStateFlow<String?>(null)
    val customAdvice: StateFlow<String?> = _customAdvice.asStateFlow()

    private val _adviceLoading = MutableStateFlow(false)
    val adviceLoading: StateFlow<Boolean> = _adviceLoading.asStateFlow()

    // Teacher tools
    private val _teacherGeneratedWorksheet = MutableStateFlow<String?>(null)
    val teacherGeneratedWorksheet: StateFlow<String?> = _teacherGeneratedWorksheet.asStateFlow()

    private val _isGeneratingWorksheet = MutableStateFlow(false)
    val isGeneratingWorksheet: StateFlow<Boolean> = _isGeneratingWorksheet.asStateFlow()

    // --- Secure Messaging States ---
    private val _secureMessages = MutableStateFlow<List<SecureMessage>>(
        listOf(
            SecureMessage(
                id = "msg_1",
                senderRole = "teacher",
                senderName = "الأستاذة مريم (معلمة الطور)",
                content = "ألف مبروك! لقد حققت الابنة شيماء تقدماً باهراً اليوم في التمييز بين الجموع في اللغة العربية. رصيدها المعرفي رائع جداً! 🌟",
                timestamp = "منذ يومين",
                isCongratulations = true
            ),
            SecureMessage(
                id = "msg_2",
                senderRole = "teacher",
                senderName = "الأستاذة مريم (معلمة الطور)",
                content = "تنبيه بيداغوجي: لاحظت بعض التشتت الطفيف في حل مسائل الرياضيات المكونة من خطوتين للابنة شيماء. أقترح تحميل ورقة الدعم المخصصة لمراتب الاحتفاظ وحلها بالسيالة لتثبيتها عائلياً وللحد من استخدام الشاشات. 👍",
                timestamp = "منذ 4 ساعات",
                isAlert = true
            )
        )
    )
    val secureMessages: StateFlow<List<SecureMessage>> = _secureMessages.asStateFlow()

    fun sendSecureMessage(content: String, senderRole: String, senderName: String, isAlert: Boolean = false, isCongratulations: Boolean = false) {
        if (content.trim().isEmpty()) return
        val newMessage = SecureMessage(
            id = "msg_${System.currentTimeMillis()}",
            senderRole = senderRole,
            senderName = senderName,
            content = content,
            timestamp = "الآن",
            isAlert = isAlert,
            isCongratulations = isCongratulations
        )
        _secureMessages.value = _secureMessages.value + newMessage
    }

    // --- Physical Receipt States (Local Billing Workflow) ---
    private val _physicalReceipts = MutableStateFlow<List<PhysicalReceipt>>(
        listOf(
            PhysicalReceipt(
                id = "rec_1",
                schoolId = "sch_ez_school",
                planId = "plan_school_enterprise",
                payerName = "مدرسة الفتح الخاصة (مديرية الجزائر)",
                paymentMethod = "حوالة بريدية CCP virement",
                amountDzd = 120000.0,
                referenceCode = "CCP-9988421-2026",
                status = "APPROVED",
                submittedAt = "منذ 5 أيام"
            ),
            PhysicalReceipt(
                id = "rec_2",
                schoolId = "sch_ez_school",
                planId = "plan_school_enterprise",
                payerName = "مؤسسة النخبة لولاية الجزائر شرقا",
                paymentMethod = "دفع نقدي مباشر (Espèces)",
                amountDzd = 60000.0,
                referenceCode = "CASH-REG-23055",
                status = "PENDING",
                submittedAt = "منذ ساعتين"
            )
        )
    )
    val physicalReceipts: StateFlow<List<PhysicalReceipt>> = _physicalReceipts.asStateFlow()

    fun submitPhysicalReceipt(
        schoolId: String,
        planId: String,
        payerName: String,
        paymentMethod: String,
        amountDzd: Double,
        referenceCode: String
    ) {
        val newReceipt = PhysicalReceipt(
            id = "rec_${System.currentTimeMillis()}",
            schoolId = schoolId,
            planId = planId,
            payerName = payerName,
            paymentMethod = paymentMethod,
            amountDzd = amountDzd,
            referenceCode = referenceCode,
            status = "PENDING",
            submittedAt = "الآن"
        )
        _physicalReceipts.value = _physicalReceipts.value + newReceipt
    }

    fun validatePhysicalReceipt(receiptId: String, isApproved: Boolean) {
        _physicalReceipts.value = _physicalReceipts.value.map { receipt ->
            if (receipt.id == receiptId) {
                val newStatus = if (isApproved) "APPROVED" else "REJECTED"
                val updatedReceipt = receipt.copy(status = newStatus)
                
                if (isApproved) {
                    viewModelScope.launch {
                        val newSub = com.example.data.Subscription(
                            subscriptionId = "sub_${System.currentTimeMillis()}",
                            planId = receipt.planId,
                            tenantId = "tenant_${receipt.schoolId}",
                            status = "active",
                            startsAt = System.currentTimeMillis(),
                            expiresAt = System.currentTimeMillis() + 86400000L * 30L, // 30 days
                            schoolId = receipt.schoolId
                        )
                        repository.insertSubscription(newSub)
                    }
                }
                updatedReceipt
            } else {
                receipt
            }
        }
    }

    init {
        val database = AppDatabase.getDatabase(application)
        val dao = database.rafiqDao()
        repository = RafiqRepository(dao, application)
        authRepository = AuthRepositoryImpl(localRepository = repository, context = application)
        authState = authRepository.authState
        com.example.data.RafiqNotificationManager.createChannel(application)

        // Seed data on initial boot, if required
        viewModelScope.launch {
            // Restore active session if any exists
            try {
                authRepository.restoreSession()
            } catch (e: Exception) {
                Log.e("RafiqViewModel", "Error restoring session: ${e.message}")
            }

            // High priority reactive multi-tenant security monitoring block
            launch {
                combine(currentUser, activePersona) { user, persona ->
                    user to persona
                }.collectLatest { (user, persona) ->
                    val email = user?.email ?: "guest@rafiq.com"
                    val schoolCode = user?.schoolCode
                    val role = when (persona) {
                        "admin" -> UserRole.SCHOOL_ADMIN
                        "teacher" -> UserRole.TEACHER
                        "parent" -> UserRole.PARENT
                        "student" -> UserRole.STUDENT
                        else -> UserRole.STUDENT
                    }
                    val session = AuthSession(
                        userId = user?.id?.toString() ?: "0",
                        email = email,
                        fullName = user?.fullName ?: "Guest",
                        role = role,
                        idToken = "",
                        schoolCode = schoolCode
                    )
                    val claims = session.getClaims()
                    
                    Log.d("RafiqViewModel", "🛡️ Re-evaluating secure tenant queues for claims: tenantId=${claims.tenantId}, schoolId=${claims.schoolId}")
                    
                    launch {
                        repository.getStudentsFiltered(claims).collect { list ->
                            filteredStudents.value = list
                        }
                    }
                    launch {
                        repository.getClassGroupsFiltered(claims).collect { list ->
                            filteredClassGroups.value = list
                        }
                    }
                    launch {
                        repository.getLearningReportsFiltered(claims).collect { list ->
                            filteredReports.value = list
                        }
                    }
                    launch {
                        repository.getSubscriptionsFiltered(claims).collect { list ->
                            filteredSubscriptions.value = list
                        }
                    }
                    launch {
                        repository.getAccountsFiltered(claims).collect { list ->
                            filteredAccounts.value = list
                        }
                    }
                }
            }

            val existingProfile = dao.getStudentProfile().firstOrNull()
            if (existingProfile == null) {
                repository.clearAndSeedAll()
            }
            
            // Start collecting from Room
            launch {
                repository.studentProfile.collect { 
                    studentProfile.value = it 
                    // Automatically pre-load parent advice when profile changes
                    if (it != null && _customAdvice.value == null) {
                        loadParentAdviceLive()
                    }
                }
            }
            launch {
                repository.saasMetrics.collect { saasMetrics.value = it }
            }
            launch {
                _currentUser.collectLatest { user ->
                    if (user != null && user.role == "parent") {
                        // Collect consent records
                        launch {
                            repository.getConsentRecords(user.email).collect { list ->
                                consentRecords.value = list
                            }
                        }
                        // Collect privacy settings
                        launch {
                            repository.getPrivacySettings(user.email).collect { settings ->
                                if (settings == null) {
                                    repository.insertPrivacySettings(PrivacySettings(parentEmail = user.email))
                                } else {
                                    privacySettings.value = settings
                                }
                            }
                        }
                    } else {
                        consentRecords.value = emptyList()
                        privacySettings.value = null
                    }
                }
            }
            launch {
                _currentUser.collectLatest { user ->
                    val parentUserId = if (user != null) "parent_of_${user.id}" else "parent_of_demo_shimaa_001"
                    repository.getNotificationsByUser(parentUserId).collect { list ->
                        _notifications.value = list
                    }
                }
            }
            launch {
                authState.collect { state ->
                    if (state is AuthState.LoggedIn) {
                        val session = state.session
                        val account = repository.getAccountByEmail(session.email) ?: UserAccount(
                            email = session.email,
                            fullName = session.fullName,
                            role = session.role.name.lowercase(),
                            passwordHash = ""
                        )
                        _currentUser.value = account
                        _activePersona.value = account.role

                        // Sync real DNA scores from backend for student accounts
                        if (session.role == UserRole.STUDENT) {
                            launch {
                                repository.syncStudentProfileFromBackend(session.userId)
                            }
                        }
                    } else if (state is AuthState.LoggedOut || state is AuthState.Error) {
                        _currentUser.value = null
                        _activePersona.value = "student"
                    }
                }
            }
            launch {
                repository.getSyncQueueItems().collect { list ->
                    _pendingSyncCount.value = list.count { it.syncStatus == "PENDING" || it.syncStatus == "FAILED" }
                    _isSyncingWithWorkManager.value = list.any { it.syncStatus == "SYNCING" }
                }
            }
            launch {
                repository.teacherFeedbacks.collect { teacherFeedbacks.value = it }
            }
            launch {
                repository.getAllSchools().collect { allSchools.value = it }
            }
            launch {
                repository.getAllTeachers().collect { allTeachers.value = it }
            }
            launch {
                repository.getAllClassGroups().collect { allClassGroups.value = it }
            }
            // Load backend adaptive tasks once when student profile first becomes available
            launch {
                studentProfile.collect { profile ->
                    if (profile != null && !_backendTasksLoaded && _isOnline.value) {
                        _backendTasksLoaded = true
                        val loaded = repository.loadDailyTasksFromBackend(
                            studentId = profile.studentId,
                            subject = profile.activeSubject
                        )
                        if (loaded) Log.d("RafiqViewModel", "🎯 Backend adaptive tasks loaded for ${profile.name}")
                    }
                }
            }

            // Sync tasks automatically with student's active subject choice
            launch {
                studentProfile.collectLatest { profile ->
                    val subj = profile?.activeSubject ?: "اللغة العربية"
                    repository.getTasksBySubject(subj).collect { list ->
                        tasksList.value = list

                        // If no active task selected, pick first incomplete, or first one
                        val active = list.firstOrNull { !it.isCompleted } ?: list.firstOrNull()
                        _selectedTask.value = active
                        _predictiveChoice.value = active?.predictiveAnswer
                    }
                }
            }
            launch {
                repository.getAllTasks().collect { list ->
                    allTasksList.value = list
                }
            }
        }
    }

    fun setPersona(persona: String) {
        _activePersona.value = persona
        // Clear cached screens values
        _teacherGeneratedWorksheet.value = null
    }

    /**
     * Changes active subject (Language or Mathematics) in student space
     */
    fun selectSubject(subject: String) {
        viewModelScope.launch {
            val current = studentProfile.value ?: StudentProfile()
            val updated = current.copy(activeSubject = subject)
            repository.saveStudentProfile(updated)
            _predictiveChoice.value = null
            _selectedTask.value = null

            // Reload backend adaptive tasks for the new subject
            _backendTasksLoaded = false
            if (_isOnline.value) {
                val loaded = repository.loadDailyTasksFromBackend(
                    studentId = current.studentId,
                    subject = subject
                )
                if (loaded) _backendTasksLoaded = true
            }
        }
    }

    /**
     * Adjusts the student score (supports purchases/rewards in our gamified modules)
     */
    fun adjustStudentScore(points: Int) {
        viewModelScope.launch {
            val current = studentProfile.value ?: StudentProfile()
            val updated = current.copy(score = (current.score + points).coerceAtLeast(0))
            repository.saveStudentProfile(updated)
        }
    }

    /**
     * Submit predictive question "What do you expect correct response is?" prior to answers as required by the MVP
     */
    fun submitPrediction(option: String) {
        val task = _selectedTask.value ?: return
        _predictiveChoice.value = option
        val updatedTask = task.copy(predictiveAnswer = option)
        _selectedTask.value = updatedTask
        viewModelScope.launch {
            repository.updateTask(updatedTask)
        }
    }

    /**
     * Submits student response and performs Intelligent Error Analysis with Gemini
     */
    fun evaluateAnswer(selectedOption: String) {
        val task = _selectedTask.value ?: return
        val profile = studentProfile.value ?: StudentProfile()
        val isCorrect = (selectedOption == task.correctOption)
        val online = _isOnline.value

        _isDiagnosing.value = true

        viewModelScope.launch {
            if (isCorrect) {
                // Happy path: Update score, increment streak, update DNA positively
                val newScore = profile.score + 15
                val newStreak = profile.streak + 1
                val newLevel = ((newScore / 75) + 1).coerceAtMost(10)
                val didLevelUp = newLevel > profile.level
                val updatedProfile = profile.copy(
                    score = newScore,
                    streak = newStreak,
                    level = newLevel,
                    memoryScore = (profile.memoryScore + 0.05f).coerceAtMost(1.0f),
                    applicationScore = (profile.applicationScore + 0.04f).coerceAtMost(1.0f),
                    attentionScore = (profile.attentionScore + 0.03f).coerceAtMost(1.0f)
                )

                val updatedTask = task.copy(
                    isCompleted = true,
                    studentSelectedOption = selectedOption,
                    errorType = "إجابة صحيحة متميّزة!",
                    errorExplanation = if (online) {
                        "أحسنْت يا بطل! لقد استوعبت المفهوم بدقة وحصلت على تقدير كامل. استمر في السعي لحل كافة تمارين اليوم!"
                    } else {
                        "أحسنْت يا بطل! أوفلاين 📡💾 • تمّ حفظ تقديرك في الذاكرة المؤقتة لـ WorkManager وسنقوم بمزامنتها فورا عودة الإنترنت!"
                    },
                    isSyncedWithCloud = online
                )

                _selectedTask.value = updatedTask
                repository.updateTask(updatedTask)
                repository.saveStudentProfile(updatedProfile)
                _isDiagnosing.value = false

                _sessionCorrectCount++
                val studentName = profile.name.ifBlank { "شيماء" }
                val notifTitle: String
                val notifBody: String
                if (_sessionCorrectCount % 3 == 0) {
                    notifTitle = "🎉 $studentName أتمّت $_sessionCorrectCount تمارين اليوم!"
                    notifBody = "رصيدها الآن ${profile.score + 15} نقطة • تقدّم ممتاز في ${profile.activeSubject}"
                } else {
                    notifTitle = "✅ $studentName أجابت صح!"
                    notifBody = "أحسنت في سؤال ${task.questionText.take(40)}… • النقاط: ${profile.score + 15}"
                }
                val notifItem = com.example.data.NotificationItem(
                    notificationId = "notif_${System.currentTimeMillis()}",
                    userId = "parent_of_${profile.studentId}",
                    title = notifTitle,
                    bodyText = notifBody,
                    tenantId = profile.tenantId
                )
                repository.insertNotification(notifItem)
                _notifications.value = listOf(notifItem) + _notifications.value
                com.example.data.RafiqNotificationManager.sendLocal(
                    context = getApplication(),
                    title = notifTitle,
                    body = notifBody
                )

                if (didLevelUp) {
                    val levelNotifTitle = "🏆 $studentName وصلت للمستوى $newLevel!"
                    val levelNotifBody = "تهانينا! لقد تجاوزت ${newScore} نقطة. استمري في التفوق!"
                    val levelNotifItem = com.example.data.NotificationItem(
                        notificationId = "notif_level_${System.currentTimeMillis()}",
                        userId = "parent_of_${profile.studentId}",
                        title = levelNotifTitle,
                        bodyText = levelNotifBody,
                        tenantId = profile.tenantId
                    )
                    repository.insertNotification(levelNotifItem)
                    _notifications.value = listOf(levelNotifItem) + _notifications.value
                    com.example.data.RafiqNotificationManager.sendLocal(
                        context = getApplication(),
                        title = levelNotifTitle,
                        body = levelNotifBody,
                        notifId = newLevel + 9000
                    )
                }
            } else {
                // Sad path: call backend AI analysis (or offline fallback)
                val diagnosis = GeminiClient.diagnoseError(
                    studentId = profile.studentId,
                    taskId = task.id,
                    subject = task.subject,
                    question = task.questionText,
                    selectedAnswer = when (selectedOption) {
                        "A" -> task.optionA
                        "B" -> task.optionB
                        else -> task.optionC
                    },
                    correctAnswer = when (task.correctOption) {
                        "A" -> task.optionA
                        "B" -> task.optionB
                        else -> task.optionC
                    },
                    hint = task.hint
                )

                val errType = diagnosis.first
                val errExp = diagnosis.second

                // Adjust DNA domains based on specific error classification
                val updatedProfile = when {
                    errType.contains("تسرع") -> {
                        profile.copy(
                            attentionScore = (profile.attentionScore - 0.08f).coerceAtLeast(0.25f),
                            readingSpeedScore = (profile.readingSpeedScore - 0.04f).coerceAtLeast(0.20f)
                        )
                    }
                    errType.contains("مفاهيمي") -> {
                        profile.copy(
                            applicationScore = (profile.applicationScore - 0.10f).coerceAtLeast(0.20f),
                            logicScore = (profile.logicScore - 0.06f).coerceAtLeast(0.25f)
                        )
                    }
                    else -> {
                        profile.copy(
                            attentionScore = (profile.attentionScore - 0.05f).coerceAtLeast(0.25f),
                            applicationScore = (profile.applicationScore - 0.05f).coerceAtLeast(0.20f)
                        )
                    }
                }.copy(streak = 0) // reset active streak on incorrect answers

                val updatedTask = task.copy(
                    isCompleted = true,
                    studentSelectedOption = selectedOption,
                    errorType = errType,
                    errorExplanation = errExp,
                    isSyncedWithCloud = online
                )

                _selectedTask.value = updatedTask
                repository.updateTask(updatedTask)
                repository.saveStudentProfile(updatedProfile)
                _isDiagnosing.value = false
            }
            
            // Enqueue answer to backend sync queue (WorkManager will upload via POST /answers)
            repository.queueStudentAnswer(
                studentId = profile.studentId,
                taskId = task.id,
                selectedOption = selectedOption,
                isCorrect = isCorrect,
                tenantId = profile.tenantId ?: "tenant_default"
            )

            // Refresh parent advice with new DNA values after each answer
            loadParentAdviceLive()
        }
    }

    /**
     * Resets active task selection to proceed to next incomplete task
     */
    fun selectTask(task: LearningTask) {
        _selectedTask.value = task
        _predictiveChoice.value = task.predictiveAnswer
    }

    /**
     * Resets and re-seeds the database to showcase fresh walkthroughs
     */
    fun resetDatabase() {
        viewModelScope.launch {
            repository.clearAndSeedAll()
            _teacherGeneratedWorksheet.value = null
        }
    }

    /**
     * Triggers parent advice generation using specific child DNA metrics
     */
    fun loadParentAdviceLive() {
        val profile = studentProfile.value ?: return
        _adviceLoading.value = true
        viewModelScope.launch {
            val advice = GeminiClient.getParentAdvice(
                studentId = profile.studentId,
                childName = profile.name,
                memory = profile.memoryScore,
                logic = profile.logicScore,
                reading = profile.readingSpeedScore,
                attention = profile.attentionScore,
                application = profile.applicationScore
            )
            _customAdvice.value = advice
            _adviceLoading.value = false
        }
    }

    /**
     * Actionable SaaS metrics modifier. Demonstrates commercial billing value of SaaS platform
     */
    fun simulatePremiumPurchase() {
        viewModelScope.launch {
            val current = saasMetrics.value ?: SaaSMetric()
            val newUsers = current.activeUsers + 1
            val newMrr = current.mrrDzd + 800.0 // addition of standard Premium Parent monthly rate in Algerian Dinars
            val updated = current.copy(
                activeUsers = newUsers,
                mrrDzd = newMrr,
                conversionRate = (newUsers.toFloat() / current.trialCount).coerceAtMost(0.95f),
                churnRate = (current.churnRate - 0.001f).coerceAtLeast(0.01f)
            )
            repository.saveSaaSMetrics(updated)
        }
    }

    /**
     * Generates a fully customized worksheet utilizing Gemini AI for teachers based on student weaknesses
     */
    fun generateTeacherWorksheet(inputConcept: String) {
        _isGeneratingWorksheet.value = true
        val prompt = """
            أنت المساعد الذكي لمشروع "رفيق التعلّم". 
            قام المعلم بطلب بناء ورقة معالجة ورصد بيداغوجية مشوقة ومبسطة للطور الابتدائي حول مفهوم: "$inputConcept".
            صمم ورقة بيداغوجية رسمية مرجعية وفق وثيقة "مخططات معالجة التعثرات الثنائية" (الصادرة عن المفتشية العامة للبيداغوجيا بوزارة التربية الوطنية الجزائرية).
            يجب أن تتضمن الورقة البنية التالية مقسمة بخطوط بصرية واضحة جداً:
            
            1. ترويسة رسمية: تتضمن "مخطط معالجة تربوي ثنائي ومكافأة التحفيز بوزارة التربية الوطنية" والمفهوم المستهدف.
            2. بطاقة تشخيص التعثر (الخطأ المفاهيمي الشائع): تحديد مجهري للعقبة الإدراكية وطبيعة التسرع أو صعوبة الربط البصري.
            3. بروتوكول التجميع الثنائي (مخطط المعالجة الثنائية): توجيه عملي للمعلم لتشكيل ثنائيات الأقران (تلميذ مساعد + تلميذ مستهدف بالدعم) لتفكيك التعثر معاً بيداغوجياً.
            4. الأنشطة التطبيقية الثنائية المقترحة: ثلاثة أنشطة علاجية ميسرة جداً باللغة العربية الفصحى (مثال: تلوين الأنماط، الإكمال الموجّه، تتبع الأشكال بصرياً).
            5. القاعدة الذهبية والبديل البيداغوجي عند الوقف أو إجراء الحساب.
            
            اكتبها بأسلوب بيداغوجي رفيع، محترم، وصارم تنظيمياً لإعفاء الأساتذة من الأثر البيروقراطي وزيادة جاهزية القسم للإدماج الحقيقي للبرنامج الجزائري.
        """.trimIndent()

        val fallback = """
            🇩🇿 وزارة التربية الوطنية • المفتشية العامة للبيداغوجيا
            📋 وثيقة: مخطط معالجة التعثرات الثنائية (العلاج البيداغوجي الموجه)

            🎯 المفهوم المستهدف بالدعم: تمييز التاء المفتوحة والمربوطة في الطور الابتدائي
            ==================================================

            1. تشخيص التعثر وصعوبات التركيز المرصودة:
            • العقبة الإداركية: خلط التلميذ المشتت بين كتابة التاء مفتوحة أو مربوطة في الكلمة عند الوقف وتفضيل التخمين العشوائي السريع.
            
            2. بروتوكول التجميع الثنائي (Appariement Dyadique):
            • توجيه المعلم: قم بمزاوجة التلميذ المستهدف ذو التخمين الحركي السريع مع تلميذ مساعد ذو وتيرة متمهلة ومستقرة بؤرياً، ليقوما بحل الأنشطة بالنمذجة وتبادل الأدوار.

            3. الأنشطة العلاجية الثنائية الموصى بها:
            • نشاط 1 (فرز المجموعات اللونية): لوّن التاء الطليقة بالأزرق (الأفعال والاسم ثلاثي ساكن الوسط) والتاء المنغلقة بالوردي (الاسم المفرد المؤنث).
              [ شجرة - اخت - معلمات - حديقة - بنت ]
            • نشاط 2 (تحدي الإكمال والنطق الهادئ): ضع الرمز المناسب ( ت / ة ) مع نطق الكلمة عند التوقف القصير بالهاء.
              أ) سقط... الأمطار بغزار...  |  ب) ذهب... فاطم... إلى المكتب...
            • نشاط 3 (تفكيك كرات الكلمات): صحح الخطأ في الجملة التراكمية التالية: (كتب الرفيق كلمة حوتة مفردة).

            4. البديل البيداغوجي الذهبي:
            • انصح الصغار بالتفتيت البصري: انطق الكلمة بحرف 'الهاء'؛ فإذا استقر معناها وصح نطقها فهي مربوطة (مدرسة -> مدرسه)، وإن اختلت فهي مفتوحة مستقرة!
        """.trimIndent()

        viewModelScope.launch {
            val response = GeminiClient.getGeminiResponse(prompt, fallback)
            _teacherGeneratedWorksheet.value = response
            _isGeneratingWorksheet.value = false
        }
    }

    // --- Authentication Actions ---

    fun loginAsDemoUser() {
        viewModelScope.launch {
            _isCloudSyncing.value = true
            try {
                // 1. Seed rich 14-day demo data into Room
                repository.seedDemoProfileData()
                // 2. Login locally without any backend attempt
                val state = authRepository.loginAsLocalDemo()
                if (state is AuthState.LoggedIn) {
                    val account = repository.getAccountByEmail(state.session.email)
                    _currentUser.value = account
                    _activePersona.value = "student"
                    _isDemoSession.value = true
                    // 3. Preload parent advice so it's immediately visible (no Gemini call needed)
                    _customAdvice.value = """
بصمة شيماء التعليمية — تقرير رفيق الذكي 🧬

✅ نقاط قوة شيماء:
• ذاكرة لفظية قوية — تتذكر القواعد الإملائية وتحفظ الأمثلة بدقة ممتازة
• قراءتها سريعة وطلاقتها فوق متوسط المستوى الثالث
• تحسّن ملحوظ +23% في أسئلة جمع المؤنث السالم هذا الأسبوع

⚠️ نقاط تستحق المتابعة:
• تُسرع في حل مسائل الطرح بالاستعارة — متوسط وقتها 5 ثوانٍ فقط (الطبيعي 18 ثانية)
• مؤشر التركيز (52%) يشير لتشتت عند الأسئلة متعددة الخطوات

👨‍👩‍👧 توصية للمنزل:
شجّعي شيماء على قراءة كل سؤال بصوت عالٍ قبل الإجابة — هذه التقنية تقلل التسرع بنسبة 40%. خصصي 10 دقائق يوميًا لمراجعة التمارين المقترحة من رفيق.
                    """.trimIndent()
                }
            } catch (e: Exception) {
                Log.e("RafiqViewModel", "Demo login failed: ${e.message}")
            } finally {
                _isCloudSyncing.value = false
            }
        }
    }

    fun signIn(email: String, password: String, onResult: (Boolean) -> Unit) {
        _authError.value = null
        viewModelScope.launch {
            _isCloudSyncing.value = true
            when (val authResult = authRepository.login(email, password)) {
                is AuthState.LoggedIn -> {
                    val account = repository.getAccountByEmail(email)
                    _currentUser.value = account
                    _activePersona.value = account?.role ?: "student"
                    _isCloudSyncing.value = false
                    onResult(true)
                }
                is AuthState.Error -> {
                    _authError.value = authResult.message
                    _isCloudSyncing.value = false
                    onResult(false)
                }
                else -> {
                    _isCloudSyncing.value = false
                    onResult(false)
                }
            }
        }
    }

    fun signUp(email: String, password: String, role: String, fullName: String, onResult: (Boolean) -> Unit) {
        _authError.value = null
        if (email.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
            _authError.value = "الرجاء ملء جميع الحقول المطلوبة"
            onResult(false)
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _authError.value = "البريد الإلكتروني غير صالح — تأكد من الصيغة (مثال: nom@domaine.com)"
            onResult(false)
            return
        }
        viewModelScope.launch {
            _isCloudSyncing.value = true
            val roleEnum = UserRole.fromString(role)
            when (val authResult = authRepository.register(email, password, fullName, roleEnum)) {
                is AuthState.LoggedIn -> {
                    val account = repository.getAccountByEmail(email)
                    _currentUser.value = account
                    _activePersona.value = account?.role ?: role
                    _isCloudSyncing.value = false
                    onResult(true)
                }
                is AuthState.Error -> {
                    _authError.value = authResult.message
                    _isCloudSyncing.value = false
                    onResult(false)
                }
                else -> {
                    _isCloudSyncing.value = false
                    onResult(false)
                }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.logout()
            _currentUser.value = null
            _activePersona.value = "student"
            _isDemoSession.value = false
            _sessionCorrectCount = 0
            _notifications.value = emptyList()
        }
    }

    // --- SaaS Multi-Role Registration Methods ---

    fun signUpParent(email: String, password: String, fullName: String, onResult: (Boolean, String) -> Unit) {
        _authError.value = null
        if (email.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
            _authError.value = "الرجاء ملء جميع الحقول المطلوبة"
            onResult(false, "الرجاء ملء جميع الحقول")
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _authError.value = "البريد الإلكتروني غير صالح — تأكد من الصيغة (مثال: nom@domaine.com)"
            onResult(false, "بريد إلكتروني غير صالح")
            return
        }
        viewModelScope.launch {
            _isCloudSyncing.value = true
            when (val res = authRepository.signUpParent(email, password, fullName)) {
                is AuthResult.Success -> {
                    _isCloudSyncing.value = false
                    onResult(true, res.message)
                }
                is AuthResult.Failure -> {
                    _authError.value = res.message
                    _isCloudSyncing.value = false
                    onResult(false, res.message)
                }
            }
        }
    }

    fun createChildProfile(childName: String, childEmail: String, childPassword: String, onResult: (Boolean, String) -> Unit) {
        val parent = _currentUser.value ?: return
        if (childName.isEmpty() || childEmail.isEmpty() || childPassword.isEmpty()) {
            onResult(false, "الرجاء ملء جميع معلومات حساب الابن")
            return
        }
        viewModelScope.launch {
            _isCloudSyncing.value = true
            when (val res = authRepository.createChildProfile(parent.email, childName, childEmail, childPassword)) {
                is AuthResult.Success -> {
                    val updatedParent = repository.getAccountByEmail(parent.email)
                    _currentUser.value = updatedParent
                    _isCloudSyncing.value = false
                    onResult(true, res.message)
                }
                is AuthResult.Failure -> {
                    _isCloudSyncing.value = false
                    onResult(false, res.message)
                }
            }
        }
    }

    fun acceptParentalConsentAndCreateChild(
        childName: String,
        childEmail: String,
        childPassword: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val parent = _currentUser.value
        if (parent == null) {
            onResult(false, "يجب تسجيل الدخول كولي أمر أولاً")
            return
        }
        viewModelScope.launch {
            _isCloudSyncing.value = true
            // Save parental consent record
            val consentRecord = ConsentRecord(
                parentEmail = parent.email,
                childProposedName = childName,
                isAccepted = true,
                notes = "COPPA Confirmed: No open chat, no sales of child data, no behavioral ads."
            )
            repository.insertConsentRecord(consentRecord)

            // Ensure Privacy settings are active/stored
            val settings = PrivacySettings(
                parentEmail = parent.email,
                noOpenChat = true,
                noTargetedAdvertising = true,
                noSaleOfData = true,
                storeOnlyEducationalData = true
            )
            repository.insertPrivacySettings(settings)

            // Proceed with creating profile
            createChildProfile(childName, childEmail, childPassword) { success, msg ->
                _isCloudSyncing.value = false
                onResult(success, msg)
            }
        }
    }

    fun updatePrivacySettings(settings: PrivacySettings) {
        viewModelScope.launch {
            repository.insertPrivacySettings(settings)
        }
    }

    fun deleteChildProfile(profileId: Int, onResult: (Boolean, String) -> Unit) {
        val parent = _currentUser.value
        if (parent == null) {
            onResult(false, "يجب تسجيل الدخول كولي أمر أولاً")
            return
        }
        viewModelScope.launch {
            _isCloudSyncing.value = true
            repository.deleteStudentProfileById(profileId)

            // Remove linked name in parent account
            repository.linkStudentToParent(parent.id, "")
            val updatedParent = repository.getAccountByEmail(parent.email)
            _currentUser.value = updatedParent

            _isCloudSyncing.value = false
            onResult(true, "تم حذف ملف وبصمة الابن المعرفية نهائياً بنجاح وفق ضوابط COPPA.")
        }
    }

    fun exportChildEducationalData(profile: StudentProfile, context: android.content.Context) {
        val parent = _currentUser.value ?: return
        viewModelScope.launch {
            val records = consentRecords.value
            val settings = privacySettings.value
            val file = PdfReportGenerator.generateChildEducationalExportReport(
                context = context,
                profile = profile,
                privacy = settings,
                consentRecords = records
            )
            PdfReportGenerator.sharePdf(context, file, "تحميل ومشاركة مخرجات سجل التلميذ التعليمية")
        }
    }

    fun exportPrintableWorksheet(profile: StudentProfile, subject: String, concept: String, context: android.content.Context) {
        viewModelScope.launch {
            val file = PdfReportGenerator.generatePrintableSupportWorksheet(
                context = context,
                profile = profile,
                subjectType = subject,
                conceptFocus = concept
            )
            PdfReportGenerator.sharePdf(context, file, "تحميل ومشاركة ورقة الدعم الورقية المخصصة للطباعة")
        }
    }

    fun exportOfficialInspectionReport(
        context: android.content.Context,
        schoolCode: String,
        directorName: String,
        teachersCount: Int,
        classesCount: Int,
        studentsCount: Int,
        reportsCount: Int,
        activeSubscriptionsCount: Int
    ) {
        viewModelScope.launch {
            val file = PdfReportGenerator.generateOfficialInspectionReport(
                context = context,
                schoolCode = schoolCode,
                directorName = directorName,
                teachersCount = teachersCount,
                classesCount = classesCount,
                studentsCount = studentsCount,
                reportsCount = reportsCount,
                activeSubscriptionsCount = activeSubscriptionsCount
            )
            PdfReportGenerator.sharePdf(context, file, "تصدير ومشاركة تقرير التفتيش الأكاديمي الموحد")
        }
    }



    fun signUpTeacherWithSchoolCode(email: String, password: String, fullName: String, schoolCode: String, classes: String, onResult: (Boolean, String) -> Unit) {
        _authError.value = null
        if (email.isEmpty() || password.isEmpty() || fullName.isEmpty() || schoolCode.isEmpty() || classes.isEmpty()) {
            _authError.value = "الرجاء ملء جميع الحقول المطلوبة للمعلّم"
            onResult(false, "الرجاء ملء جميع الحقول")
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _authError.value = "البريد الإلكتروني غير صالح — تأكد من الصيغة (مثال: nom@domaine.com)"
            onResult(false, "بريد إلكتروني غير صالح")
            return
        }
        viewModelScope.launch {
            _isCloudSyncing.value = true
            when (val res = authRepository.signUpTeacherWithSchoolCode(email, password, fullName, schoolCode, classes)) {
                is AuthResult.Success -> {
                    _isCloudSyncing.value = false
                    onResult(true, res.message)
                }
                is AuthResult.Failure -> {
                    _authError.value = res.message
                    _isCloudSyncing.value = false
                    onResult(false, res.message)
                }
            }
        }
    }

    fun signUpSchoolAdmin(email: String, password: String, fullName: String, schoolName: String, onResult: (Boolean, String) -> Unit) {
        _authError.value = null
        if (email.isEmpty() || password.isEmpty() || fullName.isEmpty() || schoolName.isEmpty()) {
            _authError.value = "الرجاء ملء جميع الحقول المطلوبة للمدير"
            onResult(false, "الرجاء ملء جميع الحقول")
            return
        }
        viewModelScope.launch {
            _isCloudSyncing.value = true
            when (val res = authRepository.signUpSchoolAdmin(email, password, fullName, schoolName)) {
                is AuthResult.Success -> {
                    _isCloudSyncing.value = false
                    onResult(true, res.message)
                }
                is AuthResult.Failure -> {
                    _authError.value = res.message
                    _isCloudSyncing.value = false
                    onResult(false, res.message)
                }
            }
        }
    }

    fun linkStudent(studentName: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            _isCloudSyncing.value = true
            repository.linkStudentToParent(user.id, studentName)
            _currentUser.value = user.copy(linkedStudentName = studentName)
            _isCloudSyncing.value = false
        }
    }

    /**
     * Teacher / School Admin pushes an instant cloud update to student assignments in real-time
     */
    fun pushCustomTask(
        subject: String,
        title: String,
        question: String,
        a: String,
        b: String,
        c: String,
        correct: String,
        hint: String
    ) {
        viewModelScope.launch {
            _isCloudSyncing.value = true
            val newTask = LearningTask(
                subject = subject,
                level = 1,
                title = title,
                questionText = question,
                optionA = a,
                optionB = b,
                optionC = c,
                correctOption = correct,
                hint = hint,
                isDiagnostic = false
            )
            repository.insertTask(newTask)
            _isCloudSyncing.value = false
        }
    }

    /**
     * CSV/Excel Importer: Parses pasted CSV/spreadsheet lines to instantly register class students
     */
    fun importStudentsFromCsv(csvText: String) {
        viewModelScope.launch {
            _isCloudSyncing.value = true
            try {
                val lines = csvText.split("\n")
                for (line in lines) {
                    val trimmed = line.trim()
                    if (trimmed.isEmpty()) continue
                    // Supports comma, semicolon, or tab separation (copied directly from Excel, CSV, or LibreOffice Calc)
                    val parts = trimmed.split(Regex("[,;\t]")).map { it.trim() }
                    if (parts.isNotEmpty()) {
                        val name = parts.getOrNull(0) ?: "تلميذ جديد"
                        val score = parts.getOrNull(1)?.toIntOrNull() ?: 75
                        val misconception = parts.getOrNull(2) ?: "لا توجد ثغرات بيداغوجية ملحوظة"
                        val exercise = parts.getOrNull(3) ?: "بطاقات مراجعة عامة"
                        val solveTime = parts.getOrNull(4)?.toIntOrNull() ?: 24
                        
                        // Auto-determining Alert Level
                        val alertLevel = when {
                            score < 60 -> "high"
                            score < 80 -> "medium"
                            else -> "low"
                        }
                        
                        // Automatic evaluation of attention disorders: speed < 12s with grade < 65% triggers concentration alert
                        val concentrationTrouble = (solveTime < 12 && score < 65) || 
                                misconception.contains("تسرع") || 
                                misconception.contains("تشتت") ||
                                misconception.contains("انتباه")
                        
                        val feedback = TeacherFeedback(
                            studentName = name,
                            averageScore = score,
                            alertLevel = alertLevel,
                            commonMisconception = misconception,
                            suggestedExercise = exercise,
                            solveTimeSeconds = solveTime,
                            concentrationTroubleDetected = concentrationTrouble
                        )
                        repository.insertTeacherFeedback(feedback)
                    }
                }
            } catch (e: Exception) {
                _authError.value = "فشل في تحليل ملف الحسابات: ${e.message}"
            } finally {
                _isCloudSyncing.value = false
            }
        }
    }

    // --- Étape C: Industrial Secure Gateways & Offline-First Core Logic ---

    fun toggleNetworkStatus() {
        val nextMode = !_isOnline.value
        _isOnline.value = nextMode
        if (nextMode) {
            triggerBackgroundWorkManagerSync()
        }
    }

    fun toggleSecureGatewayMode() {
        val nextMode = !_isUsingSecureBackendGateway.value
        _isUsingSecureBackendGateway.value = nextMode
        GeminiClient.isUsingSecureBackendGateway = nextMode
    }

    fun switchEnvironment(env: AppEnvironment) {
        viewModelScope.launch {
            AppConfig.setEnvironment(getApplication(), env)
            _activeEnvironment.value = env
            _syncStatusMessage.value = "تم تحويل خادم الربط بنجاح إلى: ${env.id.uppercase()}"
            RetrofitClient.reset()
            try {
                authRepository.restoreSession()
            } catch (e: Exception) {
                Log.w("RafiqViewModel", "Restored state validation warning: ${e.message}")
            }
        }
    }

    /**
     * Triggers the real background WorkManager task to synchronize offline database changes
     */
    fun triggerBackgroundWorkManagerSync() {
        if (!_isOnline.value) {
            _syncStatusMessage.value = "⚠️ تعذر المزامنة: يرجى تفعيل اتصال الإنترنت أولاً لتشغيل مهام WorkManager المجدولة!"
            return
        }
        repository.triggerWorkManagerSync()
    }

    /**
     * Direct integration of Algerian (Edahabia, CIB) and Stripe APIs for Premium Family SaaS Subscription
     */
    fun startCheckoutSession(plan: RafiqPlan, paymentMethod: String) {
        viewModelScope.launch {
            _isCloudSyncing.value = true
            _syncStatusMessage.value = "🚀 جاري الاتصال بالخادم المركزي وتوليد جلسة الدفع الآمنة..."
            val tenantId = _currentUser.value?.tenantId ?: "tenant_default"
            try {
                val provider = PaymentProviderFactory.getProvider(paymentMethod)
                val session = provider.createCheckoutSession(
                    planId = plan.planId,
                    amountDzd = plan.priceDzd,
                    tenantId = tenantId,
                    successUrl = "https://rafiq-learning.dz/payment/success",
                    cancelUrl = "https://rafiq-learning.dz/payment/cancel"
                )
                _checkoutSession.value = session
                _checkoutPlan.value = plan
                _checkoutMethod.value = paymentMethod
                _syncStatusMessage.value = "🔒 تم تلقي رابط المصادقة الإلكترونية من البنك: ${provider.displayName}"
            } catch (e: Exception) {
                _syncStatusMessage.value = "⚠️ فشل التهيئة الأمنية لبوابة الدفع: ${e.message}"
            } finally {
                _isCloudSyncing.value = false
            }
        }
    }

    fun cancelCheckout() {
        _checkoutSession.value = null
        _checkoutPlan.value = null
        _checkoutMethod.value = null
        _syncStatusMessage.value = null
    }

    fun completeCheckoutWithToken(token: String) {
        val plan = _checkoutPlan.value ?: return
        val session = _checkoutSession.value ?: return
        val method = _checkoutMethod.value ?: "Edahabia"
        val user = _currentUser.value ?: return

        viewModelScope.launch {
            _isCloudSyncing.value = true
            _syncStatusMessage.value = "⏳ جاري معالجة الدفع وتنشيط رخص الاشتراك..."
            try {
                // 1. Create and store a payment record
                val paymentId = "pay_" + (100000..999999).random()
                val subscriptionId = "sub_" + user.tenantId.hashCode()
                val paymentRecord = PaymentRecord(
                    paymentId = paymentId,
                    subscriptionId = subscriptionId,
                    tenantId = user.tenantId ?: "tenant_default",
                    amountDzd = plan.priceDzd,
                    paymentMethod = method.uppercase(),
                    gatewayTransactionId = "txn_" + (1000000..9999999).random(),
                    status = "SUCCESS"
                )
                repository.insertPaymentRecord(paymentRecord)

                // 2. Insert Invoice record
                val invoiceId = "inv_" + (100000..999999).random()
                val invoice = Invoice(
                    invoiceId = invoiceId,
                    paymentId = paymentId,
                    subscriptionId = subscriptionId,
                    tenantId = user.tenantId ?: "tenant_default",
                    amountDzd = plan.priceDzd,
                    isPaid = true
                )
                repository.insertInvoice(invoice)

                // 3. Create Subscription record
                val subscriptionRecord = Subscription(
                    subscriptionId = subscriptionId,
                    planId = plan.planId,
                    tenantId = user.tenantId ?: "tenant_default",
                    status = "active",
                    expiresAt = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000)
                )
                repository.insertSubscription(subscriptionRecord)

                // 4. Update the parent VIP subscriber status
                val updatedUser = user.copy(isPremiumSubscriber = true)
                repository.saveAccount(updatedUser)
                _currentUser.value = updatedUser

                _checkoutSession.value = null
                _checkoutPlan.value = null
                _checkoutMethod.value = null

                _syncStatusMessage.value = "🎉 تم تنشيط الاشتراك وتحديث مؤشرات SaaS للأعمال بصفة آلية!"
            } catch (e: Exception) {
                _syncStatusMessage.value = "⚠️ فشل معالجة الدفع: ${e.message}"
            } finally {
                _isCloudSyncing.value = false
                _syncStatusMessage.value = null
            }
        }
    }

    fun subscribeParentPremium(paymentMethod: String, onResult: (Boolean) -> Unit) {
        startCheckoutSession(RafiqPlan.PREMIUM_PARENT, paymentMethod)
        onResult(true)
    }
}

data class SecureMessage(
    val id: String,
    val senderRole: String, // "teacher" or "parent"
    val senderName: String,
    val content: String,
    val timestamp: String,
    val isAlert: Boolean = false,
    val isCongratulations: Boolean = false
)

data class PhysicalReceipt(
    val id: String,
    val schoolId: String,
    val planId: String,
    val payerName: String,
    val paymentMethod: String, // e.g. "حوالة بريدية CCP" or "نقدًا"
    val amountDzd: Double,
    val referenceCode: String,
    val status: String, // "PENDING", "APPROVED", "REJECTED"
    val submittedAt: String
)

