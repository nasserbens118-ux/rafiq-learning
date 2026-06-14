package com.example.ui.screens.student

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.RafiqTtsManager

data class CognitiveDictationChallenge(
    val id: String,
    val phraseToRead: String, // What's pronounced
    val expectedFusha: String, // Unified modern standard Arabic
    val targetConcept: String,
    val hintText: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressiveDictationPanel(
    modifier: Modifier = Modifier
) {
    val challenges = remember {
        listOf(
            CognitiveDictationChallenge(
                id = "dict_1",
                phraseToRead = "ذَهَبْتُ إِلَى الْمَدْرَسَةِ بِالسَّيَّارَةِ",
                expectedFusha = "ذهبت إلى المدرسة بالسيارة",
                targetConcept = "كتابة الحروف المتقاربة واللام الشمسية",
                hintText = "انطق بهدوء واكتب جملتك الكاملة مع مراعاة أل التعريف والتاء"
            ),
            CognitiveDictationChallenge(
                id = "dict_2",
                phraseToRead = "أَكْتُبُ الدَّرْسَ بِالْقَلَمِ عَلَى الْكُرَّاسِ",
                expectedFusha = "أكتب الدرس بالقلم على الكراس",
                targetConcept = "حروف الجر المتصلة (بالقلم) وتثبيت الكلمات المشكولة",
                hintText = "تنبه لحرف الباء الملتصق بالاسم المفرد"
            ),
            CognitiveDictationChallenge(
                id = "dict_3",
                phraseToRead = "أُحِبُّ مَدِينَةَ الْجَزَائِرِ الْجَمِيلَةِ",
                expectedFusha = "أحب مدينة الجزائر الجميلة",
                targetConcept = "تفريق الهمزة المتوسطة في الاسم العلمي الوطني والصفة المربوطة",
                hintText = "كلمة الجزائر تُكتب بـ همزة على النبرة"
            )
        )
    }

    var currentChallengeIndex by remember { mutableStateOf(0) }
    var inputSentence by remember { mutableStateOf("") }
    var feedbackType by remember { mutableStateOf<String?>(null) } // "pure_fusha", "darja_mix", "french_mix", "partial_error"
    var feedbackMessage by remember { mutableStateOf("") }
    var suggestedCorrection by remember { mutableStateOf("") }
    var showEvaluationResult by remember { mutableStateOf(false) }

    val activeChallenge = challenges[currentChallengeIndex]

    // Local cognitive rule-based engine calibrated for Algerian primary school interferences (Darja, French)
    fun evaluateCognitiveInput(input: String) {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return

        val normalizedInput = trimmed.lowercase()

        // 1. Check for French / Francophone interferences (e.g., école, stylo, voiture, taxi, l'ecole, etc.)
        val hasFrenchInterference = normalizedInput.contains("ecole") || 
                                    normalizedInput.contains("école") ||
                                    normalizedInput.contains("stylo") ||
                                    normalizedInput.contains("voiture") ||
                                    normalizedInput.contains("ستيلو") ||
                                    normalizedInput.contains("طوموبيل") ||
                                    normalizedInput.contains("لوطو") ||
                                    normalizedInput.contains("ليكول") ||
                                    normalizedInput.contains("طاسي") ||
                                    normalizedInput.contains("taxi") ||
                                    normalizedInput.contains("باص") ||
                                    normalizedInput.contains("بوس") ||
                                    normalizedInput.contains("bus")

        // 2. Check for Algerian Darja idioms (e.g. واش، دير، ديرت، حاب، حابة، راني، كيفاش، مليح، بزاف، شفت، هدرت)
        val hasDarjaInterference = normalizedInput.contains("واش") ||
                                   normalizedInput.contains("دير") ||
                                   normalizedInput.contains("راني") ||
                                   normalizedInput.contains("حاب") ||
                                   normalizedInput.contains("حابة") ||
                                   normalizedInput.contains("كيفاش") ||
                                   normalizedInput.contains("مليح") ||
                                   normalizedInput.contains("بزاف") ||
                                   normalizedInput.contains("شفت") ||
                                   normalizedInput.contains("هدرت") ||
                                   normalizedInput.contains("درت") ||
                                   normalizedInput.contains("تمشي")

        // 3. Perfect standard Fusha match
        // Strip punctuation/diacritics for approximate evaluation sanity
        fun stripArabicDiacritics(text: String): String {
            return text.replace(Regex("[\\u064B-\\u0652\\u0640]"), "")
                .replace("أ", "ا")
                .replace("إ", "ا")
                .replace("آ", "ا")
                .replace("ة", "ه")
                .trim()
        }

        val cleanExpected = stripArabicDiacritics(activeChallenge.expectedFusha).replace(" ", "")
        val cleanInput = stripArabicDiacritics(trimmed).replace(" ", "")

        when {
            cleanInput == cleanExpected -> {
                feedbackType = "pure_fusha"
                feedbackMessage = "ما شاء الله! قمة في الروعة والإتقان الإملائي الجزائري! كتبت الفصحى بشكل سليم دون تعثر وبخطٍ ومخارج حروف واثقة وممتازة! 🌟🏆"
                suggestedCorrection = activeChallenge.expectedFusha
            }
            hasFrenchInterference -> {
                feedbackType = "french_mix"
                feedbackMessage = "محاولة رائعة وجريئة! لقد وظفت كلمةً فرنسية مألوفة أو معربة (مثل: ستيلو، طوموبيل، ليكول)! نحن فخورون بشجاعتك ولغتك المزدوجة، دعنا نخطو معاً نحو الفصحى المقابلة لتكسب الرصيد الكامل 📖💪"
                // Construct positive transformation output
                suggestedCorrection = activeChallenge.expectedFusha
            }
            hasDarjaInterference -> {
                feedbackType = "darja_mix"
                feedbackMessage = "يا لك من طفل ذكي! كتابتك تعبر عن طلاقتك اليومية بالدارجة الجزائرية الجميلة. ولكن في دفاتر التربية والامتحانات الرسمية، نود تحويلها بلطف وبطريقة مشجعة إلى الفصحى البديعة. انظر كيف تصبح الجملة أجمل وأوضح!"
                suggestedCorrection = activeChallenge.expectedFusha
            }
            else -> {
                feedbackType = "partial_error"
                feedbackMessage = "أنت قريب جداً يا بطل! هناك فقط حرف أو تاء تحتاج إلى تثبيت هادئ وتجنب التسرع. تتبع نطق الكلمات المسموعة واكتشف الفرق البصري الرائع!"
                suggestedCorrection = activeChallenge.expectedFusha
            }
        }
        showEvaluationResult = true
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Title Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Challenge indicator badge
                Box(
                    modifier = Modifier
                        .background(Color(0xFFFFECE5), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "التحدي ${currentChallengeIndex + 1} من ${challenges.size}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF4511E)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "✍️ لوحة الإملاء التدريجي والمطابقة الصوتية 🇩🇿",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = "جسر لغوي لتثبيت الفصحى بذكاء وقبول لغوي متعاطف مع التلميذ",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.End
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = Color(0xFFF1F5F9))
            Spacer(modifier = Modifier.height(12.dp))

            // Pronunciation / Sound block
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFFFCCBC)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7F5))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // HD TTS Pronunciation trigger
                    Button(
                        onClick = { RafiqTtsManager.speak(activeChallenge.phraseToRead) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF4511E),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🔊 اسمع الإملاء", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.weight(1f).padding(start = 12.dp)
                    ) {
                        Text(
                            text = "المفهوم: ${activeChallenge.targetConcept}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF4511E)
                        )
                        Text(
                            text = "اضغط على زر الاستماع بوضوح ثم اكتب الكلمات المقروءة بدقة وببطء:",
                            fontSize = 11.sp,
                            color = Color(0xFF475569),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Hint Text
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = activeChallenge.hintText,
                    fontSize = 11.sp,
                    color = Color(0xFF0D9488),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "مساعد بيداغوجي",
                    tint = Color(0xFF0D9488),
                    modifier = Modifier.size(14.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Input Field (Saisie Libre)
            TextField(
                value = inputSentence,
                onValueChange = { inputSentence = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(14.dp)),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF8FAFC),
                    unfocusedContainerColor = Color(0xFFF8FAFC),
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                ),
                placeholder = {
                    Text(
                        text = "اكتب الجملة هنا باللغة العربية المستمعة...",
                        fontSize = 13.sp,
                        color = Color(0xFF94A3B8),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                },
                textStyle = LocalTextStyle.current.copy(
                    textAlign = TextAlign.End,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                ),
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { evaluateCognitiveInput(inputSentence) }),
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Clear / Try again
                OutlinedButton(
                    onClick = {
                        inputSentence = ""
                        showEvaluationResult = false
                        feedbackType = null
                    },
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "مسح", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("إعادة مسح الكلمات", fontSize = 11.sp)
                    }
                }

                // Check answer
                Button(
                    onClick = { evaluateCognitiveInput(inputSentence) },
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF009688))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "تصحيح", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("رصد وتصحيح الإملاء", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Results UI area
            AnimatedVisibility(
                visible = showEvaluationResult,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    val boxColor = when (feedbackType) {
                        "pure_fusha" -> Color(0xFFE0F2F1) // Teal
                        "french_mix" -> Color(0xFFFFF8E1) // Soft Yellow/Orange (inclusive)
                        "darja_mix" -> Color(0xFFE8F5E9)  // Soft Green (positive transition)
                        else -> Color(0xFFFCE4E4)         // Pinkish soft alert
                    }

                    val borderColor = when (feedbackType) {
                        "pure_fusha" -> Color(0xFF009688)
                        "french_mix" -> Color(0xFFFFB300)
                        "darja_mix" -> Color(0xFF4CAF50)
                        else -> Color(0xFFE53935)
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, borderColor),
                        colors = CardDefaults.cardColors(containerColor = boxColor)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // Header banner
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val badgeText = when (feedbackType) {
                                    "pure_fusha" -> "امتياز فصيح كامل! 🏆"
                                    "french_mix" -> "جسر ذكي: تعريب وتداخل لغوي مقبول 🧡"
                                    "darja_mix" -> "مرح لغوي: قبول تعبير الطفل الدارج 💚"
                                    else -> "مساعدة مفاهيمية ميسرة 💡"
                                }
                                Box(
                                    modifier = Modifier
                                        .background(Color.White, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = badgeText,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = borderColor
                                    )
                                }

                                Text(
                                    text = "التقييم البيداغوجي الحنون للخطأ 🧸",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = feedbackMessage,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = Color(0xFF334155),
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = Color.White.copy(alpha = 0.6f))
                            Spacer(modifier = Modifier.height(10.dp))

                            // Draw corrective transition panel
                            Text(
                                text = "طريقة الكتابة المقترحة بالفصحى المعيارية:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF475569),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.End
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            // Highlighted target text block with listen support as well!
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { RafiqTtsManager.speak(suggestedCorrection) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Text("🔊", fontSize = 12.sp)
                                    }

                                    Text(
                                        text = suggestedCorrection,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F172A),
                                        textAlign = TextAlign.End
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Next challenge triggering link button
                            if (currentChallengeIndex < challenges.size - 1) {
                                Button(
                                    onClick = {
                                        currentChallengeIndex++
                                        inputSentence = ""
                                        showEvaluationResult = false
                                        feedbackType = null
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF4511E)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.align(Alignment.End).height(32.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                ) {
                                    Text("الانتقال للإملاء التالي 🚀", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFFFECE5), RoundedCornerShape(10.dp))
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "⚡ أحسنت! أكملت كافة مستويات تحدي المطابقة الإملائية لليوم وزاد رصيدك في الـ DNA للامتياز للفصحى!",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFB71C1C),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
