package com.example.ui.screens.student

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StudentProfile
import com.example.ui.components.RafiqTtsManager

data class MultilingualWord(
    val id: String,
    val french: String,
    val english: String,
    val arabic: String,
    val tamazight: String,
    val phoneticFr: String,
    val phoneticEn: String,
    val phoneticTamazight: String,
    val emoji: String,
    val culturalFact: String
)

@Composable
fun MultilingualWordsPanel(
    profile: StudentProfile,
    onAddPoints: (Int) -> Unit = {}
) {
    // 1. Cultural Words Pool
    val wordsList = remember {
        listOf(
            MultilingualWord(
                id = "sun",
                french = "Soleil",
                english = "Sun",
                arabic = "شمس",
                tamazight = "Tafukt",
                phoneticFr = "Sol-ey",
                phoneticEn = "San",
                phoneticTamazight = "Ta-fookt",
                emoji = "☀️",
                culturalFact = "تشرق شمس الجزائر الدافئة على الكثبان الرملية الذهبية في تاغيت والصحراء الكبرى الشاسعة! 🇩🇿"
            ),
            MultilingualWord(
                id = "date",
                french = "Datte",
                english = "Date",
                arabic = "تمر",
                tamazight = "Taini",
                phoneticFr = "Dat",
                phoneticEn = "Deyt",
                phoneticTamazight = "Ta-ee-nee",
                emoji = "🌴",
                culturalFact = "دجلة نور الجزائرية هي ملكة التمور العالمية في واحات طولقة وبسكرة الخلابة! 🍯"
            ),
            MultilingualWord(
                id = "camel",
                french = "Chameau",
                english = "Camel",
                arabic = "جمل",
                tamazight = "Amis",
                phoneticFr = "Sha-mo",
                phoneticEn = "Ka-mel",
                phoneticTamazight = "A-mees",
                emoji = "🐫",
                culturalFact = "سفينة الصحراء الصبورة مرافقة الطوارق الأحرار في جبال الهقار الشامخة والطاسيلي! 🏜️"
            ),
            MultilingualWord(
                id = "couscous",
                french = "Couscous",
                english = "Couscous",
                arabic = "كسكس",
                tamazight = "Seksu",
                phoneticFr = "Koos-koos",
                phoneticEn = "Koos-koos",
                phoneticTamazight = "Sek-soo",
                emoji = "🍛",
                culturalFact = "طبقنا الوطني العريق الضارب في التاريخ، رمز اللمة العائلية وصنف معتمد عالمياً في التراث الإنساني! 🌟"
            ),
            MultilingualWord(
                id = "olive",
                french = "Olivier",
                english = "Olive Tree",
                arabic = "شجرة زيتون",
                tamazight = "Tazemmurt",
                phoneticFr = "O-lee-vee-ey",
                phoneticEn = "O-liv tree",
                phoneticTamazight = "Ta-zem-moort",
                emoji = "🫒",
                culturalFact = "أشجار الزيتون في جبال جرجرة الشامخة بالقبائل ترمز للأصالة والصمود والسلام الدائم! 🏔️"
            ),
            MultilingualWord(
                id = "boat",
                french = "Bateau",
                english = "Boat",
                arabic = "قارب",
                tamazight = "Aghrrabu",
                phoneticFr = "Ba-to",
                phoneticEn = "Bowt",
                phoneticTamazight = "Agh-ra-boo",
                emoji = "⛵",
                culturalFact = "قوارب صيد السردين الجزائرية في عوانة، بجاية والمرسى الكبير تعانق مياه بحرنا الجميل! 🌊"
            )
        )
    }

    var activeWordIndex by remember { mutableStateOf(0) }
    val activeWord = wordsList[activeWordIndex]

    // 2. Mascot Lino customization accessories
    var unlockedAccessories by remember { mutableStateOf(setOf<String>()) }
    var equippedAccessory by remember { mutableStateOf<String?>(null) }
    var linoSpeechBubble by remember { mutableStateOf("أهلاً بك يا بطل! أنا صديقك لينو فَنك الصحراء، دعنا نكتشف لغات بلدنا والترجمة معاً! 🦊") }

    // Accessories info
    val accessoriesList = remember {
        listOf(
            Triple("chechia", "الشاشية التقليدية 🔴", 40),
            Triple("glasses", "النظارات الذكية 👓", 60),
            Triple("scarf", "وشاح المنتخب الوطني 🇩🇿", 80),
            Triple("crown", "تاج المتفوقين الذهبي 👑", 120)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        // --- SECTION 1: Mascot Lino Customization Section ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)),
            border = BorderStroke(1.2.dp, Color(0xFFFFEDD5)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFEE2E2), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "صديقك التفاعلي 🦊",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC2410C)
                        )
                    }
                    Text(
                        text = "لينو الفَنك الجزائري الذكي Lino 🦊✨",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF431407)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Mascot Visual & Speech Bubble
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Chat speech bubble
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFFFE4E6))
                    ) {
                        Text(
                            text = linoSpeechBubble,
                            fontSize = 12.sp,
                            color = Color(0xFF374151),
                            modifier = Modifier.padding(12.dp),
                            textAlign = TextAlign.End,
                            lineHeight = 18.sp
                        )
                    }

                    // Mascot Drawing with overlapping accessories
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .background(Color.White, CircleShape)
                            .border(2.dp, Color(0xFFFFD3C4), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        // The base cute Fennec mascot
                        Text(
                            text = "🦊",
                            fontSize = 54.sp,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        // Unlocked items layered on top
                        when (equippedAccessory) {
                            "chechia" -> {
                                Text(
                                    text = "🔴",
                                    fontSize = 18.sp,
                                    modifier = Modifier.offset(y = (-32).dp, x = 0.dp)
                                )
                            }
                            "glasses" -> {
                                Text(
                                    text = "👓",
                                    fontSize = 20.sp,
                                    modifier = Modifier.offset(y = 2.dp, x = 0.dp)
                                )
                            }
                            "scarf" -> {
                                Text(
                                    text = "🧣",
                                    fontSize = 22.sp,
                                    modifier = Modifier.offset(y = 26.dp, x = 0.dp)
                                )
                            }
                            "crown" -> {
                                Text(
                                    text = "👑",
                                    fontSize = 22.sp,
                                    modifier = Modifier.offset(y = (-36).dp, x = 0.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Customization controls
                Text(
                    text = "قم بإلباس لينو أكسسوارات مميزة بنقاطك (مخزن الجوائز):",
                    fontSize = 11.sp,
                    color = Color(0xFF7C2D12),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    accessoriesList.forEach { (key, name, cost) ->
                        val isUnlocked = unlockedAccessories.contains(key)
                        val isEquipped = equippedAccessory == key

                        Button(
                            onClick = {
                                if (isUnlocked) {
                                    if (isEquipped) {
                                        equippedAccessory = null // un-equip
                                        linoSpeechBubble = "أه، نزعت الأكسسوار! شكراً لاهتمامك على كل حال يا صديقي المميز 🦊"
                                    } else {
                                        equippedAccessory = key
                                        linoSpeechBubble = "ياسلااام! أبدو رائعاً جداً بـ $name! يعجبني هذا الزيّ كثيراً 🥳⭐"
                                    }
                                } else {
                                    if (profile.score >= cost) {
                                        onAddPoints(-cost) // spend points
                                        unlockedAccessories = unlockedAccessories + key
                                        equippedAccessory = key
                                        linoSpeechBubble = "رااائع! قمت بفتح $name بنقاطك! أنا ممتن لك وسماعك رفيق طريقي البطل! 🎉🇩🇿"
                                    } else {
                                        linoSpeechBubble = "تحتاج لتجمع المزيد من النجوم لفتح $name! يتبقى لك ${cost - profile.score} نجمة 🌟"
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isEquipped) Color(0xFFF4511E) else if (isUnlocked) Color(0xFFFFE4E6) else Color(0xFFE2E8F0),
                                contentColor = if (isEquipped) Color.White else if (isUnlocked) Color(0xFF9E1A1A) else Color(0xFF64748B)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = name.take(2), // just first emoji
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = if (isUnlocked) (if (isEquipped) "مرتدى" else "البس") else "$cost ⭐",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- SECTION 2: Multilingual Simultaneous Learning "Mot en 4 langues" ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.2.dp, Color(0xFFE2E8F0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                // Header of vocabulary
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFE0F2F1), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "نطاق plurilingue 🌟",
                            fontSize = 11.sp,
                            color = Color(0xFF00796B),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "📚 الكلمة في 4 لغات تزامناً (Mot en 4 Langues):",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "تعلم لغات العالم الأوسع واللغات المكونة لشخصيتنا الجزائرية دفعة واحدة شفوياً وبصرياً! 🇩🇿:",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Words Navigation Bar
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    reverseLayout = true
                ) {
                    items(wordsList.size) { index ->
                        val word = wordsList[index]
                        val isActive = index == activeWordIndex
                        Button(
                            onClick = {
                                activeWordIndex = index
                                linoSpeechBubble = "هذه كلمة [${word.arabic}]. دعنا نضغط على مكبرات الصوت لسماع نطقها باللغات الأربع! 🔊💡"
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isActive) Color(0xFFF4511E) else Color(0xFFF1F5F9),
                                contentColor = if (isActive) Color.White else Color(0xFF475569)
                            ),
                            border = BorderStroke(1.dp, if (isActive) Color(0xFFD84315) else Color(0xFFE2E8F0)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(word.arabic, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(word.emoji, fontSize = 12.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Big Visual Word Card Area
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFCF8F7)),
                    border = BorderStroke(1.dp, Color(0xFFFFECE5))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Giant illustration emoji
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .background(Color.White, CircleShape)
                                .border(1.5.dp, Color(0xFFFFC5B3), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(activeWord.emoji, fontSize = 52.sp)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Four languages simultaneous grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Column 1: FR & EN
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                // FR
                                LanguageRowCard(
                                    flag = "🇫🇷",
                                    label = "Français",
                                    wordText = activeWord.french,
                                    phonetic = activeWord.phoneticFr,
                                    colorAccent = Color(0xFF1D4ED8),
                                    onPlay = { RafiqTtsManager.speak(activeWord.french, "fr") }
                                )

                                // EN
                                LanguageRowCard(
                                    flag = "🇬🇧",
                                    label = "English",
                                    wordText = activeWord.english,
                                    phonetic = activeWord.phoneticEn,
                                    colorAccent = Color(0xFF047857),
                                    onPlay = { RafiqTtsManager.speak(activeWord.english, "en") }
                                )
                            }

                            // Column 2: AR & Tamazight
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                // AR
                                LanguageRowCard(
                                    flag = "🇩🇿",
                                    label = "العربية",
                                    wordText = activeWord.arabic,
                                    phonetic = "",
                                    colorAccent = Color(0xFFD97706),
                                    onPlay = { RafiqTtsManager.speak(activeWord.arabic, "ar") }
                                )

                                // Tamazight (Algerian identity)
                                LanguageRowCard(
                                    flag = "ⵣ",
                                    label = "Tamazight (تيفيناغ)",
                                    wordText = activeWord.tamazight,
                                    phonetic = activeWord.phoneticTamazight,
                                    colorAccent = Color(0xFF7C3AED),
                                    onPlay = { RafiqTtsManager.speak(activeWord.tamazight, "fr") } // falls back gracefully onto Berber Latin pronunciation
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Cultural & Geographic Algerian Fact
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFFF7ED), RoundedCornerShape(14.dp))
                                .border(1.dp, Color(0xFFFFEDD5), RoundedCornerShape(14.dp))
                                .padding(12.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "💡 معلومات ثقافية وجغرافية جزائرية:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFD84315),
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = activeWord.culturalFact,
                                    fontSize = 11.sp,
                                    color = Color(0xFF5C3317),
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth(),
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Vocab Mini Quiz Challenge
                MultilingualQuizModule(activeWord = activeWord, onAddPoints = onAddPoints)
            }
        }
    }
}

@Composable
fun LanguageRowCard(
    flag: String,
    label: String,
    wordText: String,
    phonetic: String,
    colorAccent: Color,
    onPlay: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, colorAccent.copy(alpha = 0.2f)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPlay,
                    modifier = Modifier
                        .size(28.dp)
                        .background(colorAccent.copy(alpha = 0.1f), CircleShape)
                ) {
                    Text("🔊", fontSize = 12.sp)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = label,
                        fontSize = 9.sp,
                        color = Color(0xFF64748B),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(flag, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = wordText,
                fontSize = 14.sp,
                color = colorAccent,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            if (phonetic.isNotEmpty()) {
                Text(
                    text = "[ $phonetic ]",
                    fontSize = 9.sp,
                    color = Color(0xFF94A3B8),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
fun MultilingualQuizModule(
    activeWord: MultilingualWord,
    onAddPoints: (Int) -> Unit
) {
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var resultMessage by remember { mutableStateOf<String?>(null) }
    var hasScoredPoints by remember { mutableStateOf(false) }

    // Generates static custom question options for matching quiz
    val quizPair = remember(activeWord) {
        val correctAnswer = activeWord.tamazight
        val distractors = when (activeWord.id) {
            "sun" -> listOf("Taini", "Amis")
            "date" -> listOf("Seksu", "Tafukt")
            "camel" -> listOf("Aghrrabu", "Tazemmurt")
            "couscous" -> listOf("Taini", "Amis")
            "olive" -> listOf("Tafukt", "Aghrrabu")
            else -> listOf("Tazemmurt", "Tafukt")
        }
        (distractors + correctAnswer).shuffled()
    }

    LaunchedEffect(activeWord) {
        selectedOption = null
        resultMessage = null
        hasScoredPoints = false
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEEF2F6)),
        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "🎮 تحدي الكلمات القصير ومطابقتها بالتامازيغت:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "ما هو المقابل الصحيح لكلمة ( ${activeWord.arabic} / ${activeWord.french} ) بلغة تمازيغت الجزائريين الشامخة؟",
                fontSize = 11.sp,
                color = Color(0xFF334155),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quizPair.forEach { option ->
                    val isSelected = selectedOption == option
                    val isCorrect = option == activeWord.tamazight
                    val showGreen = selectedOption != null && isCorrect
                    val showRed = isSelected && !isCorrect

                    Button(
                        onClick = {
                            if (selectedOption == null) {
                                selectedOption = option
                                if (isCorrect) {
                                    resultMessage = "صحييييح! رائع جداً، أحسنت يا بطل! لغتك وذاكرتك ممتازة! 🎉🌟 (+15 نقطة)"
                                    if (!hasScoredPoints) {
                                        onAddPoints(15)
                                        hasScoredPoints = true
                                    }
                                } else {
                                    resultMessage = "محاولة رائعة ولكنها خاطئة! الجواب الصحيح هو ${activeWord.tamazight}. واصل المحاولة! 💪✨"
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                showGreen -> Color(0xFF10B981)
                                showRed -> Color(0xFFEF4444)
                                isSelected -> Color(0xFF475569)
                                else -> Color.White
                            },
                            contentColor = if (selectedOption != null && (isCorrect || isSelected)) Color.White else Color(0xFF334155)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(option, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            AnimatedVisibility(visible = resultMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = resultMessage ?: "",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedOption == activeWord.tamazight) Color(0xFF047857) else Color(0xFFB91C1C),
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
