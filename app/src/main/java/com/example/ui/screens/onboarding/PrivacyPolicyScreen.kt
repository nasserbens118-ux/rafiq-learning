package com.example.ui.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFCF8F7))
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1E3A5F))
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = Color.White)
            }
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "سياسة الخصوصية وحماية البيانات",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Politique de confidentialité",
                    fontSize = 11.sp,
                    color = Color(0xFFB0C4DE),
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)) {

            // Version badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFE0F2FE), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "الإصدار 1.0 • يونيو 2025",
                        fontSize = 10.sp,
                        color = Color(0xFF0369A1)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            PolicySection(
                title = "١. هوية المسؤول عن المعالجة",
                body = """
تطبيق رفيق التعلّم (Rafiq Learning) مشروع ناشئ جزائري يهدف إلى دعم التعليم الابتدائي من خلال التكيّف البيداغوجي والذكاء الاصطناعي.

المسؤول عن معالجة البيانات: فريق رفيق التعلّم — الجزائر.
البريد الإلكتروني للتواصل: contact@rafiq-learning.dz
                """.trimIndent()
            )

            PolicySection(
                title = "٢. البيانات التي نجمعها",
                body = """
نجمع البيانات التالية بشكل حصري لتشغيل الخدمة:

• معلومات الحساب: الاسم، البريد الإلكتروني، دور المستخدم (تلميذ / ولي / أستاذ / مدير).
• بيانات الأداء التعليمي: درجات التمارين، مدة الإجابة، التشخيص المعرفي (LearningDNA).
• بيانات الجهاز: نموذج الجهاز، إصدار نظام التشغيل، بيانات الاتصال بالشبكة.

لا نجمع: الصور، الموقع الجغرافي، جهات الاتصال، أو أي بيانات حساسة أخرى.
                """.trimIndent()
            )

            PolicySection(
                title = "٣. حماية بيانات القاصرين",
                body = """
يستهدف تطبيقنا الأطفال في مرحلة التعليم الابتدائي (6–12 سنة).

وفقاً للمرسوم التنفيذي رقم 18-07 المتعلق بحماية الأشخاص الطبيعيين في مجال معالجة المعطيات ذات الطابع الشخصي:

• لا يمكن للطفل إنشاء حساب بدون موافقة صريحة من الولي.
• يتمتع الولي بصلاحية الاطلاع على جميع بيانات طفله وطلب حذفها في أي وقت.
• لا نشارك بيانات الأطفال مع أي طرف ثالث لأغراض تجارية أو إعلانية.
                """.trimIndent()
            )

            PolicySection(
                title = "٤. الغرض من معالجة البيانات",
                body = """
نستخدم بياناتك للأغراض التالية حصراً:

• تقديم تجربة تعليمية مخصّصة بناءً على الأداء الفعلي للتلميذ.
• توليد تشخيصات بيداغوجية للأستاذ ولوحة متابعة للولي.
• تحسين خوارزميات التكيّف باستخدام بيانات مجهولة الهوية (anonymisées).
• إرسال إشعارات تقدّم التلميذ لولي الأمر (قابلة للإلغاء).
                """.trimIndent()
            )

            PolicySection(
                title = "٥. مشاركة البيانات مع أطراف ثالثة",
                body = """
نستخدم الخدمات التالية وفق سياسات خصوصيتها:

• Google Gemini API: لتحليل الأخطاء البيداغوجية. البيانات مُجهَّلة ولا تتضمن اسم التلميذ.
• Firebase (Google): لخدمات الإشعارات الفورية (FCM).
• لا نبيع بياناتك ولا نشاركها مع أي جهة إعلانية أو تسويقية.
                """.trimIndent()
            )

            PolicySection(
                title = "٦. مدة الاحتفاظ بالبيانات",
                body = """
• بيانات الأداء التعليمي: تُحتفظ بها طوال فترة نشاط الحساب + 12 شهراً.
• بيانات تسجيل الدخول: تُحذف فور طلب حذف الحساب.
• النسخ الاحتياطية: تُحذف خلال 30 يوماً من طلب الحذف.
                """.trimIndent()
            )

            PolicySection(
                title = "٧. حقوقك وفق المرسوم 18-07",
                body = """
يحق لك في أي وقت:

• الحق في الاطلاع: طلب نسخة من بياناتك الشخصية.
• الحق في التصحيح: تصحيح أي بيانات غير دقيقة.
• الحق في المحو: طلب حذف حسابك وجميع بياناتك.
• الحق في الاعتراض: رفض معالجة بياناتك لأغراض محددة.

لممارسة هذه الحقوق، تواصل معنا على: contact@rafiq-learning.dz
                """.trimIndent()
            )

            PolicySection(
                title = "٨. الأمان والتشفير",
                body = """
• جميع الاتصالات مع الخادم مشفّرة بـ HTTPS/TLS 1.3.
• كلمات المرور مُشفَّرة ببروتوكول bcrypt ولا يمكن لأي موظف الاطلاع عليها.
• البيانات المحلية مخزّنة في قاعدة بيانات Room (SQLite) محمية بصلاحيات التطبيق على Android.
                """.trimIndent()
            )

            PolicySection(
                title = "٩. التعديلات على هذه السياسة",
                body = """
قد نُحدّث هذه السياسة بما يتوافق مع التشريعات الجزائرية المستجدة. في حال التعديل الجوهري، سنُخطر المستخدمين المسجّلين عبر الإشعارات قبل 15 يوماً من التطبيق.
                """.trimIndent()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Footer note
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF0FDF4), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = "هذه السياسة معدّة وفق أحكام القانون رقم 18-07 المؤرخ في 10 يونيو 2018 المتعلق بحماية الأشخاص الطبيعيين في مجال معالجة المعطيات ذات الطابع الشخصي، الجريدة الرسمية الجزائرية.",
                    fontSize = 10.sp,
                    color = Color(0xFF065F46),
                    textAlign = TextAlign.End,
                    lineHeight = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "← رجوع",
                    color = Color(0xFF1E3A5F),
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PolicySection(title: String, body: String) {
    Column(modifier = Modifier.padding(bottom = 20.dp)) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E3A5F),
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(10.dp))
                .padding(12.dp)
        ) {
            Text(
                text = body,
                fontSize = 12.sp,
                color = Color(0xFF374151),
                lineHeight = 20.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
