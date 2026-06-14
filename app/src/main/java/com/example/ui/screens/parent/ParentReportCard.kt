package com.example.ui.screens.parent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.testTag
import com.example.data.StudentProfile
import com.example.ui.PdfReportGenerator

@Composable
fun ParentReportCard(
    profile: StudentProfile,
    advice: String?,
    adviceLoading: Boolean,
    isPremium: Boolean,
    onLoadLiveAdvice: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPremium) Color(0xFFE0F2F1) else Color(0xFFFAF7F2)
        ),
        border = BorderStroke(1.dp, if (isPremium) Color(0xFFB2DFDB) else Color(0xFFE6D6C3)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isPremium) {
                    Surface(
                        color = Color(0xFFFFC107),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            "⭐️ بريميوم مفعّل",
                            color = Color(0xFF5D4037),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Surface(
                        color = Color(0xFF795548),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            "🔒 رفيق بريميوم (800 دج)",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "المستشار التربوي البيداغوجي المتكامل 🧠🏫",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isPremium) Color(0xFF004D40) else Color(0xFF5D4037)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "AI advice",
                        tint = if (isPremium) Color(0xFF004D40) else Color(0xFF5D4037),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (isPremium) {
                // Premium state: advice generator is fully unlocked!
                if (adviceLoading) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color(0xFF009688))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "جاري استخلاص النصائح الذكية الحية...",
                            fontSize = 11.sp,
                            color = Color(0xFF004D40),
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else if (advice != null) {
                    Text(
                        text = advice,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = "اضغط على الزر بالأسفل لتوليد الاستشارة البيداغوجية الحية وتحليل البصمة الجينية لرفيقك!",
                        fontSize = 12.sp,
                        color = Color(0xFF475569),
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onLoadLiveAdvice,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF009688)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Text(
                        text = "توليد استشارة تربوية بيداغوجية حيّة ✨",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                val context = LocalContext.current
                Button(
                    onClick = {
                        val file = PdfReportGenerator.generateParentWeeklyReport(
                            context = context,
                            profile = profile,
                            advice = advice
                        )
                        PdfReportGenerator.sharePdf(context, file, "تحميل ومشاركة تقرير الولي الأسبوعي")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF4511E)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("export_parent_pdf_button")
                ) {
                    Text(
                        text = "تصدير ومشاركة التقرير الأسبوعي الشامل PDF 📄📥",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            } else {
                Text(
                    text = "تفقد خريطة الـ LearningDNA الاستشارية لطفلك بصفة حية وعبر المتابعة المستمرة! اختر باقة أولياء الأمور لتلقي تقارير بيداغوجية فريدة وتطوير مهارات التلميذ التربوية.",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
