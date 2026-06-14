package com.example.ui.screens.teacher

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Data structures for representing Algerian National Curriculum Map
data class CompetencyItem(
    val id: String,
    val category: String, // e.g. "فهم المنطوق", "القواعد النحوية", "الأنشطة العددية"
    val description: String,
    val officialCode: String // e.g., "ك.م.أ 1.2"
)

data class CurriculumLevelData(
    val levelName: String, // 1AP to 5AP
    val trimesters: Map<Int, List<CompetencyItem>> // 1st, 2nd, 3rd
)

@Composable
fun AlgerianCurriculumPanel(
    modifier: Modifier = Modifier
) {
    // 1. Hardcoded high-fidelity curriculum database aligned with official Algerian National Curriculum taxonomy (1AP to 5AP, Tri 1-3)
    val curriculumMap = remember {
        listOf(
            CurriculumLevelData(
                levelName = "السنة الأولى ابتدائي (1AP)",
                trimesters = mapOf(
                    1 to listOf(
                        CompetencyItem("1ap_t1_ar_1", "فهم المنطوق والتعبير الشفوي", "التواصل الشفوي البسيط والتعبير عن الذات بالاستعانة بالصور والمجسمات", "ت.ش 1.1"),
                        CompetencyItem("1ap_t1_ar_2", "القراءة والكتابة", "التعرّف البصري والسمعي على الحروف الأساسية (الميم، الباء، التاء، الدال) ورسمها", "ق.ك 1.1"),
                        CompetencyItem("1ap_t1_ma_1", "الأنشطة العددية", "خط الأعداد والمقارنة بين المجموعات الصغيرة والاستعمال الأولي للأعداد من 1 إلى 9", "أ.ع 1.1"),
                        CompetencyItem("1ap_t1_ma_2", "الأنشطة الهندسية والقياس", "التموقع في الفضاء (فوق، تحت، أمام، وراء، يمين، يسار)", "أ.هـ 1.1")
                    ),
                    2 to listOf(
                        CompetencyItem("1ap_t2_ar_1", "فهم المنطوق والتعبير الشفوي", "توظيف الصيغ الأساسية (هذا، هذه، هنا، هناك، أنا، نحن) في جمل حوارية قصيرة", "ت.ش 1.2"),
                        CompetencyItem("1ap_t2_ar_2", "القراءة والكتابة", "التهجئة الفونولوجية للمقاطع الصوتية الثنائية وقراءة الكلمات البسيطة المكونة من ثلاثة أحرف", "ق.ك 1.2"),
                        CompetencyItem("1ap_t2_ma_1", "الأنشطة العددية", "حساب وجمع الأعداد الأصغر من 20 (استعمال مكملات العشرة والمحسوس البصري)", "أ.ع 1.2"),
                        CompetencyItem("1ap_t2_ma_2", "الأنشطة الهندسية والقياس", "رسم الخطوط المفتوحة والمغلقة واستعمال المسطرة لربط نقطتين", "أ.هـ 1.2")
                    ),
                    3 to listOf(
                        CompetencyItem("1ap_t3_ar_1", "فهم المنطوق والتعبير الشفوي", "بناء جمل سردية بسيطة اعتماداً على مشاهد ومحاكاة مواقف حوارية مألوفة", "ت.ش 1.3"),
                        CompetencyItem("1ap_t3_ar_2", "القراءة والكتابة والخط", "قراءة جمل بسيطة مسترسلة مع إنتاج نصوص بخط الرقعة الواضح ومراعاة اتجاه الحروف", "ق.ك 1.3"),
                        CompetencyItem("1ap_t3_ma_1", "الأنشطة العددية", "التعامل مع الأعداد حتى 99 والجمع البسيط بوضع العملية العمودية دون استعارة وثغرة الترتيب", "أ.ع 1.3"),
                        CompetencyItem("1ap_t3_ma_2", "الأنشطة الهندسية والقياس", "استعمال الوحدات المألوفة لمقارنة الأطوال والتعرف على الأشكال المألوفة كالمربع والمثلث", "أ.هـ 1.3")
                    )
                )
            ),
            CurriculumLevelData(
                levelName = "السنة الثانية ابتدائي (2AP)",
                trimesters = mapOf(
                    1 to listOf(
                        CompetencyItem("2ap_t1_ar_1", "فهم المنطوق والتعبير الشفوي", "الاستماع الواعي وتوظيف ضمائر الرفع المنفصلة واستعمال التراكيب الزمنية (اليوم، الأمس، غداً)", "ت.ش 2.1"),
                        CompetencyItem("2ap_t1_ar_2", "فهم المكتوب والإنتاج", "قراءة نصوص قصيرة مشكولة واستخراج الفكرة العامة بكلمات متعلم بسيطة", "ق.ك 2.1"),
                        CompetencyItem("2ap_t1_ma_1", "الأنشطة العددية", "حساب مجموع فرقين وتجاوز الأعداد المئوية وتثبيت مراتب الآحاد والعشرات", "أ.ع 2.1"),
                        CompetencyItem("2ap_t1_ma_2", "الأنشطة الهندسية والقياس", "التعرف على استقامة نقاط على شريط ورقي واستعمال المتر البسيط للمقارنة", "أ.هـ 2.1")
                    ),
                    2 to listOf(
                        CompetencyItem("2ap_t2_ar_1", "فهم المنطوق والتعبير الشفوي", "صياغة جمل استفهامية وتوظيف أدوات الاستفهام (من، ماذا، كم، متى، أين) بنبرة صحيحة", "ت.ش 2.2"),
                        CompetencyItem("2ap_t2_ar_2", "فهم المكتوب والإنتاج", "إتقان كتابة التاء المفتوحة في الأفعال والتاء المربوطة في الأسماء المؤنثة المفردة", "ق.ك 2.2"),
                        CompetencyItem("2ap_t2_ma_1", "الأنشطة العددية", "مفهوم عملية الضرب (الجمع المتكرر) وبناء جدول الضرب لـ 2 و 5 و 10", "أ.ع 2.2"),
                        CompetencyItem("2ap_t2_ma_2", "الأنشطة الهندسية والقياس", "رسم المستطيل والمربع وتحديد زوايا قائمة باستعمال أداة الكوس الورقية المعيرة", "أ.هـ 2.2")
                    ),
                    3 to listOf(
                        CompetencyItem("2ap_t3_ar_1", "فهم المنطوق والتعبير الشفوي", "إبداء الرأي الشخصي حول قصة مستمعة وتوظيف مفردات التوجيه (افعل، لا تفعل، يجب)", "ت.ش 2.3"),
                        CompetencyItem("2ap_t3_ar_2", "فهم المكتوب والإنتاج", "إنتاج فقرة قصيرة (من 3 إلى 4 جمل) تعبر عن نمط معيشي أو تضامني جزائري", "ق.ك 2.3"),
                        CompetencyItem("2ap_t3_ma_1", "الأنشطة العددية", "تفكيك الأعداد حتى 999 وقراءة التوقيت بالساعة التناظرية بدقة (الصباح والنعاس)", "أ.ع 2.3"),
                        CompetencyItem("2ap_t3_ma_2", "الأنشطة الهندسية والقياس", "قياس الكتل بالغرام والكيلوغرام وحل مسائل حياتية ميسرة باستعمال الدفع والقطع المالية", "أ.هـ 2.3")
                    )
                )
            ),
            CurriculumLevelData(
                levelName = "السنة الثالثة ابتدائي (3AP)",
                trimesters = mapOf(
                    1 to listOf(
                        CompetencyItem("3ap_t1_ar_1", "فهم المنطوق والتعبير الشفوي", "التحدث مستخدما أدوات الربط (ثم، فـ، و) والتعبير عن شعور الشخصيات بطلاقة بصرية", "ت.ش 3.1"),
                        CompetencyItem("3ap_t1_ar_2", "القواعد النحوية والإملائية", "الاسم والفعل والحرف وتحديد عناصر الجملة الفعلية، وثبوت التاء المفتوحة بالأفعال والمفتوحة بالثلاثي ساكن الوسط", "ق.ن 3.1"),
                        CompetencyItem("3ap_t1_ma_1", "الأنشطة العددية", "الأعداد الأصغر من 10,000 وتفكيكها وتركيبها ومقارنتها التبادلية واستيعاب المراتب", "أ.ع 3.1"),
                        CompetencyItem("3ap_t1_ma_2", "الأنشطة الهندسية والقياس", "رسم واستخراج القطع المستقيمة المتقاطعة وتوظيف المسطرة والكوس للتحقق من الاستقامة والتعامد", "أ.هـ 3.1")
                    ),
                    2 to listOf(
                        CompetencyItem("3ap_t2_ar_1", "فهم المنطوق والتعبير الشفوي", "توظيف صيغ التفضيل (أفعلُ من..) والتعجب (ما أجمل..) لوصف تراث وثقافة القطر الجزائري", "ت.ش 3.2"),
                        CompetencyItem("3ap_t2_ar_2", "القواعد النحوية والإملائية", "الجملة الاسمية (المبتدأ والخبر المرفوع بالضمة) وكتابة همزة الوصل والقطع في الأسماء البسيطة", "ق.ن 3.2"),
                        CompetencyItem("3ap_t2_ma_1", "الأنشطة العددية", "جدول الضرب الشامل وعملية الطرح بالاستعارة بالأعداد ذات 3 و 4 مراتب للتغلب على تخمين الاستلاف", "أ.ع 3.2"),
                        CompetencyItem("3ap_t2_ma_2", "الأنشطة الهندسية والقياس", "محور التناظر للأشكال البسيطة ووحدات قياس الأطوال (المتر، الديسيمتر، السنتيمتر، المليمتر)", "أ.هـ 3.2")
                    ),
                    3 to listOf(
                        CompetencyItem("3ap_t3_ar_1", "فهم المنطوق والتعبير الشفوي", "محاكاة نص توجيهي بأسلوب لغوي رصين واستخلاص الأخلاقيات البيداغوجية المستفادة", "ت.ش 3.3"),
                        CompetencyItem("3ap_t3_ar_2", "القواعد النحوية والإملائية", "تصريف الفعل الماضي مع ضمائر المتكلم والمخاطب وبداية إدراك جمع التكسير", "ق.ن 3.3"),
                        CompetencyItem("3ap_t3_ma_1", "الأنشطة العددية", "مفهوم القسمة الأولي (الحصص المتساوية والباقي)، وحل المسائل اللفظية المدمجة ذات الخطوتين", "أ.ع 3.3"),
                        CompetencyItem("3ap_t3_ma_2", "الأنشطة الهندسية والقياس", "وحدات السعة (الليتر، السنتيليتر) وقياس المجسمات واستخراج معالجة الفراغات البصرية", "أ.هـ 3.3")
                    )
                )
            ),
            CurriculumLevelData(
                levelName = "السنة الرابعة ابتدائي (4AP)",
                trimesters = mapOf(
                    1 to listOf(
                        CompetencyItem("4ap_t1_ar_1", "فهم المنطوق والتعبير الشفوي", "تحليل مقاطع سردية وتوظيف حروف الجر وظروف الزمان والمكان بدقة وعفوية لسانية", "ت.ش 4.1"),
                        CompetencyItem("4ap_t1_ar_2", "القواعد النحوية والصرفية", "الفاعل والمفعول به وعلامات الإعراب الظاهرة وتصريف الفعل المضارع مع ضمائر الغائب والخطاب", "ق.ن 4.1"),
                        CompetencyItem("4ap_t1_ma_1", "الأنشطة العددية", "الأعداد الأصغر من 100,000 وجدول المنازل ومقارنتها وحل وضعيات الجمع والطرح المركبة", "أ.ع 4.1"),
                        CompetencyItem("4ap_t1_ma_2", "الأنشطة الهندسية والقياس", "المستقيمات المتوازية والمتعامدة ووحدات الكتل (الطن، القنطار، الكيلوغرام، الغرام)", "أ.هـ 4.1")
                    ),
                    2 to listOf(
                        CompetencyItem("4ap_t2_ar_1", "فهم المنطوق والتعبير الشفوي", "توظيف صيغ الاستثناء بـ (إلا، غير، سوى) والتعليل بـ (لأنّ، من أجل، لكي) لشرح المواقف", "ت.ش 4.2"),
                        CompetencyItem("4ap_t2_ar_2", "القواعد النحوية والإملائية", "الأسماء الموصولة وكتابة الهمزة المتوسطة على الألف وعلى الواو وتوظيفها الإملائي البصري المعياري", "ق.ن 4.2"),
                        CompetencyItem("4ap_t2_ma_1", "الأنشطة العددية", "الضرب في عدد مكون من رقمين والقسمة الاقليدية بوضع آلية خوارزمية القسمة الطويلة على معلم واحد", "أ.ع 4.2"),
                        CompetencyItem("4ap_t2_ma_2", "الأنشطة الهندسية والقياس", "المحيط والمساحة للمستطيل والمربع وتوظيف شبكة المربعات لمعالجة التموضع البصري الصوري", "أ.هـ 4.2")
                    ),
                    3 to listOf(
                        CompetencyItem("4ap_t3_ar_1", "فهم المنطوق والتعبير الشفوي", "إبداء رأي نقدي في موضوع علمي أو بيئي وتوظيف أسلوب الشرط المبسط (إن تدرس تنجح)", "ت.ش 4.3"),
                        CompetencyItem("4ap_t3_ar_2", "القواعد النحوية والصرفية", "حروف النصب (أن، لن، كي) وجزم الفعل المضارع بـ (لم، لا الناهية) والتعبير بسلامة تركيبية", "ق.ن 4.3"),
                        CompetencyItem("4ap_t3_ma_1", "الأنشطة العددية", "استخلاص مبرهنات الكسور العادية ذات المرجعية العشرية (النصف، الربع، ثلاثة أرباع)", "أ.ع 4.3"),
                        CompetencyItem("4ap_t3_ma_2", "الأنشطة الهندسية والقياس", "رسم الدائر واستخراج نصف القطر والوتر، مع تنظيم معطيات حية في جداول تكرارية ومخططات", "أ.هـ 4.3")
                    )
                )
            ),
            CurriculumLevelData(
                levelName = "السنة الخامسة ابتدائي (5AP)",
                trimesters = mapOf(
                    1 to listOf(
                        CompetencyItem("5ap_t1_ar_1", "فهم المنطوق والتعبير الشفوي", "الاستماع للنصوص الطولية وتلخيص الأفكار الشفوية مع توظيف حروف العطف بدلالاتها الترتيبية المفصلة", "ت.ش 5.1"),
                        CompetencyItem("5ap_t1_ar_2", "القواعد والإنتاج الكتابي", "الأفعال الخمسة وعلامة رفعها ونصبها وجزمها، التاء المربوطة والمفتوحة في تفاريق الجمع والمفرد والهمزة المتطرفة السطرية", "ق.ن 5.1"),
                        CompetencyItem("5ap_t1_ma_1", "الأنشطة العددية", "الأعداد المليونية (قراءة، تفكيكاً وكتابة) والجمع والطرح المعقد بالأعداد العشرية", "أ.ع 5.1"),
                        CompetencyItem("5ap_t1_ma_2", "الأنشطة الهندسية والقياس", "التوازي والتعامد وإيجاد منتصف قطعة مستقيم واستخلاص علاقتها بالارتفاع المتعامد للمثلث", "أ.هـ 5.1")
                    ),
                    2 to listOf(
                        CompetencyItem("5ap_t2_ar_1", "فهم المنطوق والتعبير الشفوي", "النقاش المنظم وإبداء الحجج المستدلة وتوظيف الأفعال الناقصة وتأمل مخرجات 'كان وأخواتها'", "ت.ش 5.2"),
                        CompetencyItem("5ap_t2_ar_2", "القواعد والإنتاج الكتابي", "الأسماء الخمسة، وجر الاسم بحرف الجر وعلامات الجر الفرعية (الياء في المثنى والجمع)", "ق.ن 5.2"),
                        CompetencyItem("5ap_t2_ma_1", "الأنشطة العددية", "الكسور العشرية والمساواة بين الكسر والعدد العشري (تحويل المراتب والفاصلة الاستقرائية)", "أ.ع 5.2"),
                        CompetencyItem("5ap_t2_ma_2", "الأنشطة الهندسية والقياس", "حساب مساحة شبه المنحرف والمثلث القائم، وقياس مدد الحركة وسرعة التدفق الزمني للأطوال", "أ.هـ 5.2")
                    ),
                    3 to listOf(
                        CompetencyItem("5ap_t3_ar_1", "فهم المنطوق والتعبير الشفوي", "تحليل الخطاب السجالي وتوظيف أدوات التأكيد والنفي المتتالي (إنّما، لاسيّما، لمّا)", "ت.ش 5.3"),
                        CompetencyItem("5ap_t3_ar_2", "القواعد والإنتاج الكتابي", "المبني للمجهول ونائب الفاعل، وإنتاج مقال وصفي سردي متكامل يمهد للمرحلة المتوسطة (PEM)", "ق.ن 5.3"),
                        CompetencyItem("5ap_t3_ma_1", "الأنشطة العددية", "التناسبية والنسبة المئوية وسعر الفائدة، مع حساب الكثافات والتمثيل المعياري البياني", "أ.ع 5.3"),
                        CompetencyItem("5ap_t3_ma_2", "الأنشطة الهندسية والقياس", "حساب حجوم المكعب ومتوازي المستطيلات واستعمال تحويلات اللتر وعلاقتها بالمتر المكعب الدقيق", "أ.هـ 5.3")
                    )
                )
            )
        )
    }

    var selectedLevelIndex by remember { mutableStateOf(2) } // Third Year (3AP) default
    var selectedTrimester by remember { mutableStateOf(1) } // First Trimester (الفصل الأول)
    var isExpanded by remember { mutableStateOf(false) }

    val currentLevel = curriculumMap[selectedLevelIndex]
    val currentCompetencies = currentLevel.trimesters[selectedTrimester] ?: emptyList()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFFDE8E3)), // Soft orange hue border
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { isExpanded = !isExpanded },
                    colors = IconButtonDefaults.iconButtonColors(containerColor = Color(0xFFFCEDEA))
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "عرض تدرج المناهج",
                        tint = Color(0xFFF4511E)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "📜 دليل مناهج التربية الوطنية والتعلم الجزائري المقارن 🇩🇿",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = "الخارطة الرسمية للكفاءات والتوزيع التدرجي السنوي الثلاثي",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.End
                    )
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    // 1. Selector of Primary Level (1AP to 5AP)
                    Text(
                        text = "اختر مستوى الطور الابتدائي:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF475569),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                    
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        curriculumMap.forEachIndexed { index, level ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        color = if (selectedLevelIndex == index) Color(0xFFF4511E) else Color(0xFFFAFAFA),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (selectedLevelIndex == index) Color(0xFFF4511E) else Color(0xFFE2E8F0),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedLevelIndex = index }
                                    .padding(vertical = 8.dp, horizontal = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = level.levelName.replace(" ابتدائي", "").replace("السنة ", ""),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedLevelIndex == index) Color.White else Color(0xFF475569),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 2. Selector of Trimester (الفصل الأول / الثاني / الثالث)
                    Text(
                        text = "اختر الفصل الدراسي الثلاثي (الفصول الثلاثة):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF475569),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (tri in 1..3) {
                            val label = when (tri) {
                                1 -> "🍁 الفصل الأول (تشرين/خريف)"
                                2 -> "❄️ الفصل الثاني (شتاء/برود)"
                                else -> "☀️ الفصل الثالث (ربيع/امتحانات)"
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        color = if (selectedTrimester == tri) Color(0xFFE0F2F1) else Color(0xFFFAFAFA),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (selectedTrimester == tri) Color(0xFF26A69A) else Color(0xFFE2E8F0),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedTrimester = tri }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedTrimester == tri) Color(0xFF00796B) else Color(0xFF475569)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Heading for displaying competencies
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFFFCEDEA), Color(0xFFFFF8F6))),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "محاذاة المنهج الوطني 🇩🇿",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFC23B10),
                                modifier = Modifier
                                    .background(Color.White, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )

                            Text(
                                text = "مصفوفة تدرج مهارات ${currentLevel.levelName} • الفصل $selectedTrimester",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2D1006)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 3. Dynamic display of competencies mapped to selected Level & Trimester
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        currentCompetencies.forEach { comp ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Official verification code badge close aligned with educational nomenclature
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFFE2E8F0), CircleShape)
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = comp.officialCode,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF475569)
                                            )
                                        }

                                        // Badge of Subject category
                                        val catColor = if (comp.category.contains("الرياضيات") || comp.category.contains("العدد") || comp.category.contains("هندس")) {
                                            Color(0xFF0288D1)
                                        } else {
                                            Color(0xFFF4511E)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .background(catColor.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = comp.category,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = catColor
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = comp.description,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp,
                                        color = Color(0xFF1E293B),
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 4. Inspection alignment section with "مخططات معالجة التعثرات الثنائية" (Inspection Dyadic Remediation Plans)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE0F2F1), RoundedCornerShape(16.dp))
                            .background(Color(0xFFF4FBFB), RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "🔍 التوجيه المنهجي: مخططات معالجة التعثرات الثنائية (المفتشية العامّة للبيداغوجيا)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF006D77),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.End
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "تدعم منصة رفيق بروتوكول التجميع الثنائي (مخططات معالجة ثنائية) الذي يجمع تلميذا متمكنا مع تلميذ متعثر ذو تشتت تركيز أو خطأ مفاهيمي محدد لحجم صفي فعال. يتم تسليم بطاقات الدعم مع الترميز الرسمي للمفتشين مما يعفي المعلم من الأثر البيروقراطي ويدعم تفعيل الدعم المعالج داخل قاعات الرّابع والخامس معاً.",
                                fontSize = 10.sp,
                                lineHeight = 15.sp,
                                color = Color(0xFF334155),
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
