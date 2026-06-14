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
fun ClassStatsSummaryCard(
    feedbacks: List<TeacherFeedback>,
    modifier: Modifier = Modifier
) {
    if (feedbacks.isEmpty()) return

    val avg = feedbacks.map { it.averageScore }.average().toInt()
    val atRisk = feedbacks.count { it.alertLevel == "high" }
    val mediumAlert = feedbacks.count { it.alertLevel == "medium" }
    val topPerformers = feedbacks.count { it.averageScore >= 85 }
    val concentrationCases = feedbacks.count { it.concentrationTroubleDetected }
    val total = feedbacks.size

    val avgColor = when {
        avg >= 80 -> Color(0xFF0D9488)
        avg >= 65 -> Color(0xFFF59E0B)
        else -> Color(0xFFEF4444)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                        .background(Color(0xFFFFF7ED), RoundedCornerShape(10.dp))
                        .border(1.dp, Color(0xFFFED7AA), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "الرابعة ابتدائي • فوج ب • $total تلميذ",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFEA580C)
                    )
                }
                Text(
                    text = "📊 إحصائيات الفصل الدراسي",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // KPI row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatKpi(
                    label = "المتوسط العام",
                    value = "$avg%",
                    color = avgColor,
                    bgColor = avgColor.copy(alpha = 0.08f),
                    modifier = Modifier.weight(1f)
                )
                StatKpi(
                    label = "خطر عالٍ 🚨",
                    value = "$atRisk",
                    color = Color(0xFFDC2626),
                    bgColor = Color(0xFFFEF2F2),
                    modifier = Modifier.weight(1f)
                )
                StatKpi(
                    label = "متابعة 🟡",
                    value = "$mediumAlert",
                    color = Color(0xFFD97706),
                    bgColor = Color(0xFFFFFBEB),
                    modifier = Modifier.weight(1f)
                )
                StatKpi(
                    label = "متميزون ⭐",
                    value = "$topPerformers",
                    color = Color(0xFF059669),
                    bgColor = Color(0xFFECFDF5),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Progress bar
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("0%", fontSize = 9.sp, color = Color(0xFF94A3B8))
                    Text("المتوسط: $avg%", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = avgColor)
                    Text("100%", fontSize = 9.sp, color = Color(0xFF94A3B8))
                }
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFF1F5F9))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(avg / 100f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(avgColor)
                    )
                }
            }

            if (concentrationCases > 0) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFF1F2), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFFECACA), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("⚠️", fontSize = 14.sp)
                    Text(
                        text = "$concentrationCases تلميذ لديهم مؤشر تشتت انتباه أو تسرّع — يُوصى بمتابعة فردية",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFB91C1C),
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Bottom: subject distribution labels
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⬤ ",
                    fontSize = 10.sp,
                    color = Color(0xFF0D9488)
                )
                Text("أداء سليم (≥75%): ${feedbacks.count { it.averageScore >= 75 }} تلاميذ", fontSize = 10.sp, color = Color(0xFF475569))
                Spacer(modifier = Modifier.width(12.dp))
                Text("⬤ ", fontSize = 10.sp, color = Color(0xFFF59E0B))
                Text("يحتاج دعم (60–74%): ${feedbacks.count { it.averageScore in 60..74 }} تلاميذ", fontSize = 10.sp, color = Color(0xFF475569))
                Spacer(modifier = Modifier.width(12.dp))
                Text("⬤ ", fontSize = 10.sp, color = Color(0xFFEF4444))
                Text("معالجة عاجلة (<60%): ${feedbacks.count { it.averageScore < 60 }} تلاميذ", fontSize = 10.sp, color = Color(0xFF475569))
            }
        }
    }
}

@Composable
private fun StatKpi(
    label: String,
    value: String,
    color: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.dp, color.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = color
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF64748B),
            textAlign = TextAlign.Center,
            lineHeight = 12.sp
        )
    }
}
