package com.example.ui.screens.student

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LearningTask

@Composable
fun ErrorAnalysisCard(
    task: LearningTask,
    modifier: Modifier = Modifier
) {
    val isCorrectResult = task.studentSelectedOption == task.correctOption
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isCorrectResult) Color(0xFFE0F2F1) else Color(0xFFF3E8FF)
        ),
        border = BorderStroke(
            1.dp,
            if (isCorrectResult) Color(0xFF80CBC4) else Color(0xFFD8B4FE)
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { com.example.ui.components.RafiqTtsManager.speak(task.errorExplanation ?: "") },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Text("🔊", fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isCorrectResult) "أصبت! فحص الأداء 🌟" else "فحص بيداغوجي ذكي: ${task.errorType} 🧠",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isCorrectResult) Color(0xFF004D40) else Color(0xFF6B21A8)
                    )
                }
                Icon(
                    imageVector = if (isCorrectResult) Icons.Default.Check else Icons.Default.Warning,
                    contentDescription = "تحليل الأخطاء",
                    tint = if (isCorrectResult) Color(0xFF00796B) else Color(0xFF7C3AED),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (isCorrectResult) {
                // Correct answer: simple congratulation text
                Text(
                    text = task.errorExplanation ?: "",
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = Color(0xFF004D40),
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                // Wrong answer: split explanation into labelled pedagogical sections
                val raw = task.errorExplanation ?: ""
                val sections = raw.split("\n\n").filter { it.isNotBlank() }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sections.forEachIndexed { index, section ->
                        val isTeacher = section.trimStart().startsWith("💡")
                        val isParent = section.trimStart().startsWith("👨‍👩‍👧")

                        val (bg, border, labelColor, label) = when {
                            isTeacher -> Quadruple(
                                Color(0xFFEFF6FF), Color(0xFFBFDBFE),
                                Color(0xFF1D4ED8), "نصيحة للأستاذة"
                            )
                            isParent -> Quadruple(
                                Color(0xFFFFF7ED), Color(0xFFFED7AA),
                                Color(0xFFC2410C), "نصيحة للولي"
                            )
                            else -> Quadruple(
                                Color(0xFFFAF5FF), Color(0xFFE9D5FF),
                                Color(0xFF6B21A8), "تشخيص التعثّر"
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(bg, RoundedCornerShape(12.dp))
                                .border(1.dp, border, RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = label,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = labelColor,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.End
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = section.trim(),
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    color = Color(0xFF334155),
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // Motivational push
                    Text(
                        text = "🌱 كل خطأ هو درس — ستُتقن هذا المفهوم بالتكرار الذكي!",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF7C3AED),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
