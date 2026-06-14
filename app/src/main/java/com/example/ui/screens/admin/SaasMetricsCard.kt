package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SaaSMetric

@Composable
fun KpiBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(14.dp))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
            Text(text = label, fontSize = 10.sp, color = Color(0xFF94A3B8), textAlign = TextAlign.End)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun SaasMetricsCard(
    metrics: SaaSMetric,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)), // Slick deep dark admin theme
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFF0F766E), shape = RoundedCornerShape(8.dp)) // Teal active
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("النموذج المالي مستدام", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "الخطة والافتراضات المالية (القرار 1275)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF94A3B8)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // KPI layout rows
            Row(modifier = Modifier.fillMaxWidth()) {
                KpiBox(
                    label = "الإيراد الشهري المتكرر",
                    value = "${"%,.0f".format(metrics.mrrDzd)} دج",
                    color = Color(0xFF2DD4BF), // Gorgeous Light Teal
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                KpiBox(
                    label = "المشتركون النشطون",
                    value = "${metrics.activeUsers} ولي أمر",
                    color = Color(0xFF60A5FA), // Light Blue
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                KpiBox(
                    label = "نسبة التحويل الفعلي",
                    value = "${"%.1f".format(metrics.conversionRate * 100)}%",
                    color = Color(0xFFFDBA74), // Warm Peach Orange
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                KpiBox(
                    label = "معدل الحرج (Churn)",
                    value = "${"%.1f".format(metrics.churnRate * 100)}%",
                    color = Color(0xFFF87171), // Coral Red
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${metrics.schoolCount} مدارس نشطة",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "عقود مدارس غلق B2B (المدارس الخاصة):",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
