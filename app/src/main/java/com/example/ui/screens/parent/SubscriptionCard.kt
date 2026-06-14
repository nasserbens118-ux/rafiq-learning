package com.example.ui.screens.parent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.window.Dialog
import com.example.data.CheckoutSessionResponse
import com.example.data.RafiqPlan
import com.example.data.UserAccount

// Algerian payment methods
private data class PaymentMethod(
    val id: String,
    val label: String,
    val emoji: String,
    val color: Color,
    val description: String
)

private val PAYMENT_METHODS = listOf(
    PaymentMethod("BaridiMob", "بريدي موب", "📱", Color(0xFF1B5E20),  "تطبيق بريدي موب — الأكثر استخداماً"),
    PaymentMethod("CCP",       "حوالة CCP",  "🏦", Color(0xFF5D4037),  "تحويل بريدي — CCP مباشر"),
    PaymentMethod("Edahabia",  "الذهبية",    "💳", Color(0xFFB8860B),  "بطاقة الذهبية — بريد الجزائر"),
    PaymentMethod("CIB",       "بطاقة CIB",  "💳", Color(0xFF1565C0),  "شبكة SATIM — بطاقة بنكية"),
)

@Composable
fun SubscriptionCard(
    currentUser: UserAccount?,
    checkoutSession: CheckoutSessionResponse?,
    checkoutPlan: RafiqPlan?,
    checkoutMethod: String?,
    onStartCheckout: (RafiqPlan, String) -> Unit,
    onCancelCheckout: () -> Unit,
    onConfirmCheckout: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPremium = currentUser?.isPremiumSubscriber == true
    var selectedMethod by remember { mutableStateOf(PAYMENT_METHODS[0]) }
    var chosenPlan by remember { mutableStateOf(RafiqPlan.PREMIUM_PARENT) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPremium) Color(0xFFE8F5E9) else Color.White
        ),
        border = BorderStroke(1.dp, if (isPremium) Color(0xFFA5D6A7) else Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {

            // ── Header ─────────────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isPremium) {
                    Surface(
                        color = Color(0xFF388E3C),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            "✅ مشترك بريميوم",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Surface(
                        color = Color(0xFFF4511E),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            "⭐ رفيق بريميوم",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    text = "الاشتراك والدفع الآمن 🔒",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
            }

            if (isPremium) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "أنت مشترك في الباقة الاحترافية — شكراً لدعمك! 🌟",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1B5E20),
                        textAlign = TextAlign.End
                    )
                }
                return@Column
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ── Plan selector ──────────────────────────────────────────────────
            Text(
                text = "اختر باقتك 📋",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF334155),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
            Spacer(modifier = Modifier.height(8.dp))

            RafiqPlan.values().filter { it != RafiqPlan.FREE_STUDENT }.forEach { plan ->
                val isChosen = chosenPlan == plan
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clickable { chosenPlan = plan },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isChosen) Color(0xFFFFF3E0) else Color(0xFFF8FAFC)
                    ),
                    border = BorderStroke(
                        if (isChosen) 2.dp else 1.dp,
                        if (isChosen) Color(0xFFF4511E) else Color(0xFFE2E8F0)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = "${plan.priceDzd.toInt()} دج",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isChosen) Color(0xFFF4511E) else Color(0xFF475569)
                            )
                            Text(
                                text = "/شهر",
                                fontSize = 9.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.weight(1f).padding(start = 12.dp)
                        ) {
                            Text(
                                text = plan.nameAr,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B),
                                textAlign = TextAlign.End
                            )
                            Text(
                                text = planDescription(plan),
                                fontSize = 10.sp,
                                color = Color(0xFF64748B),
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Payment method selector ────────────────────────────────────────
            Text(
                text = "طريقة الدفع 🇩🇿",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF334155),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
            Spacer(modifier = Modifier.height(8.dp))

            // 2×2 grid of payment method cards
            val rows = PAYMENT_METHODS.chunked(2)
            rows.forEach { rowMethods ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowMethods.forEach { method ->
                        val isSel = selectedMethod.id == method.id
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedMethod = method },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSel) method.color.copy(alpha = 0.08f) else Color(0xFFF8FAFC)
                            ),
                            border = BorderStroke(
                                if (isSel) 2.dp else 1.dp,
                                if (isSel) method.color else Color(0xFFE2E8F0)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isSel) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = method.color,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.size(14.dp))
                                    }
                                    Text(
                                        text = "${method.emoji} ${method.label}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSel) method.color else Color(0xFF475569)
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = method.description,
                                    fontSize = 9.sp,
                                    color = Color(0xFF94A3B8),
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                    // fill empty cell in last row if odd count
                    if (rowMethods.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ── CTA ────────────────────────────────────────────────────────────
            Button(
                onClick = { onStartCheckout(chosenPlan, selectedMethod.id) },
                colors = ButtonDefaults.buttonColors(containerColor = selectedMethod.color),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("submit_checkout_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "دفع ${chosenPlan.priceDzd.toInt()} دج عبر ${selectedMethod.label}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "مشفّر ومؤمّن — لا نحتفظ ببيانات كرتك",
                fontSize = 10.sp,
                color = Color(0xFF94A3B8),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }

    // ── Payment dialog ──────────────────────────────────────────────────────────
    if (checkoutSession != null && checkoutPlan != null && checkoutMethod != null) {
        val method = PAYMENT_METHODS.find { it.id == checkoutMethod } ?: PAYMENT_METHODS[0]
        Dialog(onDismissRequest = { onCancelCheckout() }) {
            when (checkoutMethod) {
                "BaridiMob" -> BaridiMobDialog(
                    plan = checkoutPlan,
                    session = checkoutSession,
                    onConfirm = { onConfirmCheckout("tok_baridimob_${(100000..999999).random()}") },
                    onCancel = onCancelCheckout
                )
                "CCP" -> CcpDialog(
                    plan = checkoutPlan,
                    session = checkoutSession,
                    onConfirm = { onConfirmCheckout("tok_ccp_${(100000..999999).random()}") },
                    onCancel = onCancelCheckout
                )
                else -> SatimDialog(
                    plan = checkoutPlan,
                    session = checkoutSession,
                    method = method,
                    onConfirm = { onConfirmCheckout("tok_${checkoutMethod.lowercase()}_${(100000..999999).random()}") },
                    onCancel = onCancelCheckout
                )
            }
        }
    }
}

// ── BaridiMob dialog ─────────────────────────────────────────────────────────

@Composable
private fun BaridiMobDialog(
    plan: RafiqPlan,
    session: CheckoutSessionResponse,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    val ref = "RAF-${session.sessionId.takeLast(6).uppercase()}"
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White
    ) {
        Column(modifier = Modifier.padding(0.dp)) {

            // Header — Algérie Poste green gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFF1B5E20), Color(0xFF388E3C))),
                        RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    )
                    .padding(18.dp)
            ) {
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                    Text("📱 بريدي موب", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Text("Algérie Poste — Paiement Mobile", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                }
            }

            Column(modifier = Modifier.padding(18.dp)) {

                // Steps
                Text(
                    text = "خطوات الدفع عبر بريدي موب:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B5E20),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )
                Spacer(modifier = Modifier.height(12.dp))

                listOf(
                    "1" to "افتح تطبيق بريدي موب على هاتفك",
                    "2" to "اختر: دفع الفواتير والخدمات",
                    "3" to "اختر: خدمات أخرى ← رفيق للتعلم"
                ).forEach { (num, text) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = text,
                            fontSize = 12.sp,
                            color = Color(0xFF334155),
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .background(Color(0xFF1B5E20), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(num, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Payment details card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9)),
                    border = BorderStroke(1.dp, Color(0xFFA5D6A7))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        PaymentDetailRow("رقم CCP المتلقي", "00799-63 / 45 — Clé 85")
                        PaymentDetailRow("المبلغ المستحق", "${plan.priceDzd.toInt()} دج")
                        PaymentDetailRow("مرجع الدفع (إلزامي)", ref)
                        PaymentDetailRow("الباقة", plan.nameAr)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "⚠️ يُرجى إدخال المرجع $ref حرفياً حتى يُفعَّل اشتراكك تلقائياً.",
                    fontSize = 10.sp,
                    color = Color(0xFF795548),
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth(),
                    lineHeight = 15.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onConfirm,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("✅ تأكيد — لقد أتممت الدفع عبر بريدي موب", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(modifier = Modifier.height(4.dp))
                TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                    Text("إلغاء ❌", fontSize = 11.sp, color = Color(0xFF94A3B8))
                }
            }
        }
    }
}

// ── CCP dialog ───────────────────────────────────────────────────────────────

@Composable
private fun CcpDialog(
    plan: RafiqPlan,
    session: CheckoutSessionResponse,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    val ref = "RAF-CCP-${session.sessionId.takeLast(6).uppercase()}"
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White
    ) {
        Column(modifier = Modifier.padding(0.dp)) {

            // Header — CCP postal brown
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFF4E342E), Color(0xFF6D4C41))),
                        RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    )
                    .padding(18.dp)
            ) {
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                    Text("🏦 حوالة بريدية CCP", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Text("Compte Chèques Postaux — Algérie Poste", fontSize = 10.sp, color = Color.White.copy(alpha = 0.8f))
                }
            }

            Column(modifier = Modifier.padding(18.dp)) {

                Text(
                    text = "تفاصيل الحوالة البريدية:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4E342E),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Bordereau-style card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                    border = BorderStroke(1.5.dp, Color(0xFFFFCC80))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Bordereau header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "بطاقة الإيداع البريدي",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4E342E)
                            )
                        }
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = Color(0xFFFFCC80)
                        )
                        PaymentDetailRow("رقم حساب المستفيد (CCP)", "00799-63")
                        PaymentDetailRow("المفتاح (Clé)", "85")
                        PaymentDetailRow("اسم المستفيد", "RAFIQ LEARNING SARL")
                        PaymentDetailRow("ولاية", "الجزائر العاصمة")
                        PaymentDetailRow("المبلغ بالأرقام", "${plan.priceDzd.toInt()} دج")
                        PaymentDetailRow(
                            "المبلغ بالحروف",
                            amountInWords(plan.priceDzd.toInt())
                        )
                        PaymentDetailRow("المرجع (إلزامي في الخانة الملاحظات)", ref)
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = Color(0xFFFFCC80)
                        )
                        Text(
                            text = "يُقدَّم هذا الإيداع في أي مكتب بريد عبر الوطن. احتفظ بالوصل الأصلي.",
                            fontSize = 9.sp,
                            color = Color(0xFF795548),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                            lineHeight = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onConfirm,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4E342E)),
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("✅ تأكيد — لقد أودعت المبلغ في مكتب البريد", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(modifier = Modifier.height(4.dp))
                TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                    Text("إلغاء ❌", fontSize = 11.sp, color = Color(0xFF94A3B8))
                }
            }
        }
    }
}

