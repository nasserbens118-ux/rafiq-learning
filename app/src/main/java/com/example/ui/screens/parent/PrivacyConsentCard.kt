package com.example.ui.screens.parent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.testTag
import com.example.data.ConsentRecord
import com.example.data.PrivacySettings
import com.example.data.StudentProfile

@Composable
fun PrivacyConsentCard(
    profile: StudentProfile,
    consentRecords: List<ConsentRecord>,
    privacySettings: PrivacySettings?,
    onAcceptConsentAndCreateChild: (String, String, String, (Boolean, String) -> Unit) -> Unit,
    onUpdatePrivacySettings: (PrivacySettings) -> Unit,
    onDeleteChildProfile: (Int, (Boolean, String) -> Unit) -> Unit,
    onExportChildEducationalData: (StudentProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    var newChildName by remember { mutableStateOf("") }
    var newChildEmail by remember { mutableStateOf("") }
    var newChildPassword by remember { mutableStateOf("") }
    var creationStatus by remember { mutableStateOf<String?>(null) }

    var hasAcceptedCOPPA by remember { mutableStateOf(false) }
    var hasAcceptedDataSaleBlock by remember { mutableStateOf(false) }
    var showConsentScreenDialog by remember { mutableStateOf(false) }

    var showDeleteWarningDialog by remember { mutableStateOf(false) }
    var activePrivacyOptionNoChat by remember(privacySettings) { mutableStateOf(privacySettings?.noOpenChat ?: true) }
    var activePrivacyOptionNoAds by remember(privacySettings) { mutableStateOf(privacySettings?.noTargetedAdvertising ?: true) }
    var activePrivacyOptionNoSale by remember(privacySettings) { mutableStateOf(privacySettings?.noSaleOfData ?: true) }

    Column(modifier = modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                     text = "👶 إنشاء وتفعيل حساب للابن (غير مستقل):",
                     fontSize = 13.sp,
                     fontWeight = FontWeight.Bold,
                     color = Color(0xFF1E293B),
                     modifier = Modifier.fillMaxWidth(),
                     textAlign = TextAlign.End
                )
                Text(
                     text = "لأن التلميذ لا يمكنه التسجيل بمفرده، يتوجب على الولي تقديم الموافقة الصريحة وإنشاء الحساب وربطه من هنا:",
                     fontSize = 11.sp,
                     color = Color(0xFF64748B),
                     modifier = Modifier.fillMaxWidth().padding(bottom = 11.dp),
                     textAlign = TextAlign.End
                )

                OutlinedTextField(
                    value = newChildName,
                    onValueChange = { newChildName = it },
                    label = { Text("اسم الابن الثنائي", fontSize = 11.sp) },
                    placeholder = { Text("مثال: عبد الرحمن بورديم", fontSize = 11.sp) },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF475569),
                        focusedLabelColor = Color(0xFF475569)
                    )
                )

                OutlinedTextField(
                    value = newChildEmail,
                    onValueChange = { newChildEmail = it },
                    label = { Text("البريد الإلكتروني للابن (يستخدم للدخول)", fontSize = 11.sp) },
                    placeholder = { Text("مثال: child@rafiq.com", fontSize = 11.sp) },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF475569),
                        focusedLabelColor = Color(0xFF475569)
                    )
                )

                OutlinedTextField(
                    value = newChildPassword,
                    onValueChange = { newChildPassword = it },
                    label = { Text("كلمة مرور حساب الابن", fontSize = 11.sp) },
                    placeholder = { Text("مثال: child123", fontSize = 11.sp) },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF475569),
                        focusedLabelColor = Color(0xFF475569)
                    )
                )

                // ConsentScreen Trigger & Checkboxes
                Text(
                    text = "عرض ميثاق وبنود حماية خصوصية الأطفال (COPPA & GDPR) 📄🔍",
                    color = Color(0xFF0D9488),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clickable { showConsentScreenDialog = true }
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "أوافق بصفتي ولي أمر على معالجة البيانات المحدودة للطفل",
                        fontSize = 11.sp,
                        color = Color(0xFF334155),
                        textAlign = TextAlign.End,
                        modifier = Modifier.padding(end = 8.dp).weight(1f)
                    )
                    Checkbox(
                        checked = hasAcceptedCOPPA,
                        onCheckedChange = { hasAcceptedCOPPA = it },
                        modifier = Modifier.testTag("consent_checkbox_coppa")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "أدرك وأوافق: لا غرف دردشة، لا تتبع، ولا تداول لبياناته",
                        fontSize = 11.sp,
                        color = Color(0xFF334155),
                        textAlign = TextAlign.End,
                        modifier = Modifier.padding(end = 8.dp).weight(1f)
                    )
                    Checkbox(
                        checked = hasAcceptedDataSaleBlock,
                        onCheckedChange = { hasAcceptedDataSaleBlock = it },
                        modifier = Modifier.testTag("consent_checkbox_safety")
                    )
                }

                Button(
                    onClick = {
                        if (newChildName.isEmpty() || newChildEmail.isEmpty() || newChildPassword.isEmpty()) {
                            creationStatus = "الرجاء تعبئة جميع الحقول المطلوبة للابن"
                        } else if (!hasAcceptedCOPPA || !hasAcceptedDataSaleBlock) {
                            creationStatus = "يجب الموافقة الصريحة وتحديد شروط حماية خصوصية الأطفال أولاً!"
                        } else {
                            onAcceptConsentAndCreateChild(newChildName, newChildEmail, newChildPassword) { success, msg ->
                                if (success) {
                                    creationStatus = "تم إنشاء حساب الابن وتخزين سجل الموافقة الصريحة بنجاح! 🔬"
                                } else {
                                    creationStatus = msg
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(42.dp).testTag("create_child_sub_button")
                ) {
                    Text("تقديم الموافقة وتثبيت حساب الابن 🚀", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                creationStatus?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = it,
                        fontSize = 11.sp,
                        color = Color(0xFF0D9488),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }

        if (showConsentScreenDialog) {
            androidx.compose.ui.window.Dialog(onDismissRequest = { showConsentScreenDialog = false }) {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    border = BorderStroke(1.5.dp, Color(0xFF009688))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp).verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "🛡️ ميثاق حماية خصوصية الأطفال | Charte COPPA",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Divider(color = Color(0xFFE2E8F0))
                        Spacer(modifier = Modifier.height(10.dp))

                        // ARABIC VERSION
                        Text(
                            text = "بالعربية (Arabic):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF009688),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "يضمن تطبيق رفيق (Rafiq Learning) الحماية المطلقة والامتثال الصارم لتشريعات حماية الأطفال على الإنترنت (COPPA & GDPR):\n" +
                                    "• يمنع منعاً باتاً غرف الدردشة المفتوحة أو التواصل غير المراقب بين التلاميذ تفادياً لأي استغلال.\n" +
                                    "• تصفح وتتبع آمن بالكامل دون أي إعلانات مستهدفة أو إعلانات سلوكية للأطفال.\n" +
                                    "• يحظر حظراً تاماً بيع أو مشاركة البيانات الشخصية والدراسية للتلاميذ مع الجهات الخارجية.\n" +
                                    "• نقتصر على تخزين السجلات التعليمية الضرورية ودرجات تحصيل البصمة المعرفية LearningDNA لتوجيهه بيداغوجياً.\n" +
                                    "• يمتلك ولي الأمر السيطرة الكاملة والحق الحصري في طلب التصدير أو الحذف الفوري لكافة السجلات والملف التعريفي للابن بضغطة زر.",
                            fontSize = 10.sp,
                            color = Color(0xFF334155),
                            textAlign = TextAlign.End,
                            lineHeight = 15.sp,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        )

                        // FRENCH VERSION
                        Text(
                            text = "En Français (French):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF4511E),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "L'application Rafiq (Rafiq Learning) s'engage à assurer la protection absolue des enfants conformément aux règles COPPA & RGPD :\n" +
                                    "• Interdiction absolue de salons de discussion ouverts entre enfants afin d'éviter tout cyberharcèlement.\n" +
                                    "• Zéro publicité ciblée ou comportementale, préservant l'intégrité cognitive de l'enfant.\n" +
                                    "• Interdiction stricte de vente, d'échange ou de transfert de données d'enfants.\n" +
                                    "• Collecte minimale : seuls les scores pédagogiques et de performances (LearningDNA) nécessaires à l'apprentissage sont sauvegardés.\n" +
                                    "• Le parent garde le contrôle total pour consulter, exporter, ou supprimer définitivement et instantanément toutes les données de l'enfant.",
                            fontSize = 10.sp,
                            color = Color(0xFF334155),
                            textAlign = TextAlign.Left,
                            lineHeight = 15.sp,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)
                        )

                        Button(
                            onClick = { showConsentScreenDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF009688)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text("أفهم وأوافق | Compris & J'accepte", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            }
        }

        // B. PRIVACY, DATA PROTECTION & PORTABILITY DASHBOARD CARD
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)), // Beautiful Light Green Tint
            border = BorderStroke(1.5.dp, Color(0xFFBBF7D0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "لوحة حماية خصوصية الطفل والبيانات (COPPA Dashboard) 🛡️",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF15803D),
                        textAlign = TextAlign.End,
                    )
                }
                Text(
                    text = "تحكم في خيارات خصوصية وحذف وتصدير السجلات التعليمية الخاصة بابنك بكل مرونة وسيادة بيداغوجية وقانونية:",
                    fontSize = 10.sp,
                    color = Color(0xFF166534),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    textAlign = TextAlign.End
                )

                Divider(color = Color(0xFFDCFCE7), modifier = Modifier.padding(vertical = 8.dp))

                // Interactive Privacy Toggles
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Switch(
                        checked = activePrivacyOptionNoChat,
                        onCheckedChange = {
                            activePrivacyOptionNoChat = it
                            privacySettings?.copy(noOpenChat = it)?.let { s -> onUpdatePrivacySettings(s) }
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF15803D))
                    )
                    Text(
                        text = "منع غرف الدردشة المفتوحة للابن 💬🚫",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B),
                        textAlign = TextAlign.End
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Switch(
                        checked = activePrivacyOptionNoAds,
                        onCheckedChange = {
                            activePrivacyOptionNoAds = it
                            privacySettings?.copy(noTargetedAdvertising = it)?.let { s -> onUpdatePrivacySettings(s) }
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF15803D))
                    )
                    Text(
                        text = "حظر الإعلانات السلوكية والمستهدفة للطفل 🎯🚫",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B),
                        textAlign = TextAlign.End
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Switch(
                        checked = activePrivacyOptionNoSale,
                        onCheckedChange = {
                            activePrivacyOptionNoSale = it
                            privacySettings?.copy(noSaleOfData = it)?.let { s -> onUpdatePrivacySettings(s) }
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF15803D))
                    )
                    Text(
                        text = "حظر وتشفير بيع وتداول بيانات القاصر 🪙🚫",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B),
                        textAlign = TextAlign.End
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Interactive Action Buttons
                Text(
                    text = "حقوق السيادة وحق الرفض والمحو (التحكم بالقيد والتقرير):",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF166534),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showDeleteWarningDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(40.dp).testTag("delete_child_profile_button")
                    ) {
                        Text(
                            text = "حذف ملف الابن بلكامل 🗑️",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Button(
                        onClick = { onExportChildEducationalData(profile) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF009688)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(40.dp).testTag("export_coppa_data_button")
                    ) {
                        Text(
                            text = "تصدير سجل الابن الكامل PDF 📥",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                // Consent records status
                if (consentRecords.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "📜 سجلات الموافقة الصريحة المخزنة سحابياً (SaaS Log):",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF166534),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                    consentRecords.take(1).forEach { rec ->
                        Text(
                            text = "• موافقة بتوقيت: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date(rec.acceptedAt))} | الاسم المقترح: ${rec.childProposedName} | الحالة: ممتثل وآمن ✅",
                            fontSize = 9.sp,
                            color = Color(0xFF1E293B),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }

        if (showDeleteWarningDialog) {
            androidx.compose.ui.window.Dialog(onDismissRequest = { showDeleteWarningDialog = false }) {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(2.dp, Color(0xFFE11D48))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "⚠️ تنبيه الحذف النهائي وحق المحو الـ COPPA !",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE11D48),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "هل أنت متأكد من رغبتك في حذف ملف وبصمة الابن المعرفية بالكامل؟\n" +
                                    "بموجب حق المحو وقوانين حماية حقوق الأطفال، سيتم مسح حسابه، ودرجاته، وبصمة LearningDNA الخاصة بالابن ${profile.name} نهائياً ومباشرة من قاعدة البيانات وسيرفرات رفيق، ولن تستطيع استرجاعها مطلقاً.",
                            fontSize = 11.sp,
                            color = Color(0xFF334155),
                            textAlign = TextAlign.End,
                            lineHeight = 16.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showDeleteWarningDialog = false },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("إلغاء التراجع", fontSize = 11.sp, color = Color(0xFF475569))
                            }
                            Button(
                                onClick = {
                                    showDeleteWarningDialog = false
                                    onDeleteChildProfile(profile.id) { _, _ -> }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                                modifier = Modifier.weight(1f).testTag("confirm_delete_child_profile_button")
                            ) {
                                Text("نعم، احذف نهائياً 🗑️", fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
