package com.example.ui.screens.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.BrandFooter
import com.example.ui.RafiqViewModel

@Composable
fun RafiqRoleSelectionScreen(
    viewModel: RafiqViewModel,
    onRoleSelected: (String) -> Unit,
    onInstantDemoLogin: (String, String) -> Unit
) {
    val roles = listOf(
        RoleOption(
            id = "student",
            title = "أنا تلميذ",
            description = "أريد حل التمارين ومتابعة تقدمي",
            icon = Icons.Filled.Face,
            color = Color(0xFFF4511E),
            demoEmail = "student@rafiq.com",
            demoPassword = "student123",
            buttonText = "الدخول كـتلميذ"
        ),
        RoleOption(
            id = "parent",
            title = "أنا ولي",
            description = "أريد متابعة تعلم ابني وتقاريره",
            icon = Icons.Filled.Favorite,
            color = Color(0xFF0D9488),
            demoEmail = "parent@rafiq.com",
            demoPassword = "parent123",
            buttonText = "الدخول كـولي أمر"
        ),
        RoleOption(
            id = "teacher",
            title = "أنا معلم",
            description = "أريد متابعة القسم والصعوبات المتكررة",
            icon = Icons.Filled.Star,
            color = Color(0xFF7C3AED),
            demoEmail = "teacher@rafiq.com",
            demoPassword = "teacher123",
            buttonText = "الدخول كـمعلم"
        ),
        RoleOption(
            id = "admin",
            title = "أنا مدرسة أو مركز دعم",
            description = "أريد إدارة التلاميذ والأقسام والاشتراك",
            icon = Icons.Filled.Home,
            color = Color(0xFF15803D),
            demoEmail = "admin@rafiq.com",
            demoPassword = "admin123",
            buttonText = "الدخول كـمدرسة"
        ),
        RoleOption(
            id = "super_admin",
            title = "دخول المدير",
            description = "لوحة إدارة المنصة والمؤشرات SaaS",
            icon = Icons.Filled.Settings,
            color = Color(0xFF37474F),
            demoEmail = "super@rafiq.com",
            demoPassword = "admin123",
            buttonText = "دخول المدير SaaS"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "من أنت في رحلة رفيق؟ 🚀",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF2D1006),
            textAlign = TextAlign.Center
        )
        
        Text(
            text = "اختر حسابك للوصول إلى المنظومة والتحليلات الخاصة باحتياجاتك",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF64748B),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp, bottom = 20.dp)
        )
        
        roles.forEach { role ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .testTag("role_card_${role.id}"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = role.title,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2D1006)
                            )
                            Text(
                                text = role.description,
                                fontSize = 11.sp,
                                color = Color(0xFF64748B),
                                textAlign = TextAlign.End,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(role.color.copy(alpha = 0.12f), CircleShape)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = role.icon,
                                contentDescription = role.title,
                                tint = role.color,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Instant Demo Login Button
                        OutlinedButton(
                            onClick = { onInstantDemoLogin(role.demoEmail, role.demoPassword) },
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("demo_login_button_${role.id}"),
                            border = BorderStroke(1.2.dp, role.color.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = role.color),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "دخول تجريبي ⚡",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        // Select Role & Go to Auth Screen
                        Button(
                            onClick = { onRoleSelected(role.id) },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(42.dp)
                                .testTag("select_role_button_${role.id}"),
                            colors = ButtonDefaults.buttonColors(containerColor = role.color),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = role.buttonText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
        BrandFooter()
    }
}