// ── SATIM/Edahabia/CIB dialog ─────────────────────────────────────────────────

@Composable
private fun SatimDialog(
    plan: RafiqPlan,
    session: CheckoutSessionResponse,
    method: PaymentMethod,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(2.dp, method.color)
    ) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {

            // SSL URL bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF1F8E9), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "https://gateway.satim-poste.dz",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "بوابة الدفع الإلكتروني ${method.emoji} ${method.label}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = method.color,
                textAlign = TextAlign.Center
            )
            Text(
                text = "شبكة SATIM — Algérie Poste",
                fontSize = 10.sp,
                color = Color(0xFF64748B),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.End) {
                    PaymentDetailRow("الباقة المختارة", plan.nameAr)
                    PaymentDetailRow("المبلغ المستحق", "${plan.priceDzd.toInt()} دج/شهرياً")
                    PaymentDetailRow("كود الجلسة", session.sessionId)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "⚠️ لا يطلب رفيق تفاصيل كرتك. يُولَّد رمز دفع وحيد الاستخدام ويُرسَل للبوابة البنكية عبر SATIM.",
                fontSize = 10.sp,
                color = Color(0xFF795548),
                textAlign = TextAlign.Center,
                lineHeight = 15.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = method.color),
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("موافقة وتفويض الدفع (OTP) ✅", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Spacer(modifier = Modifier.height(4.dp))
            TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                Text("إلغاء المعاملة ❌", fontSize = 11.sp, color = Color(0xFF94A3B8))
            }
        }
    }
}

