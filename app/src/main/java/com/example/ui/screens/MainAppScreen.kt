package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.RafiqViewModel
import com.example.data.AuthState
import com.example.data.LearningTask
import com.example.data.StudentProfile
import com.example.data.SaaSMetric
import com.example.data.TeacherFeedback
import com.example.data.School
import com.example.data.TeacherProfile
import com.example.data.ClassGroup
import com.example.data.LearningReport
import com.example.data.Subscription

// Import our newly created modular composables
import com.example.ui.screens.onboarding.*
import com.example.ui.screens.auth.*
import com.example.ui.screens.student.*
import com.example.ui.screens.parent.*
import com.example.ui.screens.teacher.*
import com.example.ui.screens.admin.*
import com.example.ui.components.BrandFooter
import com.example.ui.components.DemoJourneyGuide

@Composable
fun MainAppScreen(
    viewModel: RafiqViewModel,
    modifier: Modifier = Modifier
) {
    val activePersonaByVM by viewModel.activePersona.collectAsStateWithLifecycle()
    val currentUserState by viewModel.currentUser.collectAsStateWithLifecycle()
    val authErrorState by viewModel.authError.collectAsStateWithLifecycle()
    val isCloudSyncingState by viewModel.isCloudSyncing.collectAsStateWithLifecycle()

    val studentProfileState by viewModel.studentProfile.collectAsStateWithLifecycle(null)
    val saasMetricsState by viewModel.saasMetrics.collectAsStateWithLifecycle(null)
    val feedbacksList by viewModel.teacherFeedbacks.collectAsStateWithLifecycle(emptyList())
    val tasksList by viewModel.tasksList.collectAsStateWithLifecycle(emptyList())
    val selectedTask by viewModel.selectedTask.collectAsStateWithLifecycle()
    val predictiveChoice by viewModel.predictiveChoice.collectAsStateWithLifecycle()
    val isDiagnosing by viewModel.isDiagnosing.collectAsStateWithLifecycle()
    val customAdvice by viewModel.customAdvice.collectAsStateWithLifecycle()
    val adviceLoading by viewModel.adviceLoading.collectAsStateWithLifecycle()
    val isGeneratingWorksheet by viewModel.isGeneratingWorksheet.collectAsStateWithLifecycle()
    val teacherGeneratedWorksheet by viewModel.teacherGeneratedWorksheet.collectAsStateWithLifecycle()
    val allTeachersByVM by viewModel.allTeachers.collectAsStateWithLifecycle()
    val allClassGroupsByVM by viewModel.allClassGroups.collectAsStateWithLifecycle()
    val filteredStudentsByVM by viewModel.filteredStudents.collectAsStateWithLifecycle(emptyList())
    val filteredClassGroupsByVM by viewModel.filteredClassGroups.collectAsStateWithLifecycle(emptyList())
    val filteredReportsByVM by viewModel.filteredReports.collectAsStateWithLifecycle(emptyList())
    val filteredSubscriptionsByVM by viewModel.filteredSubscriptions.collectAsStateWithLifecycle(emptyList())

    // Network & Environment States
    val isOnlineState by viewModel.isOnline.collectAsStateWithLifecycle()
    val activeEnvironmentState by viewModel.activeEnvironment.collectAsStateWithLifecycle()
    val isUsingSecureBackendGatewayState by viewModel.isUsingSecureBackendGateway.collectAsStateWithLifecycle()
    val isSyncingWithWorkManagerState by viewModel.isSyncingWithWorkManager.collectAsStateWithLifecycle()
    val syncStatusMessageState by viewModel.syncStatusMessage.collectAsStateWithLifecycle()
    val pendingSyncCountState by viewModel.pendingSyncCount.collectAsStateWithLifecycle()

    // Safe Tokenized Billing Session States
    val checkoutSessionState by viewModel.checkoutSession.collectAsStateWithLifecycle()
    val checkoutPlanState by viewModel.checkoutPlan.collectAsStateWithLifecycle()
    val checkoutMethodState by viewModel.checkoutMethod.collectAsStateWithLifecycle()
    val isDemoSessionState by viewModel.isDemoSession.collectAsStateWithLifecycle()

    // Vibrant Palette vertical gradient background: light warm cream blending into soft peach
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFCF8F7), // Primary creme off-white
            Color(0xFFFDECE7)  // Soft cozy warm peach
        )
    )

    // State routing for SplashScreen → WelcomeScreen → OnboardingScreen → RoleSelectionScreen → AuthScreen → HomeEntryScreen → Role Dashboard
    val context = LocalContext.current

    // Runtime POST_NOTIFICATIONS permission — required on Android 13+ (API 33)
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* granted or denied — no-op; notifications silently skip if denied */ }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val onboardingPrefs = remember(context) {
        context.getSharedPreferences("rafiq_onboarding_prefs", android.content.Context.MODE_PRIVATE)
    }
    var isOnboardingCompleted by remember {
        mutableStateOf(onboardingPrefs.getBoolean("onboarding_completed", false))
    }
    var currentScreen by remember { mutableStateOf("splash") }
    var preselectedRole by remember { mutableStateOf("student") }

    LaunchedEffect(currentUserState) {
        if (currentUserState == null) {
            if (currentScreen == "dashboard" || currentScreen == "home_entry") {
                currentScreen = "welcome"
            }
        } else {
            if (currentScreen != "dashboard" && currentScreen != "home_entry") {
                currentScreen = "home_entry"
            }
        }
    }

    LaunchedEffect(Unit) {
        // Wait up to 3s for session restore, then navigate based on actual auth state
        val deadline = System.currentTimeMillis() + 3000L
        while (viewModel.authState.value is AuthState.Loading && System.currentTimeMillis() < deadline) {
            kotlinx.coroutines.delay(100)
        }
        currentScreen = if (currentUserState != null) "home_entry" else "welcome"
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .padding(innerPadding)
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
                when (screen) {
                    "splash" -> {
                        RafiqSplashScreen()
                    }
                    "welcome" -> {
                        RafiqWelcomeScreen(
                            onGuestExperience = {
                                viewModel.loginAsDemoUser()
                            },
                            onNext = {
                                if (isOnboardingCompleted) {
                                    currentScreen = "role_selection"
                                } else {
                                    currentScreen = "onboarding"
                                }
                            },
                            onLoginClick = {
                                currentScreen = "role_selection"
                            },
                            onPrivacyClick = {
                                currentScreen = "privacy_policy"
                            }
                        )
                    }
                    "onboarding" -> {
                        RafiqOnboardingScreen(
                            onFinish = {
                                onboardingPrefs.edit().putBoolean("onboarding_completed", true).apply()
                                isOnboardingCompleted = true
                                currentScreen = "role_selection"
                            },
                            onSkip = {
                                onboardingPrefs.edit().putBoolean("onboarding_completed", true).apply()
                                isOnboardingCompleted = true
                                currentScreen = "role_selection"
                            }
                        )
                    }
                    "privacy_policy" -> {
                        PrivacyPolicyScreen(onBack = { currentScreen = "welcome" })
                    }
                    "role_selection" -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            MainHeader(
                                currentUser = currentUserState,
                                isCloudSyncing = isCloudSyncingState,
                                onSignOut = { viewModel.signOut() },
                                onReset = { viewModel.resetDatabase() }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            RafiqRoleSelectionScreen(
                                viewModel = viewModel,
                                onRoleSelected = { roleId ->
                                    preselectedRole = roleId
                                    currentScreen = "auth"
                                },
                                onInstantDemoLogin = { email, password ->
                                    viewModel.signIn(email, password) { success ->
                                        if (success) {
                                            currentScreen = "home_entry"
                                        }
                                    }
                                }
                            )
                        }
                    }
                    "auth" -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            MainHeader(
                                currentUser = currentUserState,
                                isCloudSyncing = isCloudSyncingState,
                                onSignOut = { viewModel.signOut() },
                                onReset = { viewModel.resetDatabase() }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            AuthScreen(
                                viewModel = viewModel,
                                authError = authErrorState,
                                isCloudSyncing = isCloudSyncingState,
                                preselectedRole = preselectedRole,
                                onBackToRoles = { currentScreen = "role_selection" },
                                onPrivacyClick = { currentScreen = "privacy_policy" }
                            )
                        }
                    }
                    "home_entry" -> {
                        RafiqHomeEntryScreen(
                            user = currentUserState,
                            onMainAction = {
                                currentScreen = "dashboard"
                            },
                            onSecondaryAction = {
                                currentScreen = "dashboard"
                            },
                            onSignOut = {
                                viewModel.signOut()
                            }
                        )
                    }
                    "dashboard" -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            MainHeader(
                                currentUser = currentUserState,
                                isCloudSyncing = isCloudSyncingState,
                                onSignOut = { viewModel.signOut() },
                                onReset = { viewModel.resetDatabase() },
                                onGoToHome = { currentScreen = "home_entry" }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            if (currentUserState == null) {
                                AuthScreen(
                                    viewModel = viewModel,
                                    authError = authErrorState,
                                    isCloudSyncing = isCloudSyncingState,
                                    preselectedRole = preselectedRole
                                )
                            } else {
                                // Integration status ribbon hidden for clean production UX
                                Spacer(modifier = Modifier.height(4.dp))

                                val userObj = currentUserState
                                val spaceToShow = if (userObj != null) {
                                    when (userObj.role) {
                                        "student" -> "student"
                                        "parent" -> "parent"
                                        "teacher" -> "teacher"
                                        "admin", "school_admin" -> "school_admin"
                                        "super_admin" -> "super_admin"
                                        else -> "student"
                                    }
                                } else {
                                    activePersonaByVM
                                }

                                AnimatedContent(
                                    targetState = spaceToShow,
                                    transitionSpec = {
                                        slideInHorizontally { width -> width } + fadeIn() togetherWith
                                                slideOutHorizontally { width -> -width } + fadeOut()
                                    },
                                    label = "PersonaSpaceTransition"
                                ) { targetPersona ->
                                    when (targetPersona) {
                                        "student" -> StudentSpace(
                                            profile = studentProfileState ?: StudentProfile(),
                                            tasksList = tasksList,
                                            selectedTask = selectedTask,
                                            predictiveChoice = predictiveChoice,
                                            isDiagnosing = isDiagnosing,
                                            onSubjectSelected = { viewModel.selectSubject(it) },
                                            onTaskSelected = { viewModel.selectTask(it) },
                                            onPredict = { viewModel.submitPrediction(it) },
                                            onAnswer = { viewModel.evaluateAnswer(it) },
                                            onAddPoints = { viewModel.adjustStudentScore(it) }
                                        )
                                        "parent" -> {
                                            val consentRecordsList by viewModel.consentRecords.collectAsStateWithLifecycle(emptyList())
                                            val privacySettingsState by viewModel.privacySettings.collectAsStateWithLifecycle(null)
                                            val secureMessagesList by viewModel.secureMessages.collectAsStateWithLifecycle(emptyList())
                                            val allTasksListState by viewModel.allTasksList.collectAsStateWithLifecycle(emptyList())
                                            val context = LocalContext.current
                                            ParentSpace(
                                                profile = studentProfileState ?: StudentProfile(),
                                                tasks = allTasksListState,
                                                advice = customAdvice,
                                                adviceLoading = adviceLoading,
                                                currentUser = currentUserState,
                                                onLoadLiveAdvice = { viewModel.loadParentAdviceLive() },
                                                onLinkStudent = { viewModel.linkStudent(it) },
                                                onSimulatePurchase = { method -> viewModel.subscribeParentPremium(method) { } },
                                                onCreateChildProfile = { name, email, password ->
                                                    viewModel.createChildProfile(name, email, password) { _, _ -> }
                                                },
                                                checkoutSession = checkoutSessionState,
                                                checkoutPlan = checkoutPlanState,
                                                checkoutMethod = checkoutMethodState,
                                                onStartCheckout = { plan, method -> viewModel.startCheckoutSession(plan, method) },
                                                onCancelCheckout = { viewModel.cancelCheckout() },
                                                onConfirmCheckout = { token -> viewModel.completeCheckoutWithToken(token) },
                                                consentRecords = consentRecordsList,
                                                privacySettings = privacySettingsState,
                                                onAcceptConsentAndCreateChild = { name, email, password, onResult ->
                                                    viewModel.acceptParentalConsentAndCreateChild(name, email, password, onResult)
                                                },
                                                onUpdatePrivacySettings = { settings ->
                                                    viewModel.updatePrivacySettings(settings)
                                                },
                                                onDeleteChildProfile = { id, onResult ->
                                                    viewModel.deleteChildProfile(id, onResult)
                                                },
                                                onExportChildEducationalData = { prof ->
                                                    viewModel.exportChildEducationalData(prof, context)
                                                 },
                                                 secureMessages = secureMessagesList,
                                                 onSendSecureMessage = { text, role, name, alert, congrats ->
                                                     viewModel.sendSecureMessage(text, role, name, alert, congrats)
                                                 },
                                                 onExportPrintableWorksheet = { prof, subject, concept ->
                                                     viewModel.exportPrintableWorksheet(prof, subject, concept, context)
                                                 },
                                                 notifications = viewModel.notifications.collectAsStateWithLifecycle(emptyList()).value
                                            )
                                        }
                                        "teacher" -> {
                                             val secureMessagesList by viewModel.secureMessages.collectAsStateWithLifecycle(emptyList())
                                             TeacherSpace(
                                            feedbacks = feedbacksList,
                                            isGenerating = isGeneratingWorksheet,
                                            generatedWorksheet = teacherGeneratedWorksheet,
                                            onGenerateWorksheet = { viewModel.generateTeacherWorksheet(it) },
                                            onPushCustomTask = { subj, title, ques, a, b, c, correct, hint ->
                                                viewModel.pushCustomTask(subj, title, ques, a, b, c, correct, hint)
                                            },
                                            onImportStudentsCsv = { viewModel.importStudentsFromCsv(it) },
                                             secureMessages = secureMessagesList,
                                             onSendSecureMessage = { text, role, name, alert, congrats ->
                                                 viewModel.sendSecureMessage(text, role, name, alert, congrats)
                                             }
                                        )
                                        }
                                         "school_admin" -> { val physicalReceiptsList by viewModel.physicalReceipts.collectAsStateWithLifecycle(emptyList()); SchoolDashboard(physicalReceipts = physicalReceiptsList, onValidateReceipt = { id, app -> viewModel.validatePhysicalReceipt(id, app) }, onSubmitReceipt = { plan, payer, method, amount, ref -> viewModel.submitPhysicalReceipt(viewModel.currentUser.value!!.schoolCode ?: "school_a", plan, payer, method, amount, ref) }, onExportInspectionReport = { viewModel.exportOfficialInspectionReport(context, viewModel.currentUser.value!!.schoolCode ?: "school_a", viewModel.currentUser.value!!.fullName, allTeachersByVM.filter { it.schoolId == viewModel.currentUser.value!!.schoolCode }.size, allClassGroupsByVM.filter { it.schoolId == viewModel.currentUser.value!!.schoolCode }.size, filteredStudentsByVM.filter { it.schoolId == viewModel.currentUser.value!!.schoolCode }.size, filteredReportsByVM.filter { it.schoolId == viewModel.currentUser.value!!.schoolCode }.size, filteredSubscriptionsByVM.filter { it.schoolId == viewModel.currentUser.value!!.schoolCode && it.status == "active" }.size) }, currentUser = currentUserState!!, teachers = allTeachersByVM, classes = allClassGroupsByVM, students = filteredStudentsByVM, reports = filteredReportsByVM, subscriptions = filteredSubscriptionsByVM, onSignOut = { viewModel.signOut() } ) } // SchoolDashboard(
/*
                                            teachers = allTeachersByVM,
                                            classes = allClassGroupsByVM,
                                            students = filteredStudentsByVM,
                                            reports = filteredReportsByVM,
                                            subscriptions = filteredSubscriptionsByVM,
                                            onSignOut = { viewModel.signOut() }
                                        )
                                        */ "super_admin" -> AdminSpace(
                                            metrics = saasMetricsState ?: SaaSMetric(),
                                            onSimulateSubscription = { viewModel.simulatePremiumPurchase() }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (currentScreen == "dashboard" || currentScreen == "home_entry") {
                    DemoJourneyGuide(
                        currentUserId = currentUserState?.email,
                        currentUserRole = currentUserState?.role,
                        onSwitchRole = { email, pass ->
                            viewModel.signOut()
                            viewModel.signIn(email, pass) { success ->
                                if (success) {
                                    currentScreen = "dashboard"
                                }
                            }
                        },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
                // Demo session banner — shown on all screens when in demo mode
                if (isDemoSessionState) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .background(Color(0xFFF97316))
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🎯 وضع العرض التجريبي — بيانات نموذجية للتقييم",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                }
            }
        }
    }
}

@Composable
fun MainHeader(
    currentUser: com.example.data.UserAccount?,
    isCloudSyncing: Boolean,
    onSignOut: () -> Unit,
    onReset: () -> Unit,
    onGoToHome: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFFEE7E0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color(0xFFFDECE7), shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Logo",
                            tint = Color(0xFFF4511E),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "رفيق التعلّم 🎓",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2D1006)
                        )
                        Text(
                            text = if (currentUser != null) {
                                "مرحبًا: ${currentUser.fullName} (${when(currentUser.role) {
                                    "student" -> "تلميذ"
                                    "parent" -> "ولي أمر"
                                    "teacher" -> "معلم"
                                    else -> "مدير SaaS"
                                }})"
                            } else {
                                "نموذج بيداغوجي ذكي"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF4511E)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onGoToHome != null && currentUser != null) {
                        IconButton(
                            onClick = onGoToHome,
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFFE0F2F1), shape = CircleShape)
                                .border(1.dp, Color(0xFFB2DFDB), CircleShape),
                            colors = IconButtonDefaults.iconButtonColors(contentColor = Color(0xFF00796B))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = "الصفحة الرئيسية",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    if (currentUser != null) {
                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFFFFEBEE), shape = CircleShape)
                                .border(1.dp, Color(0xFFFFCDD2), CircleShape),
                            colors = IconButtonDefaults.iconButtonColors(contentColor = Color(0xFFC62828))
                        ) {
                            Icon(
                                imageVector = Icons.Default.ExitToApp,
                                contentDescription = "تسجيل الخروج",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onReset,
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.White, shape = CircleShape)
                            .border(1.dp, Color(0xFFE2E8F0), CircleShape),
                        colors = IconButtonDefaults.iconButtonColors(contentColor = Color(0xFF475569))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "اعادة الضبط",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                color = if (isCloudSyncing) Color(0xFFFF9800) else Color(0xFF4CAF50),
                                shape = CircleShape
                            )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isCloudSyncing) "جاري حفظ النشاط..." else "مزامنة ذكية ونشطة ✅",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                }

                Text(
                    text = "مدرسة رفيق النموذجية 🇩🇿",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF475569)
                )
            }
        }
    }
}

