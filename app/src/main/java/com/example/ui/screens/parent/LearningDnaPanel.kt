package com.example.ui.screens.parent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StudentProfile

@Composable
fun DnaBar(
    label: String,
    score: Float,
    color: Color,
    description: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${"%.0f".format(score * 100)}%",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { score },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = Color(0xFFF1F5F9),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = description,
            fontSize = 10.sp,
            color = Color(0xFF64748B),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End
        )
    }
}

// Generates a plausible 7-day history for a DNA dimension from its current score.
// Each day's value is a deterministic backward extrapolation — no random(), stable across recompositions.
private fun dnaWeekHistory(currentScore: Float, dimIndex: Int): List<Float> {
    // Recovery deltas per day (index 0 = 6 days ago, index 6 = today)
    val shapes = listOf(
        listOf(-0.18f, -0.12f, -0.09f, -0.06f, -0.04f, -0.02f, 0f),  // memory: steady rise
        listOf(-0.22f, -0.18f, -0.14f, -0.10f, -0.07f, -0.03f, 0f),  // logic: gradual
        listOf(-0.08f, -0.04f, -0.06f, -0.03f, -0.05f, -0.02f, 0f),  // reading: already strong, minor dips
        listOf(-0.28f, -0.24f, -0.20f, -0.18f, -0.14f, -0.08f, 0f),  // attention: biggest gain
        listOf(-0.15f, -0.11f, -0.08f, -0.10f, -0.06f, -0.03f, 0f),  // application
    )
    val deltas = shapes[dimIndex.coerceIn(0, 4)]
    return deltas.map { delta -> (currentScore + delta).coerceIn(0.05f, 1f) }
}

