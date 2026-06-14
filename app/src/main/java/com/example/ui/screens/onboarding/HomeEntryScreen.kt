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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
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

@Composable
fun RafiqHomeEntryScreen(
    user: com.example.data.UserAccount?,
    onMainAction: () -> Unit,
    onSecondaryAction: () -> Unit,
    onSignOut: () -> Unit
) {
    val role = user?.role ?: "student"
    val fullName = user?.fullName ?: "مستخدم رفيق"

    // Role-specific theme configuration
    val roleColor = when (role) {
        "student" -> Color(0xFFF4511E)
        "parent" -> Color(0xFF0D9488)
        "teacher" -> Color(0xFF7C3AED)
        "admin", "school_admin", "school" -> Color(0xFF15803D)
        "super_admin" -> Color(0xFF37474F)
        else -> Color(0xFFF4511E)
    }

    val roleLabel = when (role) {
        "student" -> "تلميذ"
        "parent" -> "ولي أمر"
        "teacher" -> "معلم"
        "admin", "school_admin", "school" -> "مدرسة أو مركز دعم"
        "super_admin" -> "مدير عام النظام SaaS"
        else -> "مستخدم"
    }

    val welcomeTitle = when (role) {
        "student" -> "أهلاً بك في رحلتك التعليمية"
        "parent" -> "أهلاً بك في لوحة متابعة ابنك"
        "teacher" -> "أهلاً بك في فضاء المعلم"
        "admin", "school_admin", "school" -> "أهلاً بك في إدارة المؤسسة"
        "super_admin" -> "لوحة إدارة Rafiq Learning"
        else -> "مرحباً بك في رفيق"
    }

    val welcomeCTA = when (role) {
        "student" -> "ابدأ مهمة اليوم"
        "parent" -> "عرض تقرير اليوم"
        "teacher" -> "متابعة القسم"
        "admin", "school_admin", "school" -> "عرض لوحة المدرسة"
        "super_admin" -> "عرض مؤشرات SaaS"
        else -> "دخول التطبيق"
    }

    val motivationSentence = when (role) {
        "student" -> "كن مستعداً لخوض مغامرة تعلم جديدة وحل التمارين الممتعة مع رفيق! ✨"
        "parent" -> "متابعتك اليومية لابنك هي سر تفوقه وتغلبه على الصعوبات الدراسية. 🛡️"
        "teacher" -> "سهلنا عليك متابعة مستوى طلابك، واكتشاف ثغراتهم البيداغوجية، وصناعة أوراق عمل ذكية بضغطة زر! 🏫"
        "admin", "school_admin", "school" -> "إدارة الأقسام والطلاب والاشتراكات السحابية بكل سهولة وسلاسة وموثوقية في لوحتك الإدارية الشاملة. 💼"
        "super_admin" -> "مرحباً بك في مركز التحكم الرئيسي. تتبع أداء الخوادم، والمشتركين الجدد، وإحصائيات المخرجات البيداغوجية مباشرة. 👑"
        else -> "نسعد بمرافقتك في رحلة التميز الأكاديمي."
    }

    val roleIcon = when (role) {
        "student" -> Icons.Filled.Face
        "parent" -> Icons.Filled.Favorite
        "teacher" -> Icons.Filled.Star
        "admin", "school_admin", "school" -> Icons.Filled.Home
        "super_admin" -> Icons.Filled.Settings
        else -> Icons.Filled.Person
    }

    // Centered vertical layout inside a Box for background consistency
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_entry_screen_container"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Identity Header
            Row(
                modifier = Modifier.padding(bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "رَفِيق",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF2D1006)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color(0xFFFDECE7), shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Star Icon",
                        tint = Color(0xFFF4511E),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Welcome Greeting
            Text(
                text = "السلام عليكم، $fullName 👋",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF1E293B),
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("home_entry_welcome_name")
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Large Premium Greeting Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .testTag("home_entry_main_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.2.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Role Badge
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = roleColor.copy(alpha = 0.1f)),
                        border = BorderStroke(1.dp, roleColor.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = roleLabel,
                                color = roleColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = roleIcon,
                                contentDescription = roleLabel,
                                tint = roleColor,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Role welcome title
                    Text(
                        text = welcomeTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF2D1006),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("home_entry_role_title")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Motivation sentence
                    Text(
                        text = motivationSentence,
                        fontSize = 13.sp,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Main Action Button (CTA)
                    Button(
                        onClick = onMainAction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("home_entry_main_cta"),
                        colors = ButtonDefaults.buttonColors(containerColor = roleColor),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = welcomeCTA,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = welcomeCTA,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Secondary Action Button (Full Dashboard)
                    OutlinedButton(
                        onClick = onSecondaryAction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("home_entry_secondary_cta"),
                        border = BorderStroke(1.2.dp, Color(0xFFE2E8F0)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF475569)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "الاطلاع على لوحة التحكم كاملة 📊",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Change account / Sign out link
            TextButton(
                onClick = onSignOut,
                modifier = Modifier.testTag("home_entry_signout_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "تسجيل الخروج أو تبديل الحساب 🔄",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFEF4444)
                    )
                }
            }
            
            BrandFooter()
        }
    }
}
