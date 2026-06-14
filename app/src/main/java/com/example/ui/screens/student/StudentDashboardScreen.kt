package com.example.ui.screens.student

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LearningTask
import com.example.data.StudentProfile
import com.example.ui.components.BrandFooter
import com.example.ui.components.RafiqTtsManager

@Composable
fun StudentSpace(
    profile: StudentProfile,
    tasksList: List<LearningTask>,
    selectedTask: LearningTask?,
    predictiveChoice: String?,
    isDiagnosing: Boolean,
    onSubjectSelected: (String) -> Unit,
    onTaskSelected: (LearningTask) -> Unit,
    onPredict: (String) -> Unit,
    onAnswer: (String) -> Unit,
    onAddPoints: (Int) -> Unit = {}
) {
    // Read question aloud in Arabic whenever a new task is selected
    LaunchedEffect(selectedTask?.id) {
        val task = selectedTask ?: return@LaunchedEffect
        RafiqTtsManager.speak("${task.title}. ${task.questionText}")
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Welcoming & Streaks card - Vibrant Peach with white glass-like badge overlay
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp), // extra round
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFDECE7)),
            border = BorderStroke(1.dp, Color(0xFFFEE7E0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(Color.White, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "⭐", fontSize = 26.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "مرحباً يا ${profile.name}! 👋",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2D1006)
                        )
                        Text(
                            text = "الرصيد: ${profile.score} نقطة | المستوى ${profile.level}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF704335)
                        )
                    }
                }

                // Flame streak list styled neatly with white translucent glass border
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.6f), shape = RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFFFC5B3), shape = RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Streak",
                        tint = Color(0xFFF4511E),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "لهيب ${profile.streak} أيام",
                        color = Color(0xFF2D1006),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Multilingual simultaneous learning & Lino mascot customization
        MultilingualWordsPanel(
            profile = profile,
            onAddPoints = onAddPoints
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Subject Selection Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "اختر المادة لليوم 🚀:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF475569),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Arabic subject with vibrant mint theme (Teal)
                    Button(
                        onClick = { onSubjectSelected("اللغة العربية") },
                        modifier = Modifier.weight(1f).height(44.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (profile.activeSubject == "اللغة العربية") Color(0xFFE0F2F1) else Color.White,
                            contentColor = if (profile.activeSubject == "اللغة العربية") Color(0xFF004D40) else Color(0xFF475569)
                        ),
                        border = BorderStroke(
                            width = if (profile.activeSubject == "اللغة العربية") 2.dp else 1.dp,
                            color = if (profile.activeSubject == "اللغة العربية") Color(0xFF009688) else Color(0xFFE2E8F0)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("اللغة العربية 📖", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    // Mathematics subject with blue theme
                    Button(
                        onClick = { onSubjectSelected("الرياضيات") },
                        modifier = Modifier.weight(1f).height(44.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (profile.activeSubject == "الرياضيات") Color(0xFFE3F2FD) else Color.White,
                            contentColor = if (profile.activeSubject == "الرياضيات") Color(0xFF0D47A1) else Color(0xFF475569)
                        ),
                        border = BorderStroke(
                            width = if (profile.activeSubject == "الرياضيات") 2.dp else 1.dp,
                            color = if (profile.activeSubject == "الرياضيات") Color(0xFF2196F3) else Color(0xFFE2E8F0)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("الرياضيات 🔢", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Task Stream / Queue list
        Text(
            text = "مسار التعلم اليومي ومحطات التشخيص:",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF475569),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            textAlign = TextAlign.End
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tasksList.forEachIndexed { index, task ->
                val taskNum = index + 1
                DailyTaskCard(
                    task = task,
                    taskNum = taskNum,
                    isSelected = selectedTask?.id == task.id,
                    onClick = { onTaskSelected(task) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Selected Task Quiz Area
        if (selectedTask != null) {
            LearningActivityCard(
                task = selectedTask,
                predictiveChoice = predictiveChoice,
                isDiagnosing = isDiagnosing,
                onPredict = onPredict,
                onAnswer = onAnswer
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Adaptive dictation progressive board displayed for active Arabic subject
        if (profile.activeSubject == "اللغة العربية") {
            ProgressiveDictationPanel(modifier = Modifier.padding(bottom = 16.dp))
        }

        BrandFooter()
    }
}
