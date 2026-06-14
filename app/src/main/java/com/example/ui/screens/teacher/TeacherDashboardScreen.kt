package com.example.ui.screens.teacher

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TeacherFeedback
import com.example.ui.SecureMessage
import com.example.ui.components.BrandFooter

@Composable
fun TeacherSpace(
    feedbacks: List<TeacherFeedback>,
    isGenerating: Boolean,
    generatedWorksheet: String?,
    onGenerateWorksheet: (String) -> Unit,
    onPushCustomTask: (subject: String, title: String, question: String, A: String, B: String, C: String, correct: String, hint: String) -> Unit,
    onImportStudentsCsv: (String) -> Unit,
    secureMessages: List<SecureMessage>,
    onSendSecureMessage: (String, String, String, Boolean, Boolean) -> Unit
) {
    // Instant Cloud Task Creation Fields
    var taskTitle by remember { mutableStateOf("") }
    var taskQues by remember { mutableStateOf("") }
    var taskA by remember { mutableStateOf("") }
    var taskB by remember { mutableStateOf("") }
    var taskC by remember { mutableStateOf("") }
    var taskCorrect by remember { mutableStateOf("أ") } // "أ", "ب", "ج"
    var taskHint by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf("الرياضيات") } // "الرياضيات", "اللغة العربية"

    Column(modifier = Modifier.fillMaxWidth()) {
        // Algerian official national primary curriculum alignments map (Fractions & Tri-semester competencies)
        AlgerianCurriculumPanel(modifier = Modifier.padding(bottom = 16.dp))

        // ** Asynchronous Secure Messenger Card for Teachers **
        TeacherSecureMessagingCard(
            secureMessages = secureMessages,
            onSendSecureMessage = onSendSecureMessage,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFFEE7E0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "☁️ إرسال تمرين بيداغوجي سحابي فوري (Enseignant au bureau) •",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2D1006),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )
                Text(
                    text = "سيقوم المعلم في مكتبه بإرسال هذا التمرين وسينتقل فورًا إلى جهاز التلميذ رفيق في حاسوبه أو هاتفه بالمنزل عبر المزامنة السحابية:",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    textAlign = TextAlign.End
                )

                // Subject Select Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = selectedSubject == "اللغة العربية",
                        onClick = { selectedSubject = "اللغة العربية" },
                        label = { Text("اللغة العربية 📚", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFF4511E),
                            selectedLabelColor = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = selectedSubject == "الرياضيات",
                        onClick = { selectedSubject = "الرياضيات" },
                        label = { Text("الرياضيات 🔢", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFF4511E),
                            selectedLabelColor = Color.White
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = taskTitle,
                    onValueChange = { taskTitle = it },
                    label = { Text("عنوان التمرين البيداغوجي المستعجل") },
                    textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.End),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFF4511E),
                        focusedLabelColor = Color(0xFFF4511E)
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = taskQues,
                    onValueChange = { taskQues = it },
                    label = { Text("صياغة السؤال بدقة") },
                    textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.End),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFF4511E),
                        focusedLabelColor = Color(0xFFF4511E)
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = taskC,
                        onValueChange = { taskC = it },
                        label = { Text("الخيار (ج)") },
                        textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.End),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFF4511E),
                            focusedLabelColor = Color(0xFFF4511E)
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = taskB,
                        onValueChange = { taskB = it },
                        label = { Text("الخيار (ب)") },
                        textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.End),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFF4511E),
                            focusedLabelColor = Color(0xFFF4511E)
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = taskA,
                        onValueChange = { taskA = it },
                        label = { Text("الخيار (أ)") },
                        textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.End),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFF4511E),
                            focusedLabelColor = Color(0xFFF4511E)
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = taskCorrect == "أ",
                            onClick = { taskCorrect = "أ" },
                            label = { Text("أ") }
                        )
                        FilterChip(
                            selected = taskCorrect == "ب",
                            onClick = { taskCorrect = "ب" },
                            label = { Text("ب") }
                        )
                        FilterChip(
                            selected = taskCorrect == "ج",
                            onClick = { taskCorrect = "ج" },
                            label = { Text("ج") }
                        )
                    }

                    Text("الخيار الصحيح البيداغوجي:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = taskHint,
                    onValueChange = { taskHint = it },
                    label = { Text("التلميح والمرافقة الذهبية للتلميذ عند الخطأ") },
                    textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.End),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFF4511E),
                        focusedLabelColor = Color(0xFFF4511E)
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (taskTitle.isNotEmpty() && taskQues.isNotEmpty()) {
                            onPushCustomTask(
                                selectedSubject,
                                taskTitle,
                                taskQues,
                                taskA,
                                taskB,
                                taskC,
                                taskCorrect,
                                taskHint
                            )
                            // Clear form
                            taskTitle = ""
                            taskQues = ""
                            taskA = ""
                            taskB = ""
                            taskC = ""
                            taskHint = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF4511E)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    enabled = (taskTitle.isNotEmpty() && taskQues.isNotEmpty())
                ) {
                    Text("إرسال بيداغوجي سحابي فوري ☁️🚀", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Class KPI summary — average, at-risk count, top performers
        ClassStatsSummaryCard(
            feedbacks = feedbacks,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // CSV importer & Time-Performance Coordinates Chart scatter canvas
        ClassOverviewCard(
            feedbacks = feedbacks,
            onImportStudentsCsv = onImportStudentsCsv,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Text(
            text = "متابعة أداء قسم الرّابع الابتدائي (ب):",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF475569),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            textAlign = TextAlign.End
        )

        // Class feedback cards showing pedagogical risk
        feedbacks.forEach { feedback ->
            StudentRiskAlertCard(feedback = feedback)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // AI worksheet builder with modern form and orange accents
        RemediationSheetCard(
            feedbacks = feedbacks,
            isGenerating = isGenerating,
            generatedWorksheet = generatedWorksheet,
            onGenerateWorksheet = onGenerateWorksheet,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        BrandFooter()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherSecureMessagingCard(
    secureMessages: List<SecureMessage>,
    onSendSecureMessage: (String, String, String, Boolean, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var chatText by remember { mutableStateOf("") }
    val teacherName = "الأستاذة مريم (معلمة الطور)"

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)), // Light eye-friendly green
        border = BorderStroke(1.dp, Color(0xFFDCFCE7)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFDCFCE7), RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "قسم بيداغوجي آمن 💼🔒",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF16A34A)
                    )
                }

                Text(
                    text = "💬 التواصل والربط البيداغوجي مع الأولياء الأجزاء:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF14532D)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "قنوات مشفّرة للتنسيق المباشر والآمن مع عائلات وأمهات وآباء التلاميذ لدعم مخرجات الاستخلاص وبدون مشاركة أي معطيات خاصة أو أرقام هواتف شخصية:",
                fontSize = 11.sp,
                color = Color(0xFF3F6212),
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(11.dp))

            // Recent Messages Box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (secureMessages.isEmpty()) {
                    Text(
                        text = "لا توجد رسائل سابقة. أرسل الآن تشجيعاً أو تبصرة لولي أمر التلميذ(ة).",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        textAlign = TextAlign.Center
                    )
                } else {
                    secureMessages.forEach { msg ->
                        val isParent = msg.senderRole == "parent"
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (isParent) Alignment.Start else Alignment.End
                        ) {
                            Text(
                                text = if (isParent) "${msg.senderName} (ولي أمر)" else msg.senderName,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isParent) Color(0xFF0F172A) else Color(0xFF16A34A)
                            )
                            Spacer(modifier = Modifier.height(2.dp))

                            val bubbleColor = when {
                                isParent -> Color(0xFFF1F5F9)
                                msg.isAlert -> Color(0xFFFEF2F2)
                                msg.isCongratulations -> Color(0xFFECFDF5)
                                else -> Color(0xFFF0FDF4)
                            }
                            val textBorderColor = when {
                                isParent -> Color(0xFFE2E8F0)
                                msg.isAlert -> Color(0xFFFEE2E2)
                                msg.isCongratulations -> Color(0xFFD1FAE5)
                                else -> Color(0xFFDCFCE7)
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

            // Quick Hot Teacher Triggers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Quick congrats
                Button(
                    onClick = {
                        onSendSecureMessage(
                            "لقد أتمت الابنة شيماء تمارين الجمع الرائعة اليوم في القسم وصححت التشتت الحسابي ممتاز جداً! 🌟",
                            "teacher",
                            teacherName,
                            false,
                            true
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDCFCE7), contentColor = Color(0xFF15803D)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text("🌟 إرسال تهنئة فورية", fontSize = 9.sp)
                }

                // Quick alert
                Button(
                    onClick = {
                        onSendSecureMessage(
                            "تنبيه بيداغوجي: لاحظت ثغرة في كتابة التاء في الإملاء الصفي لشيماء. يرجى تحميل ورقة الدعم المخصصة للتاء من لوحتكم المنزلية ومراجعتها سوياً.",
                            "teacher",
                            teacherName,
                            true,
                            false
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE2E2), contentColor = Color(0xFFB91C1C)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text("⚠️ تنبيه معالجة للبيت", fontSize = 9.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Main messaging composer row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = {
                        if (chatText.trim().isNotEmpty()) {
                            onSendSecureMessage(chatText, "teacher", teacherName, false, false)
                            chatText = ""
                        }
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFF16A34A), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send Message",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }

                OutlinedTextField(
                    value = chatText,
                    onValueChange = { chatText = it },
                    placeholder = {
                        Text(
                            text = "اكتب رسالة توجيهية لولي أمر التلميذ...",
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
                        focusedBorderColor = Color(0xFF16A34A),
                        focusedLabelColor = Color(0xFF16A34A)
                    ),
                    singleLine = true
                )
            }
        }
    }
}

