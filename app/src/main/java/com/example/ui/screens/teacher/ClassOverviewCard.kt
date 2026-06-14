package com.example.ui.screens.teacher

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TeacherFeedback

@Composable
fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
        Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
    }
}

@Composable
fun TimePerformanceChart(
    feedbacks: List<TeacherFeedback>,
    modifier: Modifier = Modifier
) {
    var selectedFeedback by remember { mutableStateOf<TeacherFeedback?>(null) }
    
    LaunchedEffect(feedbacks) {
        if (selectedFeedback == null && feedbacks.isNotEmpty()) {
            selectedFeedback = feedbacks.find { it.concentrationTroubleDetected } ?: feedbacks.first()
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFCFDFD)),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "📊 إحداثيات (الزمن - الأداء): الكشف الآلي عن اضطرابات التركيز والتسرّع 🎯",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
            Text(
                text = "تقوم الخوارزمية البيداغوجية بتحليل سرعة حل الأسئلة لتحديد حالات الشرود الذهني أو التخمين العشوائي (حل فائق السرعة مع تدني الأداء):",
                fontSize = 11.sp,
                color = Color(0xFF64748B),
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                textAlign = TextAlign.End
            )

            // Canvas coordinate grid representation
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    repeat(5) {
                        HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    repeat(6) {
                        Box(modifier = Modifier.fillMaxHeight().width(1.dp).background(Color(0xFFF1F5F9)))
                    }
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(feedbacks) {
                            detectTapGestures { offset ->
                                val width = size.width
                                val height = size.height
                                
                                var closestF: TeacherFeedback? = null
                                var minDistance = Float.MAX_VALUE
                                
                                for (f in feedbacks) {
                                    val xRatio = f.solveTimeSeconds.coerceIn(0, 60).toFloat() / 60f
                                    val px = xRatio * width
                                    
                                    val yRatio = f.averageScore.coerceIn(0, 100).toFloat() / 100f
                                    val py = (1f - yRatio) * height
                                    
                                    val dx = offset.x - px
                                    val dy = offset.y - py
                                    val dist = dx * dx + dy * dy
                                    
                                    if (dist < minDistance && dist < 2500f) {
                                        minDistance = dist
                                        closestF = f
                                    }
                                }
                                if (closestF != null) {
                                    selectedFeedback = closestF
                                }
                            }
                        }
                ) {
                    val width = size.width
                    val height = size.height

                    for (f in feedbacks) {
                        val xRatio = f.solveTimeSeconds.coerceIn(0, 60).toFloat() / 60f
                        val px = xRatio * width
                        
                        val yRatio = f.averageScore.coerceIn(0, 100).toFloat() / 100f
                        val py = (1f - yRatio) * height

                        val ptColor = when {
                            f.concentrationTroubleDetected -> Color(0xFFEF4444)
                            f.averageScore >= 80 -> Color(0xFF10B981)
                            else -> Color(0xFFF59E0B)
                        }

                        if (selectedFeedback?.studentName == f.studentName) {
                            drawCircle(
                                color = ptColor.copy(alpha = 0.25f),
                                radius = 20f,
                                center = Offset(px, py)
                            )
                            drawCircle(
                                color = ptColor,
                                radius = 10f,
                                center = Offset(px, py),
                                style = Stroke(width = 4f)
                            )
                        }

                        drawCircle(
                            color = ptColor,
                            radius = 7f,
                            center = Offset(px, py)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⏱️ السرعة (اليسار سريع • اليمين متمهل)",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LegendItem("تشتت/تسرّع غير متزن 🚨", Color(0xFFEF4444))
                    LegendItem("صعوبة بيداغوجية متمهلة 🧠", Color(0xFFF59E0B))
                    LegendItem("تركيز متكامل 🌟", Color(0xFF10B981))
                }
            }

            selectedFeedback?.let { sf ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = if (sf.concentrationTroubleDetected) Color(0xFFFFEBEE) else Color(0xFFE0F2F1),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = if (sf.concentrationTroubleDetected) "تشتت الانتباه ملحوظ ⚠️" else "تحكم بؤري مستقر 🎯",
                                    fontSize = 10.sp,
                                    color = if (sf.concentrationTroubleDetected) Color(0xFFC62828) else Color(0xFF004D40),
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                text = "الملف الشخصي: ${sf.studentName}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "درجة الإتقان: ${sf.averageScore}%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF475569)
                            )
                            Text(
                                text = "متوسط زمن حل السؤال: ${sf.solveTimeSeconds} ثانية",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF475569)
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFE2E8F0))

                        Text(
                            text = "💡 الملاحظة البيداغوجية: ${sf.commonMisconception}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD84315),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "🧪 بروتوكول المعالجة الرقمي: ${sf.suggestedExercise}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0288D1),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ClassOverviewCard(
    feedbacks: List<TeacherFeedback>,
    onImportStudentsCsv: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCsvImporter by remember { mutableStateOf(false) }
    var csvPasteText by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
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
                    Button(
                        onClick = { showCsvImporter = !showCsvImporter },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text(if (showCsvImporter) "إغلاق الاستيراد ❌" else "استيراد قائمة إكسل/CSV 📥", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "📋 إدارة التلاميذ واستيراد الملفات سحابياً",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                }

                if (showCsvImporter) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "قم بنسخ خلايا التلاميذ من ورقة Excel أو ملف CSV والصقها أدناه بنفس الترتيب التخطيطي:",
                        fontSize = 11.sp,
                        color = Color(0xFF475569),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                    Text(
                        text = "التنسيق: الاسم، نسبة التحكم، الثغرة، العلاج الرقمي، زمن الحل (بالثواني)",
                        fontSize = 10.sp,
                        color = Color(0xFFF4511E),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        textAlign = TextAlign.End
                    )

                    OutlinedTextField(
                        value = csvPasteText,
                        onValueChange = { csvPasteText = it },
                        placeholder = { 
                            Text(
                                "مثال:\nسحر بوزيد, 78, الطرح بالاستعارة, تفكيك الأعداد, 25\nأحمد زروقي, 40, تسرع مفرط, بطاقات متمهلة, 8",
                                fontSize = 11.sp,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            ) 
                        },
                        textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.End),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFF4511E),
                            focusedLabelColor = Color(0xFFF4511E)
                        ),
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                csvPasteText = """
                                زكريا حساني, 95, تمييز الاسم والفعل, بطاقات التطبيق العملي, 20
                                ملاك بليل, 45, تشتت انتباه مفرط وتخمين, تمارين تثبيت الانتباه, 9
                                يونس معلي, 72, طرح الأعداد المركبة, ورقة عمل الجمع المتوازي, 32
                                """.trimIndent()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFECEFF1), contentColor = Color(0xFF37474F)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                            Text("أدخل نموذج تجريبي 📝", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                if (csvPasteText.isNotEmpty()) {
                                    onImportStudentsCsv(csvPasteText)
                                    csvPasteText = ""
                                    showCsvImporter = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1.5f).height(38.dp),
                            enabled = csvPasteText.isNotEmpty()
                        ) {
                            Text("رفع ومزامنة سحابية فورية ☁️🚀", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Scatter plot coordinate canvas
        TimePerformanceChart(feedbacks = feedbacks, modifier = Modifier.padding(bottom = 16.dp))
    }
}