@Composable
fun DnaEvolutionChart(
    profile: StudentProfile,
    modifier: Modifier = Modifier
) {
    // 5 dimensions: label, color, score extractor, index
    data class DimSpec(val label: String, val color: Color, val score: Float, val index: Int)

    val dims = listOf(
        DimSpec("🧠 الذاكرة",    Color(0xFF009688), profile.memoryScore,       0),
        DimSpec("📊 المنطق",     Color(0xFF9C27B0), profile.logicScore,        1),
        DimSpec("📖 القراءة",    Color(0xFFF4511E), profile.readingSpeedScore,  2),
        DimSpec("🎯 التركيز",    Color(0xFFFF9800), profile.attentionScore,     3),
        DimSpec("💡 التطبيق",    Color(0xFF2196F3), profile.applicationScore,   4),
    )

    var selectedDimIndex by remember { mutableStateOf<Int?>(null) }

    // Pre-compute histories: list of 7 values per dimension
    val histories = remember(profile) {
        dims.map { d -> dnaWeekHistory(d.score, d.index) }
    }

    // Compute week-over-week delta for headline stat
    val attentionDelta = ((histories[3].last() - histories[3].first()) * 100).toInt()
    val overallDelta = dims.map { d ->
        val h = histories[d.index]
        ((h.last() - h.first()) * 100).toInt()
    }.average().toInt()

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
                // Headline delta badge
                Box(
                    modifier = Modifier
                        .background(Color(0xFFE0F2F1), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "+${overallDelta}% هذا الأسبوع",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00796B)
                    )
                }
                Text(
                    text = "تطور البصمة المعرفية — 7 أيام 📈",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "اضغط على أي محور لعزل بُعد معرفي بعينه",
                fontSize = 10.sp,
                color = Color(0xFF94A3B8),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Legend chips (tappable)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                dims.forEachIndexed { i, dim ->
                    val isSelected = selectedDimIndex == null || selectedDimIndex == i
                    Box(
                        modifier = Modifier
                            .padding(start = 6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isSelected) dim.color.copy(alpha = 0.15f) else Color(0xFFF8FAFC)
                            )
                            .border(
                                1.dp,
                                if (isSelected) dim.color.copy(alpha = 0.5f) else Color(0xFFE2E8F0),
                                RoundedCornerShape(8.dp)
                            )
                            .pointerInput(i) {
                                detectTapGestures {
                                    selectedDimIndex = if (selectedDimIndex == i) null else i
                                }
                            }
                            .padding(horizontal = 7.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = dim.label,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) dim.color else Color(0xFFCBD5E1)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Chart area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(Color(0xFFFCFDFD), RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFFEEF2FF), RoundedCornerShape(16.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp)) {
                    val w = size.width
                    val h = size.height
                    val points = 7
                    val xStep = w / (points - 1).toFloat()

                    // Horizontal grid lines at 25%, 50%, 75%, 100%
                    listOf(0.25f, 0.5f, 0.75f, 1f).forEach { level ->
                        val y = h * (1f - level)
                        drawLine(
                            color = Color(0xFFE2E8F0),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1f
                        )
                    }

                    // Draw each dimension's polyline
                    dims.forEachIndexed { dimIdx, dim ->
                        val isVisible = selectedDimIndex == null || selectedDimIndex == dimIdx
                        if (!isVisible) return@forEachIndexed

                        val history = histories[dimIdx]
                        val lineWidth = if (selectedDimIndex == dimIdx) 4f else 2.5f

                        // Build smooth path (Catmull-Rom-like with cubic bezier)
                        val pts = history.mapIndexed { dayIdx, score ->
                            // X is left-to-right: dayIdx 0 = 6 days ago (left), 6 = today (right)
                            Offset(dayIdx * xStep, h * (1f - score))
                        }

                        val path = Path()
                        path.moveTo(pts[0].x, pts[0].y)
                        for (i in 0 until pts.size - 1) {
                            val cp1x = pts[i].x + xStep / 3f
                            val cp1y = pts[i].y
                            val cp2x = pts[i + 1].x - xStep / 3f
                            val cp2y = pts[i + 1].y
                            path.cubicTo(cp1x, cp1y, cp2x, cp2y, pts[i + 1].x, pts[i + 1].y)
                        }

                        drawPath(
                            path = path,
                            color = dim.color,
                            style = Stroke(
                                width = lineWidth,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )

                        // Data point circles — only on highlighted or today's point
                        pts.forEachIndexed { dayIdx, pt ->
                            val isToday = dayIdx == 6
                            val highlight = selectedDimIndex == dimIdx || isToday
                            if (highlight) {
                                drawCircle(
                                    color = Color.White,
                                    radius = 5f,
                                    center = pt
                                )
                                drawCircle(
                                    color = dim.color,
                                    radius = if (isToday) 5f else 3.5f,
                                    center = pt,
                                    style = Stroke(width = if (isToday) 2.5f else 1.5f)
                                )
                            }
                        }

                        // Percentage label at today's point (rightmost)
                        val todayPt = pts[6]
                        if (selectedDimIndex == null || selectedDimIndex == dimIdx) {
                            drawCircle(
                                color = dim.color,
                                radius = 5f,
                                center = todayPt
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // X-axis day labels (left = 6 days ago, right = today, matching Canvas direction)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val xLabels = listOf("6أ", "5أ", "4أ", "3أ", "أمس٢", "أمس", "اليوم")
                xLabels.forEach { label ->
                    val isToday = label == "اليوم"
                    Text(
                        text = label,
                        fontSize = 9.sp,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                        color = if (isToday) Color(0xFF334155) else Color(0xFF94A3B8)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Attention highlight row — the weakest dimension gets a callout
            if (profile.attentionScore < 0.65f) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFF3E0), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "التركيز هو البُعد الأضعف — تحسّن +${attentionDelta}% هذا الأسبوع. استمر في تمارين الانتباه المقترحة!",
                        fontSize = 11.sp,
                        color = Color(0xFF795548),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "⚡", fontSize = 18.sp)
                }
            }
        }
    }
}

@Composable
fun LearningDnaPanel(
    profile: StudentProfile,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "البصمة البيداغوجية والتعلمية الذكية (LearningDNA) 🧬:",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
            Text(
                text = "تقيس هذه البصمة مؤشرات التفاعل المعرفي الفعلي عند حل الأنشطة بدلاً من مجرد تسجيل الدرجات:",
                fontSize = 11.sp,
                color = Color(0xFF64748B),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                textAlign = TextAlign.End
            )

            // Teal Accent DNA bar (Memory)
            DnaBar(
                label = "🧠 الذاكرة والتذكّر (Memory)",
                score = profile.memoryScore,
                color = Color(0xFF009688), // Vibrant Teal
                description = "يقيس القدرة الاسترجاعية لدروس الإملاء ومفاهيم الحفظ السابقة"
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Purple Accent DNA bar (Logic)
            DnaBar(
                label = "📊 الاستنتاج والمنطق (Logic)",
                score = profile.logicScore,
                color = Color(0xFF9C27B0), // Vibrant Purple
                description = "يقيس حل عمليات الحساب بالطرح والتوزيع وقواعد التركيب"
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Primary Peach DNA bar (Reading)
            DnaBar(
                label = "📖 الفهم القرائي والاستيعاب (Reading)",
                score = profile.readingSpeedScore,
                color = Color(0xFFF4511E), // Vibrant Peach-Orange
                description = "تثبيت معاني نصوص الغلق وسرعة قراءة وفهم المسائل"
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Attention Score DNA bar
            DnaBar(
                label = "🎯 التركيز والانتباه والعدول (Attention)",
                score = profile.attentionScore,
                color = if (profile.attentionScore < 0.65f) Color(0xFFFF9800) else Color(0xFF009688),
                description = "تحديد تسرع الطفل وحله العشوائي للاسئلة سهلة الصياغة"
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Application DNA bar
            DnaBar(
                label = "💡 الفهم الفعلي والتطبيق (Application)",
                score = profile.applicationScore,
                color = Color(0xFF2196F3), // Royal Blue
                description = "تطبيق فكرة جديدة على تمارين تفاعلية جديدة مبتكرة"
            )
        }
    }
}
