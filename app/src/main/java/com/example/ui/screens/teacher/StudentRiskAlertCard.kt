package com.example.ui.screens.teacher

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TeacherFeedback

@Composable
fun StudentRiskAlertCard(
    feedback: TeacherFeedback,
    modifier: Modifier = Modifier
) {
    val scoreColor = when {
        feedback.averageScore >= 85 -> Color(0xFF059669)
        feedback.averageScore >= 75 -> Color(0xFF0D9488)
        feedback.averageScore >= 60 -> Color(0xFFD97706)
        else -> Color(0xFFDC2626)
    }
    val alertBg = when (feedback.alertLevel) {
        "high" -> Color(0xFFFEF2F2)
        "medium" -> Color(0xFFFFFBEB)
        else -> Color(0xFFF0FDF4)
    }
    val alertBorder = when (feedback.alertLevel) {
        "high" -> Color(0xFFFECACA)
        "medium" -> Color(0xFFFDE68A)
        else -> Color(0xFFBBF7D0)
    }
    val alertLabel = when {
        feedback.concentrationTroubleDetected -> "تشتت / تسرّع ⚡🚨"
        feedback.alertLevel == "high" -> "خطر بيداغوجي 🚨"
        feedback.alertLevel == "medium" -> "يحتاج متابعة 🟡"
        else -> "أداء جيد ✨"
    }
    val alertLabelColor = when (feedback.alertLevel) {
        "high" -> Color(0xFFB91C1C)
        "medium" -> Color(0xFF92400E)
        else -> Color(0xFF065F46)
    }
    val speedEmoji = when {
        feedback.solveTimeSeconds < 10 -> "⚡ سريع جداً (${feedback.solveTimeSeconds}ث)"
        feedback.solveTimeSeconds < 20 -> "✅ وتيرة طبيعية (${feedback.solveTimeSeconds}ث)"
        else -> "🐢 متمهّل (${feedback.solveTimeSeconds}ث)"
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, alertBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            // Top row: name + alert badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(alertBg, RoundedCornerShape(10.dp))
                        .border(1.dp, alertBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = alertLabel,
                        fontSize = 10.sp,
                        color = alertLabelColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = speedEmoji,
                        fontSize = 10.sp,
                        color = if (feedback.solveTimeSeconds < 10) Color(0xFFDC2626) else Color(0xFF64748B)
                    )
                    Text(
                        text = feedback.studentName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Score bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${feedback.averageScore}%",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = scoreColor
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFFF1F5F9))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(feedback.averageScore / 100f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(3.dp))
                            .background(scoreColor)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = Color(0xFFF1F5F9))
            Spacer(modifier = Modifier.height(8.dp))

            // Misconception
            Text(
                text = "⚠️ الثغرة: ${feedback.commonMisconception}",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFD84315),
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "💡 العلاج: ${feedback.suggestedExercise}",
                fontSize = 11.sp,
                color = Color(0xFF1565C0),
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
