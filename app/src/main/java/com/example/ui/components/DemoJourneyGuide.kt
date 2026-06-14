package com.example.ui.components

import androidx.compose.animation.*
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Data representation of a structured demo journey in Rafiq Learning
 */
data class DemoJourneyOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val accentColor: Color,
    val email: String,
    val pass: String,
    val steps: List<String>
)

@Composable
fun DemoJourneyGuide(
    currentUserId: String?,
    currentUserRole: String?,
    onSwitchRole: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }
    var selectedJourneyId by remember { mutableStateOf(currentUserRole ?: "student") }
    var activeTab by remember { mutableStateOf(0) } // 0 = Roles, 1 = Live Sandbox Simulator

    // Simulator-specific states
    var simSubject by remember { mutableStateOf("math") } // "math" or "arabic"
    var simPrediction by remember { mutableStateOf<String?>(null) }
    var simSelectedAnswer by remember { mutableStateOf<String?>(null) }
    var simIsProcessing by remember { mutableStateOf(false) }
    var simShowResult by remember { mutableStateOf(false) }

    // Keep selected journey in sync when user signs in outside the panel
    LaunchedEffect(currentUserRole) {
        if (currentUserRole != null) {
            selectedJourneyId = currentUserRole
        }
    }

    val journeys = remember {
        listOf(
            DemoJourneyOption(
                id = "student",
                title = "مسار التلميذ البطل 🎒",
                subtitle = "تجربة حل التمارين والتصحيح البيداغوجي المطور",
                description = "يعيش التلميذ تجربة تفاعلية لحل تمارين الرياضيات واللغة مع كشف فوري لنقاط الضعف والتسرّع وبناء بصمته المعرفية بصفة مستمرة.",
                icon = Icons.Filled.Face,
                accentColor = Color(0xFFF4511E),
                email = "student@rafiq.com",
                pass = "student123",
                steps = listOf(
                    "اضغط على بطاقة مراجعة 'الضرب في عدد من رقمين' أو 'خوارزمية القسمة الطويلة' 📝.",
                    "جرب اختيار إجابة صحيحة أو خاطئة (لتجربة كشف التسرع وصعوبات الحساب) 🧐.",
                    "اضغط على زر 'التحقق التدريجي من الإجابة' لتفعيل الفحص البيداغوجي الفوري ورؤية التحليل دون الإشارة للـ AI!"
                )
            ),
            DemoJourneyOption(
                id = "parent",
                title = "مسار ولي الأمر المتابع 🛡️",
                subtitle = "الوصول لخريطة المتابعة والاستشارة البيداغوجية الفورية",
                description = "يتابع الأولياء تطور مهارات أبنائهم عبر تقارير تفصيلية وخريطة مهارية فريدة، مع إمكانية تحسين خطط التدخل ودعمهم بملفات علاجية ممتازة.",
                icon = Icons.Filled.Favorite,
                accentColor = Color(0xFF0D9488),
                email = "parent@rafiq.com",
                pass = "parent123",
                steps = listOf(
                    "تصفح قسم 'المستشار التربوي المتكامل' لعرض نصائح الدعم وحقائب المرافقة 🧠.",
                    "جرب نقر زر 'توليد استشارة تربوية حيّة' لرؤية تقييم المهارات الفوري لطفلك 🧬.",
                    "جرب تفعيل الباقة الممتازة عبر CCP ومحاكاة الدفع، أو قم بـ 'تصدير الوضعية بصيغة PDF' 📄 لمشاهدة المخرجات الدقيقة!"
                )
            ),
            DemoJourneyOption(
                id = "teacher",
                title = "مسار الأستاذ المنسق 👨‍🏫",
                subtitle = "إدارة رصد صعوبات القسم وتوليد أوراق علاجية مخصصة",
                description = "يستطيع الأستاذ رصد تحليلات تفرّد التلاميذ وثغراتهم المشتركة في القسم، وتوليد أوراق عمل بيداغوجية مطبوعة لمعالجة الصعوبات بضغطة واحدة.",
                icon = Icons.Filled.Star,
                accentColor = Color(0xFF7C3AED),
                email = "teacherA@rafiq.com",
                pass = "teacherA123",
                steps = listOf(
                    "تصفح تحليلات وإحداثيات القسم للكشف الآلي للثغرات واضطرابات التسرّع 📊.",
                    "اختر مفهوماً دراسياً (كصعوبات الضرب) ثم اضغط على 'توليد أوراق علاجية مخصصة' لتشكيل نموذج علاجي متكامل 📝.",
                    "جرب إرسال تنبيه تهنئة بيداغوجي أو استدعاء فوري لعائلات التلاميذ عبر سجل الرسائل الآمنة في اللوحة!"
                )
            ),
            DemoJourneyOption(
                id = "admin",
                title = "مسار مدير المؤسسة 🏢",
                subtitle = "التحكم في عقود الاشتراك والتراخيص والرقابة الإدارية المعتمدة",
                description = "لوحة رقمية متكاملة لمدراء المدارس ومراكز الدعم بالجزائر لإثبات ومصادقة وصولات المشتركين وتوليد التقارير الرسمية المصدقة للوزارة.",
                icon = Icons.Filled.Home,
                accentColor = Color(0xFF15803D),
                email = "adminA@rafiq.com",
                pass = "adminA123",
                steps = listOf(
                    "افحص قائمة التلاميذ المسجلين والأفواج التربوية المبرمجة للفصل الأول 🎒.",
                    "تفقد 'سجل وصولات الدفع الورقية'CCP وقم بـ 'المصادقة' الفورية لتفعيل اشتراك طالب وتحديث المزامنة 🧾.",
                    "انقر على 'تصدير التقرير الرسمي للمفتشية' لاستخراج وطباعة المستند التربوي الرسمي الجزائري بصيغة PDF الممتازة 🇩🇿!"
                )
            ),
            DemoJourneyOption(
                id = "super_admin",
                title = "مسار الإدارة العامة SaaS 👑",
                subtitle = "مراقبة البنية السحابية وإحصاء المخرجات وعائدات النشاط الحية",
                description = "فضاء مركزي لمسيري وبناة منظومة رفيق لمتابعة صحة الخوادم، عقود SaaS المفعلة، المزامنة السحابية وقاعدة البيانات المعرفية الموحدة.",
                icon = Icons.Filled.Settings,
                accentColor = Color(0xFF37474F),
                email = "super@rafiq.com",
                pass = "admin123",
                steps = listOf(
                    "راقب مؤشرات الخوادم السحابية ونسب استجابة واجهات الاتصال وبوابات الأمان 💻.",
                    "اضغط على زر 'مزامنة المعالجة الحالية' لإرسال وتحفيز المزامنة الآمنة للملفات المعلقة 🚀.",
                    "تابع نمو المنصة المباشر وتدفق الاشتراكات المفعلة لإتمام الرؤية التوضيحية المتكاملة لرحلة رفيق!"
                )
            )
        )
    }

    val activeJourney = journeys.find { it.id == selectedJourneyId } ?: journeys[0]

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        if (!isExpanded) {
            // Compact Floating Entry Badge
            Card(
                onClick = { isExpanded = true },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF2D1006)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .wrapContentSize()
                    .testTag("floating_demo_guide_trigger")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Explore Guide",
                        tint = Color(0xFFFFD54F),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "دليل تجربة مسارات رفيق المتكاملة 🧭✨",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        } else {
            // Fully Interactive Dashboard Overlay for Journeys & Simulator
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 580.dp)
                    .testTag("demo_guide_expanded_card"),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(2.dp, Color(0xFF2D1006).copy(alpha = 0.82f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    // Header of the Panel
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { isExpanded = false },
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFFF1F5F9), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close",
                                modifier = Modifier.size(16.dp),
                                tint = Color(0xFF475569)
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = "فضاء تجربة رفيق المتكامل",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF2D1006)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(Color(0xFFFFF9C4), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "Compass",
                                    tint = Color(0xFFF57F17),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Tab Selector: Roles Guide vs Interactive Sandbox
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF1F5F9))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Button(
                            onClick = { activeTab = 1 },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (activeTab == 1) Color.White else Color.Transparent,
                                contentColor = if (activeTab == 1) Color(0xFFF4511E) else Color(0xFF64748B)
                            ),
                            elevation = if (activeTab == 1) ButtonDefaults.buttonElevation(defaultElevation = 1.dp) else null,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.ThumbUp, contentDescription = "Sim", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("⚡ محاكي الاختبار المتكامل", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = { activeTab = 0 },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (activeTab == 0) Color.White else Color.Transparent,
                                contentColor = if (activeTab == 0) Color(0xFF2D1006) else Color(0xFF64748B)
                            ),
                            elevation = if (activeTab == 0) ButtonDefaults.buttonElevation(defaultElevation = 1.dp) else null,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Person, contentDescription = "Roles", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("🧭 مسارات استكشاف الأدوار", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (activeTab == 0) {
                        // TAB 0: ROLES & JOURNEYS TOUR
                        Text(
                            text = "اختر أحد الأدوار التالية لتبديل الحساب فوراً ببيانات نموذجية غنية وتجربة السيناريو المطلوب:",
                            fontSize = 11.sp,
                            color = Color(0xFF475569),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Horizontal selection of Roles / Journeys
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            journeys.forEach { journey ->
                                val isSelected = journey.id == selectedJourneyId
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) journey.accentColor.copy(alpha = 0.15f)
                                            else Color(0xFFF8FAFC)
                                        )
                                        .clickable { selectedJourneyId = journey.id }
                                        .padding(horizontal = 4.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = journey.icon,
                                            contentDescription = journey.title,
                                            tint = if (isSelected) journey.accentColor else Color(0xFF64748B),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = journey.title.split(" ")[1], // Get just the title name (e.g., التلميذ)
                                            fontSize = 9.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) journey.accentColor else Color(0xFF64748B)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Current detailed scenario info + Steps (Scrollable)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFF8FAFC))
                                .border(BorderStroke(1.dp, Color(0xFFE2E8F0)), RoundedCornerShape(16.dp))
                                .padding(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.End
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val isCurrentActiveUser = currentUserRole == activeJourney.id
                                    if (isCurrentActiveUser) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(activeJourney.accentColor.copy(alpha = 0.15f))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "المسار النشط حالياً ✅",
                                                color = activeJourney.accentColor,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.width(1.dp))
                                    }

                                    Text(
                                        text = activeJourney.title,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = activeJourney.accentColor
                                    )
                                }

                                Text(
                                    text = activeJourney.subtitle,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B),
                                    modifier = Modifier.padding(top = 4.dp),
                                    textAlign = TextAlign.End
                                )

                                Text(
                                    text = activeJourney.description,
                                    fontSize = 10.sp,
                                    color = Color(0xFF64748B),
                                    modifier = Modifier.padding(top = 4.dp),
                                    textAlign = TextAlign.End
                                )

                                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFE2E8F0))

                                // Steps Checklist Header
                                Text(
                                    text = "👣 خطوات الاستكشاف الموصى بها بالمنصة (ديمو):",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2D1006),
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                activeJourney.steps.forEachIndexed { index, step ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = step,
                                            fontSize = 9.5.sp,
                                            color = Color(0xFF334155),
                                            modifier = Modifier.weight(1f).padding(end = 6.dp),
                                            textAlign = TextAlign.End
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .background(activeJourney.accentColor.copy(alpha = 0.1f), CircleShape)
                                                .padding(top = 1.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${index + 1}",
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = activeJourney.accentColor
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Switch Profile Button
                        Button(
                            onClick = { onSwitchRole(activeJourney.email, activeJourney.pass) },
                            colors = ButtonDefaults.buttonColors(containerColor = activeJourney.accentColor),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("switch_to_journey_btn_${activeJourney.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "تفعيل المسار والذهاب للوحة القيادة 🚀✨",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Activate Journey",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                    } else {
                        // TAB 1: LIVE INTERACTIVE PEDAGOGICAL SANDBOX SIMULATOR
                        // Anyone can run a test right here!
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                        ) {
                            // Theme Selection (Math vs Arabic)
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Card(
                                    onClick = {
                                        simSubject = "arabic"
                                        simPrediction = null
                                        simSelectedAnswer = null
                                        simShowResult = false
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (simSubject == "arabic") Color(0xFFE0F2F1) else Color(0xFFF1F5F9)
                                    ),
                                    border = if (simSubject == "arabic") BorderStroke(2.dp, Color(0xFF009688)) else null,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp).fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("اللغة العربية 📖", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (simSubject == "arabic") Color(0xFF004D40) else Color(0xFF475569))
                                        Text("ثنائية التاء والوقف", fontSize = 8.sp, color = Color(0xFF64748B))
                                    }
                                }

                                Card(
                                    onClick = {
                                        simSubject = "math"
                                        simPrediction = null
                                        simSelectedAnswer = null
                                        simShowResult = false
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (simSubject == "math") Color(0xFFFDECE7) else Color(0xFFF1F5F9)
                                    ),
                                    border = if (simSubject == "math") BorderStroke(2.dp, Color(0xFFF4511E)) else null,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp).fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("الرياضيات 🔢", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (simSubject == "math") Color(0xFF941800) else Color(0xFF475569))
                                        Text("الطرح بالاستعارة المطور", fontSize = 8.sp, color = Color(0xFF64748B))
                                    }
                                }
                            }

                            // Dynamic Live Question Card
                            val currentQuestionTitle = if (simSubject == "math") "الرياضيات: الطرح بالاستعارة" else "عربية: قاعدة التاء في الجمل"
                            val currentQuestionText = if (simSubject == "math") "احسب ناتج العملية التالية: 42 - 17. ماذا نفعل في أول خطوتنا لتسجيل الحل وتجنب الفهم العشوائي؟" else "اختر الإملاء الصحيح مفرداً لكلمة (بـيــت) في نهاية الجملة البيداغوجية:"
                            val optA = if (simSubject == "math") "نطرح 2 من 7 فنكتب 5 (طرح عشوائي متسرع) ❌" else "بـيْـتٌ (تاء مفتوحة متميزة) ✅"
                            val optB = if (simSubject == "math") "نستعير 10 لتصبح 12 ثم نطرح منها 7 (إجابة نموذجية) ✅" else "بـيْـةٌ (تاء مربوطة - خطأ بنيوي) ❌"
                            val optC = if (simSubject == "math") "نضرب الرقمين 2 في 7 دون طرح (تخمين حركي) ❌" else "بـيْـطٌ (مخرج الحرف مضطرب) ❌"
                            val correctChar = if (simSubject == "math") "B" else "A"

                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDE7).copy(alpha = 0.6f)),
                                border = BorderStroke(1.dp, Color(0xFFFFE082))
                            ) {
                                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.End) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier.background(Color(0xFFFFF9C4), RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("تلميح رفيق 🧠", fontSize = 8.sp, color = Color(0xFFD84315), fontWeight = FontWeight.Bold)
                                        }
                                        Text(currentQuestionTitle, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF795548))
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(currentQuestionText, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723), textAlign = TextAlign.End)
                                }
                            }

                            // Meta-cognitive Prediction Phase
                            if (simPrediction == null && !simShowResult) {
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                                    border = BorderStroke(1.dp, Color(0xFFA5D6A7))
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.End) {
                                        Text("🔮 بصمة الثقة المعرفية المتطلبة (توقع إجابتك):", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                        Text("قبل محاولة فحص الحل، ما هو الخيار الذي تتوقع أن يكون نموذجياً؟", fontSize = 8.5.sp, color = Color(0xFF558B2F))
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            listOf("أ", "ب", "ج").forEachIndexed { idx, value ->
                                                val char = when(idx) { 0 -> "A"; 1 -> "B"; else -> "C" }
                                                Button(
                                                    onClick = { simPrediction = char },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                                    modifier = Modifier.height(28.dp).clip(RoundedCornerShape(6.dp))
                                                ) {
                                                    Text("أتوقع ($value)", fontSize = 9.sp, color = Color.White)
                                                }
                                            }
                                        }
                                    }
                                }
                            } else if (simPrediction != null) {
                                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.End) {
                                    Text(
                                        text = "توقعك المسجل للمحاكاة: (${if(simPrediction=="A") "أ" else if(simPrediction=="B") "ب" else "ج"}) ✨",
                                        fontSize = 9.sp,
                                        color = Color(0xFF2E7D32),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.background(Color(0xFFE8F5E9), RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Choices Buttons (Student interaction simulation)
                            Text("👇 اختر الإجابة لتجربتها ومحاكاة الفحص الفوري:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569), modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End)
                            Spacer(modifier = Modifier.height(4.dp))

                            listOf(Pair("A", optA), Pair("B", optB), Pair("C", optC)).forEach { (char, text) ->
                                val isSelected = simSelectedAnswer == char
                                val isCorrect = char == correctChar
                                val cardColor = when {
                                    simShowResult && isCorrect -> Color(0xFFE0F2F1)
                                    simShowResult && isSelected -> Color(0xFFFCE4E4)
                                    isSelected -> Color(0xFFFFF3E0)
                                    else -> Color.White
                                }
                                val border = when {
                                    simShowResult && isCorrect -> BorderStroke(2.dp, Color(0xFF009688))
                                    simShowResult && isSelected -> BorderStroke(2.dp, Color(0xFFE53935))
                                    isSelected -> BorderStroke(2.dp, Color(0xFFFF9800))
                                    else -> BorderStroke(1.dp, Color(0xFFE2E8F0))
                                }

                                Card(
                                    onClick = {
                                        if (!simShowResult && !simIsProcessing) {
                                            simSelectedAnswer = char
                                            simIsProcessing = true
                                            // Simulate Gemini REST / local process
                                            // We don't block the user, just do a tiny 1-second delay for premium UX
                                        }
                                    },
                                    colors = CardDefaults.cardColors(containerColor = cardColor),
                                    border = border,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                                ) {
                                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (simShowResult) {
                                            if (isCorrect) Text("✅", fontSize = 12.sp)
                                            else if (isSelected) Text("❌", fontSize = 12.sp)
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF263238), textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier.size(20.dp).background(if(isSelected) Color(0xFFF4511E) else Color(0xFF90A4AE), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(if(char=="A") "أ" else if(char=="B") "ب" else "ج", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            // Processing animation
                            if (simIsProcessing) {
                                LaunchedEffect(simSelectedAnswer) {
                                    kotlinx.coroutines.delay(1200)
                                    simIsProcessing = false
                                    simShowResult = true
                                }
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color(0xFFF4511E))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("جاري فحص الاستجابة وتحديث البصمة المعرفية للـ DNA... 🧬📡", fontSize = 9.5.sp, color = Color(0xFFD84315), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // Detailed Pedagogical Analysis and platform-wide MULTI-MODULE impact
                            if (simShowResult) {
                                val resolvedCorrect = simSelectedAnswer == correctChar
                                val analysisType = if (resolvedCorrect) "إجابة صحيحة واستيعاب بيداغوجي صلب! 🎉" else if (simSubject == "math") "تسرّع حركي وقلة انتباه (ADHD / Guessing Hazard) 🛑" else "تعثر مفاهيمي بنيوي بالتاء 🛑"
                                val diagnosisText = if (resolvedCorrect) {
                                    "أحسنت! أظهر التلميذ تفكيراً ناضجاً واستجاب بالقاعدة النموذجية محيداً ثغرات التسرع الشائعة الكامنة."
                                } else if (simSubject == "math") {
                                    "تسرّع الطالب بطرح الآحاد الصغير مباشرة من الآحاد الكبير (عملية 2-7 كتبها 5) دون تفعيل استعارة العشرات. هذا يثبت وجود غفلة حركية وتخمين استباقي مشتت."
                                } else {
                                    "أخطأ التلميذ مفرداً بإلصاق التاء المربوطة باسم الوقف الثلاثي الساكن الوسط. يحتاج إلى تجذير القواعد البصرية الموضعية."
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = if (resolvedCorrect) Color(0xFFE0F2F1) else Color(0xFFFFF3F3)),
                                    border = BorderStroke(1.dp, if (resolvedCorrect) Color(0xFF80CBC4) else Color(0xFFFFCDD2))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.End) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text("التشخيص: $analysisType", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = if (resolvedCorrect) Color(0xFF00796B) else Color(0xFFD32F2F))
                                            Icon(Icons.Filled.CheckCircle, contentDescription = "Diagnosis", modifier = Modifier.size(16.dp), tint = if (resolvedCorrect) Color(0xFF00796B) else Color(0xFFD32F2F))
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(diagnosisText, fontSize = 9.5.sp, color = Color(0xFF37474F), textAlign = TextAlign.End)

                                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color.Gray.copy(alpha = 0.2f))

                                        // Platform Integration Map Header
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                                            Text("🧬 خريطة الأثر البيداغوجي المتبادل بين الوحدات:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D1006))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("🔗", fontSize = 12.sp)
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))

                                        // 4 Modules impacts display
                                        val moduleImpacts = if (resolvedCorrect) listOf(
                                            Triple("🎒 ركن الطالب البطل", "منح الطالب +15 نقطة نجاح فوراً، تراكم رصيد الهيب لـ 7 أيام، وزيادة مؤشر الـ DNA الرياضي والمعرفي.", Color(0xFFF4511E)),
                                            Triple("🛡️ مستشار الولي (البوت)", "أرسل تهنئة فورية للوالد: طفلك شيماء يتمتع بتركيز ممتاز في الطرح بالاستعارة! ننصح بدعمه بنشاط استكشافي ممتاز.", Color(0xFF0D9488)),
                                            Triple("👨‍🏫 لوحة المعلم المنسق", "تحديث فوري لنسب نجاح القسم (الضرب/التاء) لتصبح 92%، وثبات مؤشرات الانضباط والتركيز الإجمالية.", Color(0xFF7C3AED)),
                                            Triple("🇩🇿 مفتشية التربية والمدير", "تمت أرشفة النشاط الناجح وحساب المخرجات بنجاح لتوثيقها في 'سجلات المتابعة الرسمية' بصيغة PDF الممتازة المطوية.", Color(0xFF15803D))
                                        ) else if (simSubject == "math") listOf(
                                            Triple("🎒 ركن الطالب البطل", "التلميذ يحصل على فحص دقيق للغلطة، مع توليد فوري لـ 'تلميح تلويني' في بطاقات الرياضيات لتفكيك المراتب.", Color(0xFFF4511E)),
                                            Triple("🛡️ مستشار الولي (البوت)", "تمّ تزويد الوالد بنصيحة متفردة: طفلك ذكي بالبصريات لكنه يعاني من تسرّع خطوة الاستعارة. ننصح بـ 3 تمارين تفاعلية عائلية.", Color(0xFF0D9488)),
                                            Triple("👨‍🏫 لوحة المعلم المنسق", "رصد ثغرة لدى الطالب شيماء، وانخفاض مؤشر الانتباه لـ 48%. يظهر لافتة الأستاذ: 'تلميذ متسرع بالرياضيات بحاجة لدعم'.", Color(0xFF7C3AED)),
                                            Triple("🇩🇿 مفتشية التربية والمدير", "تمت تدوين المحاولة في تقرير الدعم البيداغوجي، كاشفاً بوضوح عن تحورات الصعوبات التي تم حلها مع إرفاق ورقة PDF.", Color(0xFF15803D))
                                        ) else listOf(
                                            Triple("🎒 ركن الطالب البطل", "التلميذ يحصل على تدريب مخارج الحروف، وسماع النطق Progressive Dictation لتسوية التاء المفتوحة والمربوطة.", Color(0xFFF4511E)),
                                            Triple("🛡️ مستشار الولي (البوت)", "إبلاغ الوالد بضرورة تثبيت مخارج الحروف الشفوية لتبادل التاء والهاء عبر ألعاب لغوية ترفيهية مسلية لجمهورية الجزائر.", Color(0xFF0D9488)),
                                            Triple("👨‍🏫 لوحة المعلم المنسق", "سجلت اللوحة تناقص كفاءة الإملاء لشيماء لـ 72%. يقترح بنك رفيق للأستاذ بوبكر إمداد شيماء بورقة العمل العلاجية المخصصة.", Color(0xFF7C3AED)),
                                            Triple("🇩🇿 مفتشية التربية والمدير", "تم تدوين الثغرة الإملائية بنجاح لتقدير معيار جودة المادة الإمساكية في التقرير الوطني المتكامل للمدارس.", Color(0xFF15803D))
                                        )

                                        moduleImpacts.forEach { (mTitle, mDesc, mColor) ->
                                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.Top) {
                                                Column(modifier = Modifier.weight(1f).padding(end = 6.dp), horizontalAlignment = Alignment.End) {
                                                    Text(mTitle, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = mColor)
                                                    Text(mDesc, fontSize = 8.5.sp, color = Color(0xFF546E7A), textAlign = TextAlign.End)
                                                }
                                                Box(
                                                    modifier = Modifier.size(12.dp).background(mColor.copy(alpha = 0.15f), CircleShape).padding(top = 1.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Box(modifier = Modifier.size(6.dp).background(mColor, CircleShape))
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // Restart button
                                        Button(
                                            onClick = {
                                                simPrediction = null
                                                simSelectedAnswer = null
                                                simShowResult = false
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF37474F)),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.align(Alignment.CenterHorizontally).height(32.dp)
                                        ) {
                                            Text("إعادة المحاكاة واختبار تمرين آخر 🔄", fontSize = 9.5.sp, color = Color.White)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Dive deeper CTA: commits role change live to let them inspect.
                        val primaryTargetRole = if (simSubject == "math" && simShowResult && !(simSelectedAnswer == "B")) "teacher" else "parent"
                        val matchingJourney = journeys.find { it.id == primaryTargetRole } ?: journeys[0]

                        Button(
                            onClick = {
                                // Clear sandbox and perform real switch to corresponding user account
                                isExpanded = false
                                onSwitchRole(matchingJourney.email, matchingJourney.pass)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF4511E)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "تفعيل الدخول كأستاذ/أب وفحص تأثير هذا النشاط! 🕵️‍♂️🚀",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Inspect live",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "💡 نصيحة: حل تمرين خاطئ بالرياضيات يُنشّط تحذير تسرع التلميذ في لوحة الأستاذ ويُولد استشارة منزلية فورية في لوحة الولي!",
                            fontSize = 8.sp,
                            color = Color(0xFF78909C),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
