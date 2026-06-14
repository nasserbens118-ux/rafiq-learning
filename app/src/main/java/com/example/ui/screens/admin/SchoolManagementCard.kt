package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SimulatedBar(label: String, height: androidx.compose.ui.unit.Dp, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(55.dp)) {
        Text(value, fontSize = 8.sp, color = color, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .width(22.dp)
                .height(height)
                .background(color, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, fontSize = 8.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ContractRowSim(schoolName: String, qty: String, rev: String, status: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(8.dp))
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(status, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
        Text(rev, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4ADE80))
        Text(qty, fontSize = 10.sp, color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold)
        Text(schoolName, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
fun SchoolManagementCard(
    modifier: Modifier = Modifier
) {
    var licensesVolume by remember { mutableStateOf(3450) }
    var cumulativeRevenue by remember { mutableStateOf(6900000.0) }
    var activeTab by remember { mutableStateOf("licenses") } // "licenses" or "breakdown"

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)), // Slick deep dark Next.js theme
        border = BorderStroke(1.dp, Color(0xFF1E293B)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            // Browser Mock Header Address Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E293B))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFFEF4444), CircleShape))
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFFF59E0B), CircleShape))
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFF10B981), CircleShape))
                }

                // Web URL Location Bar
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                        .background(Color(0xFF0F172A), RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(8.dp))
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "https://nextjs.rafiq.dz/dashboard/investors-analytics-portal",
                        fontSize = 10.sp,
                        color = Color(0xFF94A3B8),
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .background(Color(0xFFF4511E), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("React/Next.js", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = activeTab == "breakdown",
                            onClick = { activeTab = "breakdown" },
                            label = { Text("مبيعات العقود 🏢", fontSize = 10.sp, color = if (activeTab == "breakdown") Color.White else Color(0xFF94A3B8)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFF4511E)
                            )
                        )
                        FilterChip(
                            selected = activeTab == "licenses",
                            onClick = { activeTab = "licenses" },
                            label = { Text("التراخيص والإيراد 📈", fontSize = 10.sp, color = if (activeTab == "licenses") Color.White else Color(0xFF94A3B8)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFF4511E)
                            )
                        )
                    }

                    Text(
                        text = "🌐 لوحة مبيعات ونمو رفيق للوزارة والمستثمرين",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "تقدم هذه البوابة تفصيلاً دقيقاً لتراخيص المدارس الحكومية والخاصة المباعة لصالح التلاميذ ومراقبة الحصيلة المالية التراكمية:",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (activeTab == "licenses") {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(14.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                                .padding(12.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                                Text("الرخص المدرسية النشطة 🎫", fontSize = 10.sp, color = Color(0xFF94A3B8))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("${"%,d".format(licensesVolume)} تلميذ", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF38BDF8))
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Box(
                            modifier = Modifier
                                .weight(1.2f)
                                .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(14.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                                .padding(12.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                                Text("رقم الأعمال التراكمي (CA) 💰", fontSize = 10.sp, color = Color(0xFF94A3B8))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("${"%,.0f".format(cumulativeRevenue)} دج", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF4ADE80))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "تحليل مبيعات الحزم التراكمية حسب الأرباع لعام 2026 (دج) 📊:",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF94A3B8),
                        modifier = Modifier.align(Alignment.End).padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(85.dp)
                            .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        SimulatedBar("الربع الأول", 40.dp, "1.8M", Color(0xFF38BDF8))
                        SimulatedBar("الربع الثاني", 50.dp, "2.2M", Color(0xFF38BDF8))
                        SimulatedBar("الربع الثالث", 65.dp, "2.9M", Color(0xFF4ADE80))
                        SimulatedBar("الربع الرابع", 30.dp, "1.2M", Color(0xFFF4511E))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ContractRowSim("مدرسة الآفاق الخاصة (B2B)", "450 رخصة", "360,000 دج", "مفعّل 🟢")
                        ContractRowSim("مجموعة مدارس النخبة (B2B)", "1200 رخصة", "960,000 دج", "مفعّل 🟢")
                        ContractRowSim("بلدية الأبيار النموذجية (B2G)", "1800 رخصة", "5,580,000 دج", "ساري 🔗")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "⚡ محاكاة بيع رزمة مدارس حكومية جديدة (B2G / القرار 1275) :",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = "شاهد الحساب التراكمي يتغير فوراً على واجهة React/Next.js في الزمن الحقيقي:",
                            fontSize = 10.sp,
                            color = Color(0xFF94A3B8),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            textAlign = TextAlign.End
                        )

                        Button(
                            onClick = {
                                licensesVolume += 350
                                cumulativeRevenue += 280000.0
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(36.dp)
                        ) {
                            Text("إمضاء عقد مدرسة بلدية (+350 رخصة • +280,000 دج) 🏫✍️", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
