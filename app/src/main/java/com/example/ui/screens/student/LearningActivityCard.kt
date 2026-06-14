package com.example.ui.screens.student

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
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
fun PredictionChip(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800), contentColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
        modifier = Modifier.height(34.dp)
    ) {
        Text("أتوقع ($text)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ChoiceCard(
    optionId: String,
    text: String,
    isSelected: Boolean,
    isCorrect: Boolean,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    val containerColor = when {
        isCompleted && isCorrect -> Color(0xFFE0F2F1) // Teal for correct if finished
        isCompleted && isSelected -> Color(0xFFFCE4E4) // Light Pink/red for incorrect choice
        isSelected -> Color(0xFFFDECE7)               // Vibrant orange peach selected coloring
        else -> Color.White
    }

    val borderStroke = when {
        isCompleted && isCorrect -> BorderStroke(2.dp, Color(0xFF009688))
        isCompleted && isSelected -> BorderStroke(2.dp, Color(0xFFE53935))
        isSelected -> BorderStroke(2.dp, Color(0xFFF4511E))
        else -> BorderStroke(1.dp, Color(0xFFE2E8F0))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isCompleted) { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = borderStroke
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .background(
                        color = when {
                            isCompleted && isCorrect -> Color(0xFF009688)
                            isCompleted && isSelected -> Color(0xFFE53935)
                            isSelected -> Color(0xFFF4511E)
                            else -> Color(0xFF94A3B8)
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = optionId,
                    fontSize = 12.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = text,
                fontSize = 14.sp,
                color = Color(0xFF0F172A),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f).padding(end = 12.dp)
            )
        }
    }
}

@Composable
fun LearningActivityCard(
    task: LearningTask,
    predictiveChoice: String?,
    isDiagnosing: Boolean,
    onPredict: (String) -> Unit,
    onAnswer: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Badge: Diagnostic vs Standard Task
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "تلميح بيداغوجي",
                        tint = Color(0xFFF4511E),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "تلميح: ${task.hint}",
                        fontSize = 11.sp,
                        color = Color(0xFFF4511E),
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .background(
                            if (task.isDiagnostic) Color(0xFFFFFDE7) else Color(0xFFE3F2FD),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (task.isDiagnostic) "اختبار تشخيصي" else "بطاقة تعلم يومي",
                        fontSize = 10.sp,
                        color = if (task.isDiagnostic) Color(0xFFD84315) else Color(0xFF1565C0),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                // High Definition Text-To-Speech (TTS) icon button for young pupils accessibility
                Button(
                    onClick = { com.example.ui.components.RafiqTtsManager.speak(task.questionText) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFDECE7),
                        contentColor = Color(0xFFF4511E)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("🔊 اسمع", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = task.questionText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
            }

            // 1. Prediction step: "ماذا تتوقع؟" prompt if not responded
            if (predictiveChoice == null && !task.isCompleted) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDE7)), // Beautiful Soft Yellow Warm Box
                    border = BorderStroke(1.dp, Color(0xFFFFF176)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "بصمة التوقع الذكي 🔮 (ماذا تتوقع؟):",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = "قبل محاولة حله، هل تتوقع الإجابة الصحيحة هي الخيار أ، ب أم ج؟ (مهم جداً لقياس الثقة المعرفية)",
                            fontSize = 11.sp,
                            color = Color(0xFF5C5C5C),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.End
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PredictionChip("أ", onClick = { onPredict("A") })
                            PredictionChip("ب", onClick = { onPredict("B") })
                            PredictionChip("ج", onClick = { onPredict("C") })
                        }
                    }
                }
            } else if (predictiveChoice != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "توقعك المسجل: ($predictiveChoice) ✨",
                        fontSize = 11.sp,
                        color = Color(0xFFFF6F00),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .background(Color(0xFFFFF8E1), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // 2. Choices list
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChoiceCard(
                    optionId = "A",
                    text = task.optionA,
                    isSelected = task.studentSelectedOption == "A",
                    isCorrect = task.correctOption == "A",
                    isCompleted = task.isCompleted,
                    onClick = { onAnswer("A") }
                )
                ChoiceCard(
                    optionId = "B",
                    text = task.optionB,
                    isSelected = task.studentSelectedOption == "B",
                    isCorrect = task.correctOption == "B",
                    isCompleted = task.isCompleted,
                    onClick = { onAnswer("B") }
                )
                ChoiceCard(
                    optionId = "C",
                    text = task.optionC,
                    isSelected = task.studentSelectedOption == "C",
                    isCorrect = task.correctOption == "C",
                    isCompleted = task.isCompleted,
                    onClick = { onAnswer("C") }
                )
            }

            // Loader during Gemini Diagnosis
            if (isDiagnosing) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color(0xFFF4511E))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "جاري الفحص البيداغوجي المطور وتحديث بصمة الـ DNA...",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF475569)
                        )
                    }
                }
            }

            // 3. Diagnosis and explanation console
            if (task.isCompleted && task.errorExplanation != null && !isDiagnosing) {
                Spacer(modifier = Modifier.height(16.dp))
                ErrorAnalysisCard(task = task)
            }
        }
    }
}