// ── Shared helpers ────────────────────────────────────────────────────────────

@Composable
private fun PaymentDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = value,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF1E293B),
            textAlign = TextAlign.Start,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "$label:",
            fontSize = 11.sp,
            color = Color(0xFF64748B),
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

private fun planDescription(plan: RafiqPlan): String = when (plan) {
    RafiqPlan.PREMIUM_PARENT      -> "متابعة ذكية لطفل واحد مع تقارير LearningDNA"
    RafiqPlan.FAMILY_PLAN         -> "تحليل متقدم لجميع الأبناء في ملف موحد"
    RafiqPlan.EXAM_BOOSTER        -> "اختبارات مكثفة وبصمة DNA تفصيلية"
    RafiqPlan.RAFIQ_SCHOOL        -> "لوحة تحكم مدرسية متكاملة"
    RafiqPlan.RAFIQ_SUPPORT_CENTER -> "منصة مراكز المذاكرة الذكية"
    else                          -> ""
}

private fun amountInWords(amount: Int): String = when (amount) {
    800  -> "ثمانمائة دينار جزائري"
    1500 -> "ألف وخمسمائة دينار جزائري"
    500  -> "خمسمائة دينار جزائري"
    5000 -> "خمسة آلاف دينار جزائري"
    8000 -> "ثمانية آلاف دينار جزائري"
    else -> "$amount دينار جزائري"
}