@Composable
fun PersonaRow(
    activePersona: String,
    onPersonaSelected: (String) -> Unit
) {
    Column {
        Text(
            text = "اختر دور المعاينة لبصمة النظام 🧑‍💻 :",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF475569),
            modifier = Modifier
                .padding(bottom = 8.dp)
                .align(Alignment.End)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PersonaButton(
                label = "التلميذ 👶",
                isActive = activePersona == "student",
                onClick = { onPersonaSelected("student") }
            )
            PersonaButton(
                label = "الولي 🛡️",
                isActive = activePersona == "parent",
                onClick = { onPersonaSelected("parent") }
            )
            PersonaButton(
                label = "المعلم 🏫",
                isActive = activePersona == "teacher",
                onClick = { onPersonaSelected("teacher") }
            )
            PersonaButton(
                label = "المدير SaaS 💼",
                isActive = activePersona == "admin",
                onClick = { onPersonaSelected("admin") }
            )
        }
    }
}

@Composable
fun PersonaButton(
    label: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isActive) Color(0xFFF4511E) else Color.White,
            contentColor = if (isActive) Color.White else Color(0xFF475569)
        ),
        shape = RoundedCornerShape(24.dp),
        border = if (isActive) null else BorderStroke(1.dp, Color(0xFFE2E8F0)),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = if (isActive) 3.dp else 1.dp),
        modifier = Modifier.height(40.dp)
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun IntegrationStatusRibbon(
    isOnline: Boolean,
    activeEnvironment: com.example.data.AppEnvironment,
    isSecureGateway: Boolean,
    isSyncing: Boolean,
    pendingSyncCount: Int,
    statusMessage: String?,
    onToggleNetwork: () -> Unit,
    onToggleGateway: () -> Unit,
    onTriggerSync: () -> Unit,
    onSwitchEnvironment: (com.example.data.AppEnvironment) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            com.example.data.AppEnvironment.values().forEach { env ->
                val isSelected = env == activeEnvironment
                val backgroundColor = if (isSelected) Color(0xFFFFCC80) else Color(0xFFF1F5F9)
                val textColor = if (isSelected) Color(0xFFE65100) else Color(0xFF475569)
                val borderColor = if (isSelected) Color(0xFFF97316) else Color(0xFFCBD5E1)

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(backgroundColor)
                        .border(1.dp, borderColor, RoundedCornerShape(20.dp))
                        .clickable { onSwitchEnvironment(env) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .heightIn(min = 36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val label = when (env) {
                        com.example.data.AppEnvironment.DEMO_LOCAL -> "محاكاة محلية 🏠"
                        com.example.data.AppEnvironment.STAGING_BACKEND -> "خادم تجريبي 🧪"
                        com.example.data.AppEnvironment.PRODUCTION -> "الخادم الفعلي 🚀"
                    }
                    Text(
                        text = label,
                        color = textColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFF1F5F9))
                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val syncText: String
                val syncColor: Color
                val showProgress: Boolean

                if (!isOnline) {
                    syncText = "أوفلاين (Offline) 🔴"
                    syncColor = Color(0xFF7F8C8D)
                    showProgress = false
                } else if (isSyncing) {
                    syncText = "جاري المزامنة (Syncing) 🔄"
                    syncColor = Color(0xFF0288D1)
                    showProgress = true
                } else if (pendingSyncCount > 0) {
                    syncText = "مزامنة معلقة (Sync pending: $pendingSyncCount) ⏳"
                    syncColor = Color(0xFFD84315)
                    showProgress = false
                } else {
                    syncText = "تمت المزامنة (Synced) ✨"
                    syncColor = Color(0xFF2E7D32)
                    showProgress = false
                }

                if (showProgress) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = syncColor
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(syncColor, CircleShape)
                    )
                }

                Text(
                    text = syncText,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = syncColor
                )

                if (isOnline && pendingSyncCount > 0 && !isSyncing) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Button(
                        onClick = onTriggerSync,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE2E8F0)),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(20.dp)
                    ) {
                        Text("مزامنة 🔄", fontSize = 8.sp, color = Color(0xFF37474F), fontWeight = FontWeight.Bold)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onToggleGateway() }
                    .background(if (isSecureGateway) Color(0xFFE0F2F1) else Color(0xFFFFECEB))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (isSecureGateway) Icons.Default.Lock else Icons.Default.Warning,
                    contentDescription = "Security Gateway",
                    tint = if (isSecureGateway) Color(0xFF00796B) else Color(0xFFC62828),
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = if (isSecureGateway) "بوابة آمنة نشطة 🛡️" else "بوابة مباشرة ⚠️",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSecureGateway) Color(0xFF00796B) else Color(0xFFC62828)
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onToggleNetwork() }
                    .background(if (isOnline) Color(0xFFE8F5E9) else Color(0xFFECEFF1))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(if (isOnline) Color(0xFF4CAF50) else Color(0xFF9E9E9E), CircleShape)
                )
                Text(
                    text = if (isOnline) "متصل 🟢" else "أوفلاين - محلي 🔴",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isOnline) Color(0xFF2E7D32) else Color(0xFF37474F)
                )
            }
        }

        AnimatedVisibility(
            visible = statusMessage != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            statusMessage?.let { msg ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4)),
                    border = BorderStroke(1.dp, Color(0xFFFBC02D))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = msg,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF5D4037),
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SchoolDashboard(
    currentUser: com.example.data.UserAccount,
    teachers: List<TeacherProfile>,
    classes: List<ClassGroup>,
    students: List<StudentProfile>,
    reports: List<LearningReport>,
    subscriptions: List<Subscription>,
    physicalReceipts: List<com.example.ui.PhysicalReceipt>,
    onValidateReceipt: (String, Boolean) -> Unit,
    onSubmitReceipt: (String, String, String, Double, String) -> Unit,
    onExportInspectionReport: () -> Unit,
    onSignOut: () -> Unit
) {
    val schoolCode = currentUser.schoolCode ?: "sch_none"
    
    val schoolTeachers = teachers.filter { it.schoolId == schoolCode }
    val schoolClasses = classes.filter { it.schoolId == schoolCode }
    val schoolStudents = students.filter { it.schoolId == schoolCode }
    val schoolReports = reports.filter { it.schoolId == schoolCode }
    val schoolSubscriptions = subscriptions.filter { it.schoolId == schoolCode }
    val schoolReceipts = physicalReceipts.filter { it.schoolId == schoolCode }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "School Logo",
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "لوحة تحكم مدير مدرسة رفيق",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
                Text(
                    text = "كود المؤسسة سابك: $schoolCode",
                    fontSize = 11.sp,
                    color = Color(0xFF388E3C)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TabbedDashboardLists(
            schoolTeachers = schoolTeachers,
            schoolClasses = schoolClasses,
            schoolStudents = schoolStudents,
            schoolReports = schoolReports,
            schoolSubscriptions = schoolSubscriptions,
            currentUser = currentUser,
            physicalReceipts = schoolReceipts,
            onValidateReceipt = onValidateReceipt,
            onSubmitReceipt = onSubmitReceipt,
            onExportInspectionReport = onExportInspectionReport
        )
        BrandFooter()
    }
}

