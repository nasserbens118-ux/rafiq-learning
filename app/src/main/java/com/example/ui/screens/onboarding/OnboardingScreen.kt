package com.example.ui.screens.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.BrandFooter

data class OnboardingStep(
    val title: String,
    val subtitle: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color
)

data class RoleOption(
    val id: String,
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color,
    val demoEmail: String,
    val demoPassword: String,
    val buttonText: String
)

@Composable
fun RafiqOnboardingScreen(
    onFinish: () -> Unit,
    onSkip: () -> Unit
) {
    var step by remember { mutableStateOf(0) }

    val steps = listOf(
        OnboardingStep(
            title = "تعلّم بطريقة تناسبك 🎯",
            subtitle = "For Students | للتلاميذ",
            description = "أنشطة قصيرة، شرح مبسط، ومهام يومية تساعدك على الفهم خطوة بخطوة.",
            icon = Icons.Filled.Face,
            color = Color(0xFFF4511E)
        ),
        OnboardingStep(
            title = "تابع تطور ابنك بوضوح 📊",
            subtitle = "For Parents | للأولياء",
            description = "تقارير سهلة، بصمة تعلم LearningDNA، وتوصيات عملية للمرافقة في المنزل.",
            icon = Icons.Filled.Favorite,
            color = Color(0xFF0D9488)
        ),
        OnboardingStep(
            title = "اكتشف صعوبات التلاميذ مبكراً 🔍",
            subtitle = "For Teachers | للمعلمين",
            description = "لوحة متابعة، تنبيهات بيداغوجية، وفiches علاجية ذكية.",
            icon = Icons.Filled.Star,
            color = Color(0xFF7C3AED)
        ),
        OnboardingStep(
            title = "حل رقمي للمدارس ومراكز الدعم 🏫",
            subtitle = "For Schools / SaaS | للمؤسسات",
            description = "إدارة الأقسام، متابعة التلاميذ، وتحليلات تعليمية قابلة للقياس.",
            icon = Icons.Filled.Home,
            color = Color(0xFF15803D)
        )
    )

    val currentData = steps[step]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${step + 1} من ${steps.size}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B)
            )

            TextButton(
                onClick = onSkip,
                modifier = Modifier.testTag("skip_onboarding_button")
            ) {
                Text(
                    text = "تخطي",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFF4511E)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFFDECE7)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(currentData.color.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = currentData.icon,
                        contentDescription = currentData.title,
                        tint = currentData.color,
                        modifier = Modifier.size(56.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = currentData.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF2D1006),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = currentData.subtitle,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = currentData.color,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = currentData.description,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF475569),
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                steps.forEachIndexed { idx, _ ->
                    Box(
                        modifier = Modifier
                            .size(if (step == idx) 24.dp else 8.dp, 8.dp)
                            .clip(CircleShape)
                            .background(if (step == idx) Color(0xFFF4511E) else Color(0xFFCBD5E1))
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step-- },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("onboarding_back_button"),
                        border = BorderStroke(1.5.dp, Color(0xFFF4511E)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFF4511E)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "السابق",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Button(
                    onClick = {
                        if (step < steps.size - 1) {
                            step++
                        } else {
                            onFinish()
                        }
                    },
                    modifier = Modifier
                        .weight(if (step > 0) 1.5f else 1f)
                        .height(54.dp)
                        .testTag("onboarding_next_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF4511E)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = if (step == steps.size - 1) "الدخول إلى التطبيق" else "التالي",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        BrandFooter()
    }
}
