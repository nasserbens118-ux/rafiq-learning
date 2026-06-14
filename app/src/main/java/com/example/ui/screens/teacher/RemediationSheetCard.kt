package com.example.ui.screens.teacher

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.testTag
import com.example.data.TeacherFeedback

@Composable
fun RemediationSheetCard(
    feedbacks: List<TeacherFeedback>,
    isGenerating: Boolean,
    generatedWorksheet: String?,
    onGenerateWorksheet: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var conceptText by remember { mutableStateOf("جمع وطرح الكسور المتشابهة") }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "مساعد التخطيط وبناء أوراق العمل البيداغوجية 📝🏫:",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
            Text(
                text = "أنشئ ورقة عمل معالجة دقيقة للمفهوم الذي يعاني تلميذك من صعوبة فيه:",
                fontSize = 11.sp,
                color = Color(0xFF64748B),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                textAlign = TextAlign.End
            )

            OutlinedTextField(
                value = conceptText,
                onValueChange = { conceptText = it },
                label = { Text("المفهوم البيداغوجي المستهدَف") },
                textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.End, fontWeight = FontWeight.Bold),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFF4511E),
                    unfocusedBorderColor = Color(0xFFE2E8F0),
                    focusedLabelColor = Color(0xFFF4511E)
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = { onGenerateWorksheet(conceptText) },
                enabled = conceptText.isNotEmpty() && !isGenerating,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF4511E)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(44.dp)
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("جاري بناء ورقة العمل المعقدة...", color = Color.White, fontWeight = FontWeight.Bold)
                } else {
                    Text("توليد ورقة معالجة مفصّلة 🚀", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // Render generated worksheet output
            if (!generatedWorksheet.isNullOrEmpty() && !isGenerating) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFCF8F7), RoundedCornerShape(16.dp)) // warm creme
                        .border(1.dp, Color(0xFFFEE7E0), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val context = LocalContext.current
                            Button(
                                onClick = {
                                    val file = com.example.ui.PdfReportGenerator.generateTeacherRemediationReport(
                                        context = context,
                                        feedbacks = feedbacks,
                                        concept = conceptText,
                                        planText = generatedWorksheet
                                    )
                                    com.example.ui.PdfReportGenerator.sharePdf(context, file, "تحميل ومشاركة تقرير العلاج البيداغوجي والأنشطة")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF009688)), // Teal accent
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                modifier = Modifier.height(34.dp).testTag("export_teacher_pdf_button")
                            ) {
                                Text("تصدير ومشاركة خطة العلاج PDF 📄📤", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            Text("ورقة عمل جاهزة للإسقاط:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D1006))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = generatedWorksheet,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = Color(0xFF334155),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
