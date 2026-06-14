package com.example.ui.screens.parent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ConsentRecord
import com.example.data.CheckoutSessionResponse
import com.example.data.LearningTask
import com.example.data.PrivacySettings
import com.example.data.RafiqPlan
import com.example.data.StudentProfile
import com.example.data.UserAccount
import com.example.ui.SecureMessage
import com.example.ui.components.BrandFooter
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Send

@Composable
fun ParentSpace(
    profile: StudentProfile,
    tasks: List<LearningTask> = emptyList(),
    advice: String?,
    adviceLoading: Boolean,
    currentUser: UserAccount?,
    onLoadLiveAdvice: () -> Unit,
    onLinkStudent: (String) -> Unit,
    onSimulatePurchase: (String) -> Unit,
    onCreateChildProfile: (String, String, String) -> Unit,
    checkoutSession: CheckoutSessionResponse?,
    checkoutPlan: RafiqPlan?,
    checkoutMethod: String?,
    onStartCheckout: (RafiqPlan, String) -> Unit,
    onCancelCheckout: () -> Unit,
    onConfirmCheckout: (String) -> Unit,
    consentRecords: List<ConsentRecord>,
    privacySettings: PrivacySettings?,
    onAcceptConsentAndCreateChild: (String, String, String, (Boolean, String) -> Unit) -> Unit,
    onUpdatePrivacySettings: (PrivacySettings) -> Unit,
    onDeleteChildProfile: (Int, (Boolean, String) -> Unit) -> Unit,
    onExportChildEducationalData: (StudentProfile) -> Unit,
    secureMessages: List<SecureMessage>,
    onSendSecureMessage: (String, String, String, Boolean, Boolean) -> Unit,
    onExportPrintableWorksheet: (StudentProfile, String, String) -> Unit,
    notifications: List<com.example.data.NotificationItem> = emptyList()
) {
    var selectedTab by remember { mutableStateOf(0) }
    var childInputName by remember { mutableStateOf("") }

    val tabTitles = listOf(
        "🧠 التقرير البيداغوجي والذكاء",
        "📄 أوراق عمل للطباعة",
        "💬 تواصل الأستاذة",
        "⚙️ ربط وإدارة الحساب"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        
        // Shared Child identity header card (always visible at top of parent dashboard to keep standard state reference)
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(Color(0xFFFDECE7), shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "👧", fontSize = 24.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "متابعة التلميذ(ة): ${profile.name}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2D1006)
                        )
                        Text(
                            text = "السنة الرابعة ابتدائي 🎒",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .background(Color(0xFFE0F2F1), RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${profile.score} xp",
                        color = Color(0xFF004D40),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Modern Scrollable Tab Row Component
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = Color(0xFFF4511E),
                edgePadding = 0.dp,
                divider = { HorizontalDivider(color = Color(0xFFF1F5F9)) }
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontSize = 11.5.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == index) Color(0xFFF4511E) else Color(0xFF64748B)
                            )
                        }
                    )
                }
            }
        }

        // Animated or simple conditional view switching depending on chosen tab:
        when (selectedTab) {
            0 -> { // Highlight of essential: Stats, AI report & advice, and DNA cognitive gaps
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Notification center
                    NotificationCenterCard(
                        notifications = notifications,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Real-time Reactive Stats & History
                    ReactiveDashboardCard(tasks = tasks, modifier = Modifier.padding(bottom = 16.dp))

                    // AI custom report card
                    ParentReportCard(
                        profile = profile,
                        advice = advice,
                        adviceLoading = adviceLoading,
                        isPremium = currentUser?.isPremiumSubscriber == true,
                        onLoadLiveAdvice = onLoadLiveAdvice,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // DNA evolution curve — 7 days of progress
                    DnaEvolutionChart(profile = profile, modifier = Modifier.padding(bottom = 16.dp))

                    // Cognitive DNA static bars
                    LearningDnaPanel(profile = profile, modifier = Modifier.padding(bottom = 16.dp))
                }
            }
            1 -> { // Worksheets & downloads
                PrintableSupportCard(
                    profile = profile,
                    tasks = tasks,
                    onExportPrintableWorksheet = onExportPrintableWorksheet,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
            2 -> { // Messenger
                AsyncSecureMessagingCard(
                    secureMessages = secureMessages,
                    onSendSecureMessage = onSendSecureMessage,
                    currentUser = currentUser,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
            3 -> { // Settings, Linking & Subscriptions
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Linking Form
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "⚙️ ربط ومزامنة حساب التلميذ سحابياً:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.End
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "أدخل اسم التلميذ لربطه بمجموعتك السحابية البيداغوجية والتعلمية فوراً:",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 11.dp),
                                textAlign = TextAlign.End
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (childInputName.isNotEmpty()) {
                                            onLinkStudent(childInputName)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF4511E)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(40.dp)
                                ) {
                                    Text("ربط سحابي ☁️", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                OutlinedTextField(
                                    value = childInputName,
                                    onValueChange = { childInputName = it },
                                    placeholder = { Text("مثال: شيماء", fontSize = 11.sp) },
                                    shape = RoundedCornerShape(12.dp),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFFF4511E),
                                        focusedLabelColor = Color(0xFFF4511E)
                                    )
                                )
                            }

                            if (currentUser?.linkedStudentName != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "تم الربط سحابياً بنجاح مع التلميذ: ${currentUser.linkedStudentName} 🔗",
                                    fontSize = 11.sp,
                                    color = Color(0xFF00796B),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }

                    // Compliance form
                    PrivacyConsentCard(
                        profile = profile,
                        consentRecords = consentRecords,
                        privacySettings = privacySettings,
                        onAcceptConsentAndCreateChild = onAcceptConsentAndCreateChild,
                        onUpdatePrivacySettings = onUpdatePrivacySettings,
                        onDeleteChildProfile = onDeleteChildProfile,
                        onExportChildEducationalData = onExportChildEducationalData
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Subscription Portal Card
                    SubscriptionCard(
                        currentUser = currentUser,
                        checkoutSession = checkoutSession,
                        checkoutPlan = checkoutPlan,
                        checkoutMethod = checkoutMethod,
                        onStartCheckout = onStartCheckout,
                        onCancelCheckout = onCancelCheckout,
                        onConfirmCheckout = onConfirmCheckout
                    )
                }
            }
        }

        BrandFooter()
    }
}