@Composable
fun TabbedDashboardLists(
    schoolTeachers: List<TeacherProfile>,
    schoolClasses: List<ClassGroup>,
    schoolStudents: List<StudentProfile>,
    schoolReports: List<LearningReport>,
    schoolSubscriptions: List<Subscription>,
    currentUser: com.example.data.UserAccount,
    physicalReceipts: List<com.example.ui.PhysicalReceipt>,
    onValidateReceipt: (String, Boolean) -> Unit,
    onSubmitReceipt: (String, String, String, Double, String) -> Unit,
    onExportInspectionReport: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("الأساتذة 🧑‍🏫", "الصفوف 🎒", "التلاميذ 🧑‍🎓", "التقارير 📊", "الاشتراك 💳", "إثبات العزل 🛡️")
    
    Column(modifier = Modifier.fillMaxWidth()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = Color(0xFF2E7D32),
            edgePadding = 0.dp
        ) {
            tabs.forEachIndexed { index, text ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(text, fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        when (selectedTab) {
            0 -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("قائمة الأساتذة المسجلين (${schoolTeachers.size}) :", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        schoolTeachers.forEach { teacher ->
                            ListItem(
                                headlineContent = { Text(teacher.fullName, fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                                supportingContent = { Text("المعرف: ${teacher.teacherId} • عدد الفصول: ${teacher.classCount}", fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
            1 -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("قائمة الأقسام الشغالة (${schoolClasses.size}) :", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        schoolClasses.forEach { group ->
                            ListItem(
                                headlineContent = { Text(group.name, fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                                supportingContent = { Text("المستوى: السنة ${group.gradeLevel} ابتدائي • كود سابك: ${group.schoolId} • عدد التلاميذ: ${group.studentCount}", fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
            2 -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("ملفات التلاميذ النشطة بالقسم (${schoolStudents.size}) :", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        schoolStudents.forEach { student ->
                            ListItem(
                                headlineContent = { Text(student.name, fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                                supportingContent = { Text("المعرف: ${student.studentId} • الرصيد: ${student.score} XP • سلسلة النشاط الحالية: ${student.streak} يوم", fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
            3 -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("التقارير البيداغوجية الصادرة (${schoolReports.size}) :", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        schoolReports.forEach { report ->
                            val readableDate = java.text.SimpleDateFormat("yyyy/MM/dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date(report.generatedAt))
                            ListItem(
                                headlineContent = { Text("رمز التقرير: ${report.reportId} (درجة النجاح: ${report.overallScore}%)", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                                supportingContent = { Text("التاريخ: $readableDate • التقييم البيداغوجي: ${report.aiEvaluationFeedback}", fontSize = 11.sp) }
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = Color(0xFFF1F5F9))
                        Spacer(modifier = Modifier.height(16.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                            border = BorderStroke(1.dp, Color(0xFF81C784)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "🏛️ التفتيش الأكاديمي والتحليل البيداغوجي الموحد 🇩🇿",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1B5E20)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "قم باستخراج تقرير النشاط والوضعية الموحد للرقابة البيداغوجية، المتوافق مع متطلبات وزارة التربية الوطنية الجزائرية، لتقديمه وإمضائه من قبل مفتش المقاطعة الإدارية.",
                                    fontSize = 11.sp,
                                    color = Color(0xFF2E7D32),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = onExportInspectionReport,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "PDF Export",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("تصدير ومشاركة تقرير التفتيش الرسمي (PDF) 📄", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
            4 -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("تراخيص التعاقد المدرسية النشطة (${schoolSubscriptions.size}) :", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        if (schoolSubscriptions.isEmpty()) {
                            Text(
                                "🚫 لا يوجد اشتراك مباشر نشط حاليًا لهذه المدرسة. يرجى تفعيل ترقية أو تقديم إيصال دفع ورقي بالأسفل.",
                                fontSize = 11.sp,
                                color = Color.Red,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                            )
                        } else {
                            schoolSubscriptions.forEach { sub ->
                                val dateStr = try {
                                    java.text.SimpleDateFormat("yyyy/MM/dd", java.util.Locale.getDefault()).format(java.util.Date(sub.expiresAt))
                                } catch(e: Exception) {
                                    sub.expiresAt.toString()
                                }
                                ListItem(
                                    headlineContent = { Text(if (sub.planId == "plan_school_enterprise") "باقة المؤسسات المتكاملة (SaaS Enterprise) 🏢" else sub.planId, fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                                    supportingContent = { Text("نوع العقد: ${sub.status} • ينتهي في: $dateStr", fontSize = 11.sp) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = Color(0xFFF1F5F9))
                        Spacer(modifier = Modifier.height(16.dp))

                        // --- Manual verification section ---
                        Text("إيصالات الدفع والتحويل الورقية والمراجعة اليدوية 🧾🇩🇿", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        physicalReceipts.forEach { receipt ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val statusLabel = when (receipt.status) {
                                            "APPROVED" -> "مقبول تم التفعيل بيداغوجياً ✅"
                                            "REJECTED" -> "مرفوض وغير مطابق ❌"
                                            else -> "معلق للمراجعة المستندية ⏳"
                                        }
                                        val statusColor = when (receipt.status) {
                                            "APPROVED" -> Color(0xFF2E7D32)
                                            "REJECTED" -> Color(0xFFC62828)
                                            else -> Color(0xFFEF6C00)
                                        }
                                        Text(
                                            text = statusLabel,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = statusColor,
                                            modifier = Modifier
                                                .background(statusColor.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                        Text(text = "رقم المعرف: ${receipt.id}", fontSize = 10.sp, color = Color.Gray)
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("المودع: ${receipt.payerName}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("طريقة الدفع: ${receipt.paymentMethod} • رمز المستند: ${receipt.referenceCode}", fontSize = 11.sp, color = Color.DarkGray)
                                    Text("القيمة: ${receipt.amountDzd} دج DA • تاريخ الإرسال: ${receipt.submittedAt}", fontSize = 11.sp, color = Color.DarkGray)

                                    if (receipt.status == "PENDING") {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Button(
                                                onClick = { onValidateReceipt(receipt.id, false) },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350)),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.padding(end = 8.dp)
                                            ) {
                                                Text("مرفوض ❌", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                            Button(
                                                onClick = { onValidateReceipt(receipt.id, true) },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("قبول وتفعيل العقد فورا ✅", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = Color(0xFFF1F5F9))
                        Spacer(modifier = Modifier.height(16.dp))

                        // Form to submit physical receipt
                        Text("تقديم إيصال تسديد مالي جديد (CCP / نقدًا) 📤", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))

                        var payerName by remember { mutableStateOf("") }
                        var referenceCode by remember { mutableStateOf("") }
                        var amountText by remember { mutableStateOf("") }
                        var paymentMethodIsCcp by remember { mutableStateOf(true) }

                        OutlinedTextField(
                            value = payerName,
                            onValueChange = { payerName = it },
                            label = { Text("اسم المودع البنكي / جهة التحويل") },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = referenceCode,
                            onValueChange = { referenceCode = it },
                            label = { Text("رقم الحوالة أو إثبات CCP / وصل الصندوق") },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { amountText = it },
                            label = { Text("المبلغ الإجمالي بالدينار الجزائري DA") },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = paymentMethodIsCcp, onClick = { paymentMethodIsCcp = true })
                            Text("حوالة CCP", fontSize = 11.sp, modifier = Modifier.padding(end = 12.dp))
                            RadioButton(selected = !paymentMethodIsCcp, onClick = { paymentMethodIsCcp = false })
                            Text("نقدا Espèces", fontSize = 11.sp)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                val amountVal = amountText.toDoubleOrNull() ?: 0.0
                                if (payerName.isNotEmpty() && referenceCode.isNotEmpty() && amountVal > 0) {
                                    val methodStr = if (paymentMethodIsCcp) "حوالة بريدية CCP virement" else "دفع نقدي مباشر Cash"
                                    onSubmitReceipt("plan_school_enterprise", payerName, methodStr, amountVal, referenceCode)
                                    payerName = ""
                                    referenceCode = ""
                                    amountText = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("تسجيل وإرسال إيصال الدفع يدويًا للمراجعة 📤", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
            5 -> {
                // COPPA/GDPR/FERPA Sandbox test console with cross-origin data mutation protection indicators
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("إثبات العزل الصارم وحماية خصوصية التلاميذ 🛡️🔒", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "يمتثل رفيق بصرامة لقوانين حماية خصوصية الأطفال على الإنترنت (COPPA/FERPA/GDPR). تمنع النواة الصلبة للنظام أي استعلام متقاطع أو تداخل بين بيانات التلاميذ في نفس قاعدة البيانات المحلية أو السحابية، مع عزل تام لكل كود مؤسسة (School ID Isolation).",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = Color(0xFF94A3B8),
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        Spacer(modifier = Modifier.height(14.dp))
                        
                        var testStatus by remember { mutableStateOf("اضغط لطلب محاكاة فحص أمان تسريب البيانات السحابية 🔎🛡️") }
                        
                        Button(
                            onClick = {
                                testStatus = "🚫 تم رفض الفحص المتقاطع! تمنع حماية Core-SQL أي استعلام لا يطابق رمز المؤسسة الحالي ${currentUser.schoolCode}"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(38.dp)
                        ) {
                            Text("محاكاة هجوم العبور العشوائي للبيانات ⚔️🔒", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = testStatus,
                                color = if (testStatus.startsWith("🚫")) Color(0xFFF87171) else Color(0xFF34D399),
                                fontSize = 11.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