@Composable
fun PrintableSupportCard(
    profile: StudentProfile,
    tasks: List<LearningTask> = emptyList(),
    onExportPrintableWorksheet: (StudentProfile, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val lastFailedTask = tasks.lastOrNull { it.isCompleted && it.studentSelectedOption != it.correctOption }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFE0F2F1), RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "حفظ العينين 📵🚫",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00796B)
                    )
                }

                Text(
                    text = "📄 فُروض فِيزيائية ودَعَم ورقي للطباعة الكلاسيكية:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "يحب الأولياء في الجزائر الأنشطة المطبوعة للحد من وقت الجلوس أمام الشاشات. اضغط على أي زر لتوليد فوري ومجاني لورقة عمل مخصصة بالكامل لثغرة التلميذ الإملائية أو الحسابية ليعيد حلها بقلمه وسيالاته الملونة في البيت:",
                fontSize = 11.sp,
                color = Color(0xFF475569),
                lineHeight = 16.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Dynamic recommendation based on actual student activity errors
            if (lastFailedTask != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFF7ED), RoundedCornerShape(16.dp))
                        .border(1.dp, Color(0xFFFFEDD5), RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFFFEDD5), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "رصد تعثّر آلي 🚨",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFC2410C)
                                )
                            }
                            Text(
                                text = "💡 مقترَح ورقة دعم مخصصة لتعثّر الطفل الأخير:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF9A3412)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "أخفق التلميذ مؤخراً في سؤال مادة [${lastFailedTask.subject}]: \"${lastFailedTask.questionText}\"",
                            fontSize = 10.5.sp,
                            color = Color(0xFF7C2D12),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                val fallbackConcept = if (lastFailedTask.subject.contains("عربية")) {
                                    "التمييز البيداغوجي بين التاء المفتوحة والمربوطة في الوقف الشفوي والوصلي"
                                } else {
                                    "الجمع والطرح بالاستعارة والاحتفاظ ونقل مراتب اليد الحسابية"
                                }
                                onExportPrintableWorksheet(profile, lastFailedTask.subject, fallbackConcept)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF97316)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(38.dp)
                        ) {
                            Text(
                                text = "📂 تحميل ملف الدعم المخصص للتعثّر الحالي 📄📥",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Math sheet
                Button(
                    onClick = {
                        onExportPrintableWorksheet(
                            profile,
                            "الرياضيات",
                            "الجمع والطرح بالاستعارة والاحتفاظ ونقل مراتب اليد الحسابية"
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE0F2FE),
                        contentColor = Color(0xFF0288D1)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(42.dp),
                    border = BorderStroke(1.dp, Color(0xFFB3E5FC))
                ) {
                    Text("🔢 دعم الرياضيات ورقي", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                }

                // Arabic sheet
                Button(
                    onClick = {
                        onExportPrintableWorksheet(
                            profile,
                            "اللغة العربية",
                            "التمييز البيداغوجي بين التاء المفتوحة والمربوطة في الوقف الشفوي والوصلي"
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFDECE7),
                        contentColor = Color(0xFFF4511E)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(42.dp),
                    border = BorderStroke(1.dp, Color(0xFFFFCCBC))
                ) {
                    Text("📚 دعم العربية ورقي", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsyncSecureMessagingCard(
    secureMessages: List<SecureMessage>,
    onSendSecureMessage: (String, String, String, Boolean, Boolean) -> Unit,
    currentUser: UserAccount?,
    modifier: Modifier = Modifier
) {
    var replyText by remember { mutableStateOf("") }
    val parentName = currentUser?.fullName ?: "ولي أمر التلميذ"

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFAF8)),
        border = BorderStroke(1.dp, Color(0xFFFFE0D3)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFFFF0EB), RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "محمي تماماً 🔒",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF4511E)
                    )
                }

                Text(
                    text = "💬 قناة المراسلة الآمنة وبدون مشاركة أرقام الهاتف:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "قناة مزدوجة مشفرة للتنسيق التربوي مع الأستاذة مريم لحماية خصوصيتك ولترسيخ توجيهات الدعم:",
                fontSize = 11.sp,
                color = Color(0xFF64748B),
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(11.dp))

            // Messages feed
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFFF1F5F9), RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (secureMessages.isEmpty()) {
                    Text(
                        text = "لا توجد رسائل نشطة حالياً. ابدأ بإرسال ملاحظة للمعلمة.",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                        textAlign = TextAlign.Center
                    )
                } else {
                    secureMessages.forEach { msg ->
                        val isMe = msg.senderRole == "parent"
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (isMe) Alignment.Start else Alignment.End
                        ) {
                            Text(
                                text = msg.senderName,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isMe) Color(0xFF0F172A) else Color(0xFFF4511E)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            
                            val bubbleColor = when {
                                isMe -> Color(0xFFF1F5F9)
                                msg.isAlert -> Color(0xFFFEF2F2)
                                msg.isCongratulations -> Color(0xFFECFDF5)
                                else -> Color(0xFFFFF7F5)
                            }
                            val textBorderColor = when {
                                isMe -> Color(0xFFE2E8F0)
                                msg.isAlert -> Color(0xFFFEE2E2)
                                msg.isCongratulations -> Color(0xFFD1FAE5)
                                else -> Color(0xFFFFECE5)
                            }

                            Box(
                                modifier = Modifier
                                    .background(bubbleColor, RoundedCornerShape(14.dp))
                                    .border(1.dp, textBorderColor, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 11.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = msg.content,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    color = Color(0xFF334155),
                                    textAlign = TextAlign.End
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = msg.timestamp,
                                fontSize = 8.5.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Hot fast feedback triggers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Completed worksheet hot tip
                Button(
                    onClick = {
                        onSendSecureMessage(
                            "السلام عليكم أستاذة. لقد قمنا بطباعة وحل ورقة الدعم على الاحتفاظ هذا المساء، الاستيعاب والحمد لله في تقدم مطرد! 📝💪",
                            "parent",
                            parentName,
                            false,
                            false
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0F2FE), contentColor = Color(0xFF0369A1)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text("📝 حل ورقة الاحتفاظ/الدعم", fontSize = 9.sp)
                }

                Button(
                    onClick = {
                        onSendSecureMessage(
                            "نواجه صعوبة طفيفة في تدوير التاء وسماع الهاء. هل يمكن برمجة نشاط داعم موازن في القسم يوم غد؟",
                            "parent",
                            parentName,
                            false,
                            false
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9), contentColor = Color(0xFF475569)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text("ℹ️ طلب نشاط موازن", fontSize = 9.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Message compose field
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = {
                        if (replyText.trim().isNotEmpty()) {
                            onSendSecureMessage(replyText, "parent", parentName, false, false)
                            replyText = ""
                        }
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFFF4511E), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "إرسال",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }

                OutlinedTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    placeholder = {
                        Text(
                            text = "اكتب رسالة أو استفساراً للأستاذة مريم...",
                            fontSize = 11.sp,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.End
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(42.dp),
                    textStyle = LocalTextStyle.current.copy(
                        textAlign = TextAlign.End,
                        fontSize = 11.sp
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFF4511E),
                        focusedLabelColor = Color(0xFFF4511E)
                    ),
                    singleLine = true
                )
            }
        }
    }
}

@Composable
fun ReactiveDashboardCard(
    tasks: List<LearningTask>,
    modifier: Modifier = Modifier
) {
    val completedTasks = tasks.filter { it.isCompleted }
    val completedCount = completedTasks.size
    val totalCount = tasks.size
    val correctCount = completedTasks.count { it.studentSelectedOption == it.correctOption }
    val successRate = if (completedCount > 0) (correctCount.toFloat() / completedCount.toFloat() * 100).toInt() else 0

    // Get the last 3 completed tasks for the recent history feed
    val recentCompleted = completedTasks.takeLast(3).reversed()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFE0F2FE), RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "متابعة حيّة 📡",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0288D1)
                    )
                }
                Text(
                    text = "📊 لوحة متابعة نشاط التلميذ الفوري:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "إحصائيات تفاعلية في الوقت الحقيقي ترتبط مباشرة بتطبيقات وحلول الطفل:",
                fontSize = 11.sp,
                color = Color(0xFF64748B),
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Stat Cards Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Success rate
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                    border = BorderStroke(1.dp, Color(0xFFDCFCE7)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🎯 نسبة النجاح", fontSize = 10.sp, color = Color(0xFF166534), fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$successRate%",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (successRate >= 75) Color(0xFF15803D) else if (successRate >= 50) Color(0xFFD97706) else Color(0xFFDC2626)
                        )
                    }
                }

                // Solved Tasks
                Card(
                    modifier = Modifier.weight(1.2f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🎒 التمارين المنجزة", fontSize = 10.sp, color = Color(0xFF475569), fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$completedCount من $totalCount",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1E293B)
                        )
                    }
                }

                // Activity Index / Score
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)),
                    border = BorderStroke(1.dp, Color(0xFFFFEDD5)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🌟 نقاط النشاط", fontSize = 10.sp, color = Color(0xFF9A3412), fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "+${completedCount * 15} xp",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFC2410C)
                        )
                    }
                }
            }

            // Real-time progress bar of completed tasks
            if (totalCount > 0) {
                Spacer(modifier = Modifier.height(12.dp))
                val completionProgress = completedCount.toFloat() / totalCount.toFloat()
                LinearProgressIndicator(
                    progress = { completionProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Color(0xFF0288D1),
                    trackColor = Color(0xFFF1F5F9)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Recent exercises history list
            Text(
                text = "📜 سجل الأنشطة والتمارين الأخيرة للطفل:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF334155),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (recentCompleted.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAFC), RoundedCornerShape(16.dp))
                        .border(1.dp, Color(0xFFF1F5F9), RoundedCornerShape(16.dp))
                        .padding(vertical = 20.dp, horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "لم يقم الطفل بحل أي تمارين بعد اليوم. بمجرد إجابة التلميذ على تمرين، ستظهر تفاصيل الإجابات وتحليل الثغرات الفوري هنا للولي! 📱✏️",
                        fontSize = 10.5.sp,
                        color = Color(0xFF94A3B8),
                        textAlign = TextAlign.Center,
                        lineHeight = 15.sp
                    )
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    recentCompleted.forEach { task ->
                        val isCorrect = task.studentSelectedOption == task.correctOption
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = if (isCorrect) Color(0xFFF8FFFA) else Color(0xFFFFFBFB)),
                            border = BorderStroke(1.dp, if (isCorrect) Color(0xFFE8FDF0) else Color(0xFFFFECEC)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(11.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Correctness tag
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (isCorrect) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                                                RoundedCornerShape(6.dp)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (isCorrect) "إجابة صحيحة ✓" else "تعثّر مؤقت ⚠",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCorrect) Color(0xFF166534) else Color(0xFF991B1B)
                                        )
                                    }

                                    // Subject badge
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (task.subject.contains("عربية")) Color(0xFFFDF2F0) else Color(0xFFEFF6FF),
                                                RoundedCornerShape(6.dp)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = task.subject,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (task.subject.contains("عربية")) Color(0xFFC2410C) else Color(0xFF1D4ED8)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // Question layout (RTL alignment)
                                Text(
                                    text = "السؤال: ${task.questionText}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B),
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                // Options choices
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val studentSelText = when (task.studentSelectedOption) {
                                        "A" -> task.optionA
                                        "B" -> task.optionB
                                        "C" -> task.optionC
                                        else -> ""
                                    }
                                    val correctText = when (task.correctOption) {
                                        "A" -> task.optionA
                                        "B" -> task.optionB
                                        "C" -> task.optionC
                                        else -> ""
                                    }

                                    if (!isCorrect) {
                                        Text(
                                            text = "الإجابة الصحيحة: $correctText",
                                            fontSize = 9.5.sp,
                                            color = Color(0xFF15803D),
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.End
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                    }
                                    Text(
                                        text = "إجابة التلميذ: $studentSelText",
                                        fontSize = 9.5.sp,
                                        color = if (isCorrect) Color(0xFF15803D) else Color(0xFFB91C1C),
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.End
                                    )
                                }

                                // Interactive error diagnostic
                                if (!isCorrect && !task.errorExplanation.isNullOrEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFFFFFAF8), RoundedCornerShape(8.dp))
                                            .border(0.5.dp, Color(0xFFFFECE5), RoundedCornerShape(8.dp))
                                            .padding(7.dp)
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            Text(
                                                text = "🔬 تحليل المساعد الذكي رفيق للتعثّر الحالي:",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFFC2410C),
                                                textAlign = TextAlign.End,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = task.errorExplanation ?: "",
                                                fontSize = 9.5.sp,
                                                color = Color(0xFF57534E),
                                                lineHeight = 13.sp,
                                                textAlign = TextAlign.End,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

