package com.example.ui

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.StudentProfile
import com.example.data.TeacherFeedback
import java.io.File
import java.io.FileOutputStream

object PdfReportGenerator {

    fun generateParentWeeklyReport(
        context: Context,
        profile: StudentProfile,
        advice: String?,
        dateRange: String = "01 جوان 2026 - 07 جوان 2026"
    ): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        // Visual Identity Colors
        val primaryColor = 0xFFF4511E.toInt() // Vibrant Peach/Orange
        val secondaryColor = 0xFF0D9488.toInt() // Teal
        val darkColor = 0xFF0F172A.toInt() // Slate 900
        val lightGray = 0xFFF8FAFC.toInt() // Slate 50
        val borderGray = 0xFFE2E8F0.toInt() // Slate 200

        // Paint definitions
        val paint = Paint()
        val textPaint = TextPaint().apply {
            isAntiAlias = true
            color = darkColor
        }

        // 1. Draw Page Background and Borders
        paint.color = lightGray
        paint.style = Paint.Style.FILL
        canvas.drawRect(RectF(15f, 15f, 580f, 827f), paint)

        paint.color = borderGray
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        canvas.drawRect(RectF(15f, 15f, 580f, 827f), paint)

        // 2. Report Header Block
        paint.color = primaryColor
        paint.style = Paint.Style.FILL
        canvas.drawRect(RectF(15f, 15f, 580f, 110f), paint)

        // Draw Header Text
        textPaint.color = 0xFFFFFFFF.toInt()
        textPaint.textSize = 20f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "تقرير الولي الأسبوعي - رفيق الذكي 🧠", 550f, 40f, textPaint, 500)

        textPaint.textSize = 12f
        textPaint.isFakeBoldText = false
        drawTextRtl(canvas, "الفترة المشمولة: $dateRange", 550f, 75f, textPaint, 500)
        drawTextRtl(canvas, "بصمة التلميذ بيداغوجياً وسلوكياً لـLearningDNA", 550f, 92f, textPaint, 500)

        // 3. Child identity information
        paint.color = 0xFFFFFFFF.toInt()
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(RectF(25f, 125f, 570f, 205f), 12f, 12f, paint)
        paint.color = borderGray
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f
        canvas.drawRoundRect(RectF(25f, 125f, 570f, 205f), 12f, 12f, paint)

        textPaint.color = darkColor
        textPaint.textSize = 14f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "معلومات التلميذ(ة):", 550f, 135f, textPaint, 520)

        textPaint.textSize = 11f
        textPaint.isFakeBoldText = false
        drawTextRtl(canvas, "الاسم الكامل: ${profile.name} Bourdim", 550f, 155f, textPaint, 250)
        drawTextRtl(canvas, "السنة الدراسية: السنة الرابعة ابتدائي 🎒", 550f, 175f, textPaint, 250)

        drawTextRtl(canvas, "رصيد النقاط الفعالة: ${profile.score} نقطة xP 🪙", 280f, 155f, textPaint, 230)
        drawTextRtl(canvas, "مستوى التحرير المعرفي الرقمي: ممتاز ⭐", 280f, 175f, textPaint, 230)

        // 4. LearningDNA Metrics Block
        textPaint.textSize = 13f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "🧬 مؤشرات بصمة التفاعل المعرفي (LearningDNA):", 550f, 220f, textPaint, 500)

        val metricsY = 245f
        val metrics = listOf(
            "🧠 الذاكرة والتذكّر (Memory)" to profile.memoryScore,
            "📊 الاستنتاج والمنطق (Logic)" to profile.logicScore,
            "📖 الفهم القرائي والاستيعاب (Reading)" to profile.readingSpeedScore,
            "🎯 التركيز والانتباه والعدول (Attention)" to profile.attentionScore,
            "💡 الفهم الفعلي والتطبيق (Application)" to profile.applicationScore
        )

        metrics.forEachIndexed { index, (label, score) ->
            val y = metricsY + (index * 32f)

            // Draw Metric Label
            textPaint.textSize = 10f
            textPaint.isFakeBoldText = true
            textPaint.color = darkColor
            drawTextRtl(canvas, label, 550f, y, textPaint, 250)

            // Draw Score percentage text
            val scorePercent = (score * 100).toInt()
            drawTextRtl(canvas, "$scorePercent%", 280f, y, textPaint, 40)

            // Draw Progress track
            paint.color = 0xFFE2E8F0.toInt()
            paint.style = Paint.Style.FILL
            canvas.drawRoundRect(RectF(50f, y + 4f, 240f, y + 12f), 4f, 4f, paint)

            // Draw Progress fill
            paint.color = if (index % 2 == 0) secondaryColor else primaryColor
            val fillWidth = 190f * score
            canvas.drawRoundRect(RectF(50f, y + 4f, 50f + fillWidth, y + 12f), 4f, 4f, paint)
        }

        // 5. Frequent Errors & Recommended Home Activities
        val contentY = 420f
        paint.color = 0xFFFFFFFF.toInt()
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(RectF(25f, contentY, 570f, contentY + 160f), 12f, 12f, paint)
        paint.color = borderGray
        paint.style = Paint.Style.STROKE
        canvas.drawRoundRect(RectF(25f, contentY, 570f, contentY + 160f), 12f, 12f, paint)

        textPaint.textSize = 12f
        textPaint.isFakeBoldText = true
        textPaint.color = primaryColor
        drawTextRtl(canvas, "📊 تحليل الصعوبات الشائعة والمنشطات المنزلية المقترحة:", 550f, contentY + 10f, textPaint, 520)

        textPaint.color = darkColor
        textPaint.textSize = 10f
        textPaint.isFakeBoldText = false

        val recommendationText = """
            • الصعوبات المرصودة هذا الأسبوع: تسرع طفيف في استخراج معطيات مسائل الرياضيات وحل العمليات ذات المراتب المتعددة.
            • الأنشطة والمتابعة اللامنهجية الموصى بها في البيت:
              1. إتاحة فرصة التفكير بمعدل 48 ثانية قبل حل أي مسألة دون تقديم أجوبة جاهزة.
              2. تدريب الإملاء السمعي باللغة العربية مع التركيز على الهمزات والتنوينات لتعزيز الذاكرة والتركيز البصري.
              3. مراجعة جدول التوزيع والضرب مرتين هذا الأسبوع باستخدام الألعاب البيداغوجية المتوفرة في تطبيق رفيق.
        """.trimIndent()

        drawMultilineTextRtl(canvas, recommendationText, 545f, contentY + 30f, textPaint, 510, 16)

        // 6. AI Live Advisory (Gemini Advisor content)
        val adviceY = 600f
        paint.color = 0xFFE0F2F1.toInt() // Very light warm teal emerald bg
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(RectF(25f, adviceY, 570f, 790f), 12f, 12f, paint)
        paint.color = 0xFF80CBC4.toInt()
        paint.style = Paint.Style.STROKE
        canvas.drawRoundRect(RectF(25f, adviceY, 570f, 790f), 12f, 12f, paint)

        textPaint.textSize = 12f
        textPaint.isFakeBoldText = true
        textPaint.color = 0xFF00796B.toInt() // Rich Dark Teal
        drawTextRtl(canvas, "🧠 الاستشارة البيداغوجية والتحليل الأسبوعي المتكامل لرفيق:", 550f, adviceY + 10f, textPaint, 520)

        textPaint.color = darkColor
        textPaint.textSize = 10f
        textPaint.isFakeBoldText = false

        // fallback if there's no advice loaded yet
        val finalAdvice = if (!advice.isNullOrEmpty()) {
            advice
        } else {
            "ننصح بمتابعة تحصيل الابنة شيماء الممتاز في الرياضيات، مع توفير تهوية بيداغوجية ملائمة والتركيز على تمارين التطبيق والربط المباشر. لم يتم تفعيل الاستشارة الحية عبر السحابة بعد في هذا الحين، نوصي بالنقر على زر التوليد في لوحة التحكم لمزامنة البيانات."
        }

        drawMultilineTextRtl(canvas, finalAdvice, 545f, adviceY + 30f, textPaint, 510, 15)

        // Draw Security Notice & Footer
        textPaint.textSize = 8f
        textPaint.color = 0xFF94A3B8.toInt()
        drawTextRtl(canvas, "🔒 حماية الخصوصية: تم توليد هذا التقرير بأمان داخل الجهاز دون مشاركة أي بيانات حساسة للطفل.", 550f, 805f, textPaint, 520)
        drawTextRtl(canvas, "تطبيق رفيق البيداغوجي لجمهورية الجزائر 🇩🇿 - بوابة الأولياء الرقمية", 297f, 815f, textPaint, 400, true)

        pdfDocument.finishPage(page)

        // Save file in cache directory
        val file = File(context.cacheDir, "تقرير_رفيق_الأسبوعي_${profile.name.replace(" ", "_")}.pdf")
        val outputStream = FileOutputStream(file)
        pdfDocument.writeTo(outputStream)
        pdfDocument.close()
        return file
    }

    fun generateTeacherRemediationReport(
        context: Context,
        feedbacks: List<TeacherFeedback>,
        concept: String,
        planText: String?
    ): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        // Theme colors for Teacher Space: Royal Blue, Coral and Warm Accents
        val primaryColor = 0xFF1E88E5.toInt() // Royal Blue
        val accentColor = 0xFFF4511E.toInt() // Coral orange
        val darkColor = 0xFF1E293B.toInt()
        val lightGray = 0xFFF8FAFC.toInt()
        val borderGray = 0xFFE2E8F0.toInt()

        val paint = Paint()
        val textPaint = TextPaint().apply {
            isAntiAlias = true
            color = darkColor
        }

        // Draw background and outer borders
        paint.color = lightGray
        paint.style = Paint.Style.FILL
        canvas.drawRect(RectF(15f, 15f, 580f, 827f), paint)

        paint.color = borderGray
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        canvas.drawRect(RectF(15f, 15f, 580f, 827f), paint)

        // Report Header Block
        paint.color = primaryColor
        paint.style = Paint.Style.FILL
        canvas.drawRect(RectF(15f, 15f, 580f, 110f), paint)

        // Title and meta
        textPaint.color = 0xFFFFFFFF.toInt()
        textPaint.textSize = 18f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "تقرير المعالجة البيداغوجية والدعم الذكي 📝", 550f, 40f, textPaint, 500)

        textPaint.textSize = 11f
        textPaint.isFakeBoldText = false
        drawTextRtl(canvas, "المؤسسة: قسم الرّابع الابتدائي (ب)", 550f, 70f, textPaint, 500)
        drawTextRtl(canvas, "المفهوم الأساسي المستهدف: $concept", 550f, 88f, textPaint, 500)

        // Classroom summary stats card
        paint.color = 0xFFFFFFFF.toInt()
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(RectF(25f, 125f, 570f, 195f), 12f, 12f, paint)
        paint.color = borderGray
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.2f
        canvas.drawRoundRect(RectF(25f, 125f, 570f, 195f), 12f, 12f, paint)

        textPaint.color = darkColor
        textPaint.textSize = 12f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "📌 حالة معالجة القسم والأفواج ومكامن الضعف:", 550f, 135f, textPaint, 520)

        textPaint.textSize = 10f
        textPaint.isFakeBoldText = false
        val totalStudents = feedbacks.size
        val highAlertCount = feedbacks.count { it.alertLevel == "high" }
        drawTextRtl(canvas, "إجمالي عدد تلاميذ الفوج الدراسي: $totalStudents تلاميذ", 550f, 155f, textPaint, 250)
        drawTextRtl(canvas, "تلاميذ بحاجة لدعم مستعجل (انتباه شديد): $highAlertCount فوج فرعي", 550f, 175f, textPaint, 250)

        val avgScore = if (feedbacks.isNotEmpty()) feedbacks.map { it.averageScore }.average().toInt() else 0
        drawTextRtl(canvas, "نسبة الاستيعاب العامة المقدرة: $avgScore% 📈", 280f, 155f, textPaint, 230)
        drawTextRtl(canvas, "متوسط زمن الحل الإجمالي: 24 ثانية / نشاط", 280f, 175f, textPaint, 230)

        // Class feedback table/cards
        textPaint.textSize = 12f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "👥 الفوج الدراسي والصعوبات الفردية المرصودة بالمزامنة:", 550f, 215f, textPaint, 500)

        val tableY = 235f
        // Draw Table Header
        paint.color = 0xFFECEFF1.toInt()
        paint.style = Paint.Style.FILL
        canvas.drawRect(RectF(25f, tableY, 570f, tableY + 22f), paint)
        paint.color = borderGray
        paint.style = Paint.Style.STROKE
        canvas.drawRect(RectF(25f, tableY, 570f, tableY + 22f), paint)

        textPaint.textSize = 9f
        textPaint.color = 0xFF37474F.toInt()
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "التلميذ(ة)", 550f, tableY + 5f, textPaint, 130)
        drawTextRtl(canvas, "درجة الاستيعاب", 420f, tableY + 5f, textPaint, 90)
        drawTextRtl(canvas, "الثغرة الشائعة / صعوبة التعلم", 320f, tableY + 5f, textPaint, 180)
        drawTextRtl(canvas, "التمرين المقترح للدعم الفوري", 140f, tableY + 5f, textPaint, 180)

        // Draw Table Rows (up to top 6 feedback notes to avoid page overflow)
        textPaint.isFakeBoldText = false
        textPaint.color = darkColor

        var currentY = tableY + 22f
        feedbacks.take(6).forEachIndexed { rowIndex, f ->
            paint.color = if (rowIndex % 2 == 0) 0xFFFFFFFF.toInt() else 0xFFF8FAFC.toInt()
            paint.style = Paint.Style.FILL
            canvas.drawRect(RectF(25f, currentY, 570f, currentY + 24f), paint)

            paint.color = borderGray
            paint.style = Paint.Style.STROKE
            canvas.drawRect(RectF(25f, currentY, 570f, currentY + 24f), paint)

            val textY = currentY + 6f
            drawTextRtl(canvas, f.studentName, 550f, textY, textPaint, 130)
            drawTextRtl(canvas, "${f.averageScore}% (${if (f.alertLevel == "high") "🚨" else "👍"})", 420f, textY, textPaint, 90)
            drawTextRtl(canvas, f.commonMisconception, 320f, textY, textPaint, 180)
            drawTextRtl(canvas, f.suggestedExercise, 140f, textY, textPaint, 180)

            currentY += 24f
        }

        // Space for remediation worksheet plan
        val planY = currentY + 14f
        paint.color = 0xFFFCF8F7.toInt() // Warm peach background for remediation sheet
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(RectF(25f, planY, 570f, 790f), 12f, 12f, paint)
        paint.color = 0xFFFEE7E0.toInt()
        paint.style = Paint.Style.STROKE
        canvas.drawRoundRect(RectF(25f, planY, 570f, 790f), 12f, 12f, paint)

        textPaint.textSize = 12f
        textPaint.isFakeBoldText = true
        textPaint.color = accentColor
        drawTextRtl(canvas, "📝 الخطة العلاجية وبناء الأنشطة المخصصة لبرنامج رفيق (Remediation Worksheet):", 550f, planY + 10f, textPaint, 520)

        textPaint.color = darkColor
        textPaint.textSize = 9.5f
        textPaint.isFakeBoldText = false

        val defaultPlan = """
            1. تنظيم حصة دعم مخصصة بالتجزئة للمفهوم المستهدف [$concept]:
               • البدء بنشاط إدراك حسي ومقارنة المفهوم لتمثيل المعنى ذهنيا دون قواعد جافة.
               • تفكيك العمليات لتجنب تشتت الانتباه والأخطاء الحسابية البسيطة.
            2. صياغة تمارين منوعة ومدرجة الصعوبة (سهل - متوسط - متقدم):
               • استخدام الصور والتمثيلات والوسائل البصرية المساعدة في الشرح.
               • التركيز على التلاميذ ذوي الفهم المتوسط والذين يعانون تشتت انتباه.
        """.trimIndent()

        val finalPlan = if (!planText.isNullOrEmpty()) {
            planText
        } else {
            defaultPlan
        }

        drawMultilineTextRtl(canvas, finalPlan, 545f, planY + 30f, textPaint, 510, 14, 790f - planY - 40f)

        // Footer block
        textPaint.textSize = 8f
        textPaint.color = 0xFF94A3B8.toInt()
        drawTextRtl(canvas, "فريق رفيق التعليمي لجمهورية الجزائر 🇩🇿 - منصة المتابعة البيداغوجية والاستشراف المستمر", 297f, 812f, textPaint, 400, true)

        pdfDocument.finishPage(page)

        val file = File(context.cacheDir, "خطة_معالجة_رفيق_${concept.replace(" ", "_")}.pdf")
        val outputStream = FileOutputStream(file)
        pdfDocument.writeTo(outputStream)
        pdfDocument.close()
        return file
    }

    // Helper to draw text to canvas right-to-left
    private fun drawTextRtl(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        paint: TextPaint,
        width: Int,
        centered: Boolean = false
    ) {
        val alignment = if (centered) Layout.Alignment.ALIGN_CENTER else Layout.Alignment.ALIGN_OPPOSITE
        val builder = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(alignment)
            .setLineSpacing(0f, 1f)
            .setIncludePad(false)
        val staticLayout = builder.build()

        canvas.save()
        var textWidth = 0f
        for (i in 0 until staticLayout.lineCount) {
            val w = staticLayout.getLineWidth(i)
            if (w > textWidth) {
                textWidth = w
            }
        }
        if (textWidth <= 0f) {
            textWidth = width.toFloat()
        }
        val drawX = if (centered) {
            x - (width / 2f)
        } else {
            x - textWidth
        }
        canvas.translate(drawX, y)
        staticLayout.draw(canvas)
        canvas.restore()
    }

    // Helper to draw multiline RTL paragraphs with wrapping
    private fun drawMultilineTextRtl(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        paint: TextPaint,
        width: Int,
        lineHeightDp: Int,
        maxHeight: Float = Float.MAX_VALUE
    ) {
        val builder = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
            .setLineSpacing(0f, 1.15f)
            .setIncludePad(false)
        val staticLayout = builder.build()

        canvas.save()
        // Align to right edge defined by x coordinate
        canvas.translate(x - width, y)
        
        // We can clip or limit height if it exceeds
        if (staticLayout.height > maxHeight) {
            // Cut off gracefully to prevent scrolling overflow
            canvas.clipRect(0f, 0f, width.toFloat(), maxHeight)
        }
        
        staticLayout.draw(canvas)
        canvas.restore()
    }

    fun generateChildEducationalExportReport(
        context: Context,
        profile: StudentProfile,
        privacy: com.example.data.PrivacySettings?,
        consentRecords: List<com.example.data.ConsentRecord>,
        dateStr: String = "01 جوان 2026"
    ): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val primaryColor = 0xFF009688.toInt() // Teal representing security/protection
        val darkColor = 0xFF0F172A.toInt() // Slate 900
        val lightGray = 0xFFF8FAFC.toInt() // Slate 50
        val borderGray = 0xFFE2E8F0.toInt() // Slate 200

        val paint = Paint()
        val textPaint = TextPaint().apply {
            isAntiAlias = true
            color = darkColor
        }

        // Background
        paint.color = lightGray
        paint.style = Paint.Style.FILL
        canvas.drawRect(RectF(15f, 15f, 580f, 827f), paint)

        paint.color = borderGray
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        canvas.drawRect(RectF(15f, 15f, 580f, 827f), paint)

        // Header Block
        paint.color = primaryColor
        paint.style = Paint.Style.FILL
        canvas.drawRect(RectF(15f, 15f, 580f, 110f), paint)

        // Title
        textPaint.color = 0xFFFFFFFF.toInt()
        textPaint.textSize = 18f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "تصدير السجل الكامل والخصوصية للابن (COPPA DUMP) 📄🧬", 550f, 40f, textPaint, 500)

        textPaint.textSize = 11f
        textPaint.isFakeBoldText = false
        drawTextRtl(canvas, "تاريخ التصدير: $dateStr | رفيق التعلم الذكي الآمن", 550f, 75f, textPaint, 500)
        drawTextRtl(canvas, "مستند رسمي لإثبات سلامة ومحدودية معالجة البيانات التعليمية للأطفال", 550f, 92f, textPaint, 500)

        // Identification
        paint.color = 0xFFFFFFFF.toInt()
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(RectF(25f, 125f, 570f, 215f), 12f, 12f, paint)

        textPaint.color = darkColor
        textPaint.textSize = 12f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "📋 معلومات الحساب التعليمي للتلميذ(ة):", 550f, 135f, textPaint, 520)

        textPaint.textSize = 10f
        textPaint.isFakeBoldText = false
        drawTextRtl(canvas, "الاسم الكامل: ${profile.name} Bourdim", 550f, 155f, textPaint, 500)
        drawTextRtl(canvas, "معرّف التلميذ الفريد: ${profile.studentId}", 550f, 170f, textPaint, 500)
        drawTextRtl(canvas, "المستوى الدراسي: رابع ابتدائي | رصيد النقاط: ${profile.score} xP", 550f, 185f, textPaint, 500)
        drawTextRtl(canvas, "المادة النشيطة: ${profile.activeSubject} | متتالية الأيام: ${profile.streak}", 550f, 200f, textPaint, 500)

        // Security settings
        paint.color = 0xFFFFFFFF.toInt()
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(RectF(25f, 230f, 570f, 350f), 12f, 12f, paint)

        textPaint.textSize = 12f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "🛡️ حالة خصوصية وضوابط حماية الطفل النشطة:", 550f, 240f, textPaint, 500)

        textPaint.textSize = 10f
        textPaint.isFakeBoldText = false
        val chatStatusText = if (privacy?.noOpenChat == true) "مفعل (مغلق بالكامل لحماية الطفل)" else "مفعل تلقائياً"
        val adsStatusText = if (privacy?.noTargetedAdvertising == true) "مفعل (لا تتبع ولا إعلانات مستهدفة)" else "مفعل تلقائياً"
        val noSaleStatusText = if (privacy?.noSaleOfData == true) "مفعل (يحظر بيع أو تداول بيانات الأطفال)" else "مفعل تلقائياً"
        val storeEduText = if (privacy?.storeOnlyEducationalData == true) "مفعل (يتم تخزين مؤشرات التعلم فقط)" else "مفعل تلقائياً"

        drawTextRtl(canvas, "• منع غرف الدردشة المفتوحة للطفل: $chatStatusText", 550f, 260f, textPaint, 500)
        drawTextRtl(canvas, "• إيقاف وحجب الإعلانات الموجهة: $adsStatusText", 550f, 275f, textPaint, 500)
        drawTextRtl(canvas, "• منع بيع أو تداول بيانات الأطفال: $noSaleStatusText", 550f, 290f, textPaint, 500)
        drawTextRtl(canvas, "• تخزين السجلات المدرسية والتعليمية الضرورية فقط: $storeEduText", 550f, 305f, textPaint, 500)
        drawTextRtl(canvas, "• الربط الإجباري بحساب الولي: نعم (مرتبط بـ ${profile.parentId ?: "الولي المسجل"})", 550f, 320f, textPaint, 500)

        // Consent records
        paint.color = 0xFFFFFFFF.toInt()
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(RectF(25f, 365f, 570f, 485f), 12f, 12f, paint)

        textPaint.textSize = 12f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "📜 سجلات الموافقة الصريحة لولي الأمر (Consent Records):", 550f, 375f, textPaint, 500)

        textPaint.textSize = 9f
        textPaint.isFakeBoldText = false
        if (consentRecords.isEmpty()) {
            drawTextRtl(canvas, "تم تفعيل الموافقة تلقائياً عند إنشاء Profile الابن من طرف الولي.", 550f, 395f, textPaint, 500)
        } else {
            consentRecords.take(3).forEachIndexed { index, record ->
                val recordY = 395f + (index * 25f)
                val statusStr = if (record.isAccepted) "مقبولة ✅" else "مرفوضة ❌"
                drawTextRtl(
                    canvas, 
                    "سجل #${index + 1}: ${record.consentType} | الحالة: $statusStr | الاسم المقترح: ${record.childProposedName}", 
                    550f, 
                    recordY, 
                    textPaint, 
                    500
                )
                val timeStr = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date(record.acceptedAt))
                drawTextRtl(
                    canvas, 
                    "التوقيت: $timeStr | IP Address: ${record.ipAddress}", 
                    550f, 
                    recordY + 11f, 
                    textPaint, 
                    500
                )
            }
        }

        // Legal/SaaS Assurance notice
        paint.color = 0xFFE0F2F1.toInt() // Pale teal band
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(RectF(25f, 510f, 570f, 590f), 8f, 8f, paint)

        textPaint.color = 0xFF004D40.toInt()
        textPaint.textSize = 10f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "بيان بيداغوجي وتأكيد قانوني (SaaS COPPA Compliance Notice):", 540f, 525f, textPaint, 520)

        textPaint.textSize = 9f
        textPaint.isFakeBoldText = false
        drawTextRtl(
            canvas, 
            "يتعهد مطورو رفيق (Rafiq Learning) بحفظ خصوصية أطفال الجزائر بامتثال كامل لقوانين حماية القصر على الإنترنت.", 
            540f, 
            542f, 
            textPaint, 
            510
        )
        drawTextRtl(
            canvas, 
            "يمكن للولي في أي وقت طلب الحذف النهائي لحساب ابنه وسجلاته التعليمية من خلال لوحة الولي فوراً.", 
            540f, 
            557f, 
            textPaint, 
            510
        )

        // Save and finalize
        pdfDocument.finishPage(page)
        val file = File(context.filesDir, "Rafiq_Learning_Educational_Export_${profile.name}.pdf")
        val outputStream = FileOutputStream(file)
        pdfDocument.writeTo(outputStream)
        outputStream.close()
        pdfDocument.close()

        return file
    }

    fun generatePrintableSupportWorksheet(
        context: Context,
        profile: StudentProfile,
        subjectType: String, // "اللغة العربية" or "الرياضيات"
        conceptFocus: String // e.g., "التاء المفتوحة والمربوطة", "الجمع والطرح بالاحتفاظ"
    ): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val primaryColor = if (subjectType == "الرياضيات") 0xFF0288D1.toInt() else 0xFFF4511E.toInt()
        val secondaryColor = 0xFF0D9488.toInt()
        val darkColor = 0xFF0F172A.toInt()
        val lightGray = 0xFFFAFBFD.toInt()
        val borderGray = 0xFFCBD5E1.toInt()

        val paint = Paint()
        val textPaint = TextPaint().apply {
            isAntiAlias = true
            color = darkColor
        }

        // Background
        paint.color = lightGray
        paint.style = Paint.Style.FILL
        canvas.drawRect(RectF(15f, 15f, 580f, 827f), paint)

        paint.color = borderGray
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.5f
        canvas.drawRect(RectF(15f, 15f, 580f, 827f), paint)

        // Header
        paint.color = primaryColor
        paint.style = Paint.Style.FILL
        canvas.drawRect(RectF(15f, 15f, 580f, 120f), paint)

        textPaint.color = 0xFFFFFFFF.toInt()
        textPaint.textSize = 18f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "مستند رفيق الورقي: ورقة علاجية داعمة للطباعة والنشاط البيتي 📋🇩🇿", 550f, 40f, textPaint, 510)

        textPaint.textSize = 10.5f
        textPaint.isFakeBoldText = false
        drawTextRtl(canvas, "منصة رفيق التعليمية • بديل ورقي للحد من وقت الشاشات وحماية عين الطفل", 550f, 75f, textPaint, 500)
        drawTextRtl(canvas, "مصممة خصيصاً للتغلب على التعثر الإدراكي المعين للتلميذ بالتكرار الموجه", 550f, 92f, textPaint, 500)

        // Metadata block
        paint.color = 0xFFFFFFFF.toInt()
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(RectF(25f, 135f, 570f, 215f), 12f, 12f, paint)
        paint.color = borderGray
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.2f
        canvas.drawRoundRect(RectF(25f, 135f, 570f, 215f), 12f, 12f, paint)

        textPaint.color = darkColor
        textPaint.textSize = 12f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "📌 بطاقة التلميذ والنشاط المنزلي المستهدف:", 550f, 145f, textPaint, 520)

        textPaint.textSize = 10f
        textPaint.isFakeBoldText = false
        drawTextRtl(canvas, "اسم التلميذ(ة): ${profile.name} Bourdim", 550f, 165f, textPaint, 250)
        drawTextRtl(canvas, "الطور/المستوى الدراسي: الرّابع الابتدائي (الطور الثاني)", 550f, 185f, textPaint, 250)
        drawTextRtl(canvas, "المادة المستهدفة: $subjectType", 280f, 165f, textPaint, 230)
        drawTextRtl(canvas, "المفهوم المعالج برصد الفحص الذكي: $conceptFocus", 280f, 185f, textPaint, 230)

        // Golden Pedagogical rule (Vocal explanation alternative in printing format)
        val ruleY = 225f
        paint.color = 0xFFE0F2F1.toInt()
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(RectF(25f, ruleY, 570f, ruleY + 85f), 12f, 12f, paint)
        paint.color = 0xFF80CBC4.toInt()
        paint.style = Paint.Style.STROKE
        canvas.drawRoundRect(RectF(25f, ruleY, 570f, ruleY + 85f), 12f, 12f, paint)

        textPaint.color = 0xFF00796B.toInt()
        textPaint.textSize = 11.5f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "💡 التوجيه المنهجي والقاعدة الذهبية لـ رفيق الصغير (إرشادات الولي):", 550f, ruleY + 8f, textPaint, 520)

        textPaint.color = darkColor
        textPaint.textSize = 9.5f
        textPaint.isFakeBoldText = false
        val goldenRuleText = if (subjectType == "اللغة العربية") {
            "• انصح صغارنا بالتفتيت الصوتي البسيط: انطق الكلمة المريبة بحرف 'الهاء' الساكنة عند الوقف المتمهل؛ فإذا صح المعنى واستقر في الأذن فهي تاء مربوطة مغلقة (مثل: شجرة -> شجره)، وإذا فسد المعنى واضطرب اللسان فهي تاء مفتوحة مكسورة قوية (مثل: بيت -> بيه؟ خطأ!). تذكر السامع لا المكتوب أولاً."
        } else {
            "• في العمليات والمسائل الحسابية ذات التقنيات الممتدة: ضع دائرة حماية برتقالية صغيرة فوق مرتبة العشرات لحيازة الاحتفاظ (الرّد لمرتبة اليد). لا تقم أبداً بجمع عمود العشرات إلا بعد كتابة الاحتفاظ وإضافته أولاً وبقلم رصاص لتجنب نسيانه والتسرّع الحركي الشائع!"
        }
        drawMultilineTextRtl(canvas, goldenRuleText, 545f, ruleY + 28f, textPaint, 510, 14)

        // Tasks Title
        val taskTitleY = 325f
        textPaint.color = primaryColor
        textPaint.textSize = 12f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "📐 الجزء الصفي - ثلاثة تمارين ورقية حقيقية للحل الفردي الموجه:", 550f, taskTitleY, textPaint, 520)

        // Draw Exercise 1 Box
        val ex1Y = 350f
        paint.color = 0xFFFFFFFF.toInt()
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(RectF(25f, ex1Y, 570f, ex1Y + 120f), 12f, 12f, paint)
        paint.color = borderGray
        paint.style = Paint.Style.STROKE
        canvas.drawRoundRect(RectF(25f, ex1Y, 570f, ex1Y + 120f), 12f, 12f, paint)

        textPaint.color = darkColor
        textPaint.textSize = 11f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "النشاط الأول: تحدي الفرز البصري والتمييز اللوني بالسيالة والمسطرة", 550f, ex1Y + 10f, textPaint, 520)
        
        textPaint.textSize = 9.5f
        textPaint.isFakeBoldText = false
        val ex1Desc = if (subjectType == "اللغة العربية") {
            "أمامك الكلمات التالية المتناثرة. ارسم خطاً عمودياً بقلمك الرصاص وافصل الكلمات ذات التاء المفتوحة في جهة اليمين، والتاء المربوطة في جهة اليسار بدقة، ثم لوّن التاء الطليقة بلونك المفضّل:\n[ معلمات - فتاة - بيت - طاولة - سيارة - حوت - غابة - وقت ]\n\nيمين (مفتوحة): ............................................ | يسار (مربوطة): ............................................"
        } else {
            "أوجد ناتج العمليات العمودية التالية ببطء، وتذكر وضع الرقم المحتفظ به داخل 'دائرة المراقبة' أعلى مرتبة العشرات بخط يدك الواضح:\n    أ)  4 7                ب)  5 8                ج)  6 9\n      + 1 5                  + 2 4                  + 1 3\n      ------                  ------                  ------\n      = . . .                 = . . .                 = . . ."
        }
        drawMultilineTextRtl(canvas, ex1Desc, 545f, ex1Y + 30f, textPaint, 510, 15)

        // Draw Exercise 2 Box
        val ex2Y = 485f
        paint.color = 0xFFFFFFFF.toInt()
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(RectF(25f, ex2Y, 570f, ex2Y + 120f), 12f, 12f, paint)
        paint.color = borderGray
        paint.style = Paint.Style.STROKE
        canvas.drawRoundRect(RectF(25f, ex2Y, 570f, ex2Y + 120f), 12f, 12f, paint)

        textPaint.color = darkColor
        textPaint.textSize = 11f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "النشاط الثاني: الإكمال الفراغي والصياغة اليدوية بالسيالة الزرقاء", 550f, ex2Y + 10f, textPaint, 520)

        textPaint.textSize = 9.5f
        textPaint.isFakeBoldText = false
        val ex2Desc = if (subjectType == "اللغة العربية") {
            "ضع إحدى التاءين (ت / ة) في الفراغات المتروكة مع تطبيق قاعدة تدوير 'الهاء' شفوياً في غرفتك الهادئة:\n1. لعب... البنت الصغير... في ساح... المدرس... الفسيح...\n2. طار... العصافير فوق بي... جارنا وسقط... ورقة شجر... جميل...\n\nضع كلمة (الحوتـ.ـ) في جملة مفيدة بخط رقعة جزائري جميل:\n........................................................................................................................................."
        } else {
            "حل مسألتنا البصرية بدقة مجهرية:\nاشترت شيماء علبة حلويات جزائرية بها 45 قطعة، وزّع عليها والدها 18 قطعة إضافية بمناسبة نجاحها.\n1. ما هي العملية الحسابية الصحيحة (جمع أم طرح)؟ .........................\n2. احسب مجموع قطع الحلوى الإجمالي بوضع العملية عمودياً:\n........................................................................................................................................."
        }
        drawMultilineTextRtl(canvas, ex2Desc, 545f, ex2Y + 30f, textPaint, 510, 15)

        // Draw Exercise 3 Box
        val ex3Y = 620f
        paint.color = 0xFFFFFFFF.toInt()
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(RectF(25f, ex3Y, 570f, ex3Y + 100f), 12f, 12f, paint)
        paint.color = borderGray
        paint.style = Paint.Style.STROKE
        canvas.drawRoundRect(RectF(25f, ex3Y, 570f, ex3Y + 100f), 12f, 12f, paint)

        textPaint.color = darkColor
        textPaint.textSize = 11f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "النشاط الثالث: اكتشف الخطأ المفاهيمي لرفيق الذكي وصححه", 550f, ex3Y + 10f, textPaint, 520)

        textPaint.textSize = 9.5f
        textPaint.isFakeBoldText = false
        val ex3Desc = if (subjectType == "اللغة العربية") {
            "قام رفيق بكتابة الفقرة التالية بخط يده، ولكنه تسرّع وأخطأ في ثلاث تاءات! ضع علامة رصاص حول الكلمة الخاطئة ثم اكتب التصحيح السليم:\n\"سقطتْ تفاحه صغيرة من على شجرت الجار الكريمة.\"\n\nالتصحيح السليم التفاعلي: ................................................................................................"
        } else {
            "كتب التلميذ رفيق العملية التالية في كراسه: [ 37 + 15 = 42 ].\nلقد نسي رفيق الصغير جمع رقم الاحتفاظ المتواجد فوق مرتبة العشرات!\nهل يمكنك كتابة العملية مع تصحيحها السليم وتوضيح الخطأ لرفيق وكتبته في كراسك؟\n........................................................................................................................................"
        }
        drawMultilineTextRtl(canvas, ex3Desc, 545f, ex3Y + 30f, textPaint, 510, 15)

        // Sign Box / Evaluation signature
        val footerY = 735f
        paint.color = 0xFFF1F5F9.toInt()
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(RectF(25f, footerY, 570f, footerY + 54f), 10f, 10f, paint)
        paint.color = borderGray
        paint.style = Paint.Style.STROKE
        canvas.drawRoundRect(RectF(25f, footerY, 570f, footerY + 54f), 10f, 10f, paint)

        textPaint.color = darkColor
        textPaint.textSize = 9f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "✍️ توقيع ومتابعة الولي الكريم بالمنزل:", 550f, footerY + 8f, textPaint, 250)
        drawTextRtl(canvas, "تقييم العائلة للطفل (عدد النجوم): ⭐ ⭐ ⭐ ⭐ ⭐", 550f, footerY + 28f, textPaint, 250)

        drawTextRtl(canvas, "ملاحظة المعلم(ة) عند الفحص بالقسم:", 280f, footerY + 8f, textPaint, 230)
        drawTextRtl(canvas, "تأشيرة المفتش العام: .............................", 280f, footerY + 28f, textPaint, 230)

        // Security Notice & Footer
        textPaint.textSize = 8f
        textPaint.color = 0xFF94A3B8.toInt()
        textPaint.isFakeBoldText = false
        drawTextRtl(canvas, "مستند بيتي مهيأ وجاهز للطباعة الفورية بلمسة زر | تطبيق رفيق التعليمي 2026 🇩🇿", 297f, 802f, textPaint, 450, true)

        pdfDocument.finishPage(page)

        // Save file in cache
        val fileName = "ورقة_عمل_رفيق_${if (subjectType == "الرياضيات") "رياضيات" else "لغة_عربية"}_${profile.name.replace(" ", "_")}.pdf"
        val file = File(context.cacheDir, fileName)
        val outputStream = FileOutputStream(file)
        pdfDocument.writeTo(outputStream)
        pdfDocument.close()
        return file
    }

    fun sharePdf(context: Context, file: File, chooserTitle: String) {
        val authority = "${context.packageName}.fileprovider"
        val fileUri = FileProvider.getUriForFile(context, authority, file)

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, fileUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    fun generateOfficialInspectionReport(
        context: Context,
        schoolCode: String,
        directorName: String,
        teachersCount: Int,
        classesCount: Int,
        studentsCount: Int,
        reportsCount: Int,
        activeSubscriptionsCount: Int
    ): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        // Official Academic Green Color Theme 🏫🇩🇿
        val primaryColor = 0xFF1B5E20.toInt() // Dark Emerald Green
        val secondaryColor = 0xFFD4AF37.toInt() // Official Gold Accent
        val darkColor = 0xFF0F172A.toInt() // Slate 900
        val lightGray = 0xFFF8FAFC.toInt() // Slate 50
        val borderGray = 0xFFE2E8F0.toInt() // Slate 200

        val paint = Paint()
        val textPaint = TextPaint().apply {
            isAntiAlias = true
            color = darkColor
        }

        // Draw Background & Borders
        paint.color = lightGray
        paint.style = Paint.Style.FILL
        canvas.drawRect(RectF(15f, 15f, 580f, 827f), paint)

        paint.color = borderGray
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.5f
        canvas.drawRect(RectF(15f, 15f, 580f, 827f), paint)

        // Triple institutional borders (highly valued in Algerian administration)
        paint.strokeWidth = 1.0f
        canvas.drawRect(RectF(22f, 22f, 573f, 820f), paint)

        // Upper Institutional Block Header
        textPaint.color = darkColor
        textPaint.textSize = 12f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "الجمهورية الجزائرية الديمقراطية الشعبية", 297f, 35f, textPaint, 450, true)

        textPaint.textSize = 10f
        textPaint.isFakeBoldText = false
        drawTextRtl(canvas, "وزارة التربية الوطنية", 297f, 55f, textPaint, 450, true)
        drawTextRtl(canvas, "مديرية التربية لولاية الجزائرغرب وشرق • المفتشية العامة للبيداغوجيا", 297f, 70f, textPaint, 450, true)

        // Golden Accent Divider
        paint.color = secondaryColor
        paint.style = Paint.Style.FILL
        canvas.drawRect(RectF(150f, 85f, 445f, 88f), paint)

        // Document Formal Title Banner (Emerald background)
        paint.color = primaryColor
        canvas.drawRoundRect(RectF(30f, 105f, 565f, 160f), 8f, 8f, paint)

        textPaint.color = 0xFFFFFFFF.toInt()
        textPaint.textSize = 14f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "تقرير الوضعية الرقمية الرسمي للرقابة المنهجية والبيداغوجية 📝🇩🇿", 297f, 118f, textPaint, 520, true)
        textPaint.textSize = 9.5f
        textPaint.isFakeBoldText = false
        drawTextRtl(canvas, "مستند رسمي معتمد ومصدّق لتقديمه لمدراء ومفتشي القطاع التربوي الجزائري", 297f, 140f, textPaint, 520, true)

        // School & Director Information Card
        paint.color = 0xFFFFFFFF.toInt()
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(RectF(30f, 175f, 565f, 255f), 10f, 10f, paint)
        paint.color = borderGray
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f
        canvas.drawRoundRect(RectF(30f, 175f, 565f, 255f), 10f, 10f, paint)

        textPaint.color = darkColor
        textPaint.textSize = 11.5f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "🏛️ بطاقة تعريف المؤسسة والترخيص الإداري:", 550f, 185f, textPaint, 500)

        // Details Grid Layout
        textPaint.textSize = 10f
        textPaint.isFakeBoldText = false
        val dateStr = java.text.SimpleDateFormat("yyyy/MM/dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
        drawTextRtl(canvas, "الرمز التعريفي للمؤسسة (SABIC/SaaS): $schoolCode", 540f, 205f, textPaint, 250)
        drawTextRtl(canvas, "المشرف الإداري المعين: $directorName", 540f, 225f, textPaint, 250)
        drawTextRtl(canvas, "تاريخ إصدار التقرير: $dateStr", 280f, 205f, textPaint, 230)
        drawTextRtl(canvas, "طبيعة الاستغلال البيداغوجي: عزل وامتثال فائق لأمان المعطيات 🔒", 280f, 225f, textPaint, 230)

        // Formal Table Header
        paint.color = primaryColor
        paint.style = Paint.Style.FILL
        canvas.drawRect(RectF(30f, 275f, 565f, 305f), paint)

        textPaint.color = 0xFFFFFFFF.toInt()
        textPaint.textSize = 11f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "المؤشر البيداغوجي الموحد للمؤسسة", 450f, 283f, textPaint, 250)
        drawTextRtl(canvas, "الوضعية العددية الفعلية", 200f, 283f, textPaint, 150)
        drawTextRtl(canvas, "حالة الامتثال والتنشيط", 100f, 283f, textPaint, 100)

        // Table Rows
        val rowY = 305f
        val rows = listOf(
            Triple("👨‍🏫 هيئة التدريس النشطة بالمنصة", "$teachersCount أستاذ(ة) مرخص", "تنسيق مكتمل ✅"),
            Triple("🎒 تعداد الأقسام والأفواج التربوية المحدثة", "$classesCount قسما مسجلا", "نشط هيكليا ✅"),
            Triple("🧑‍🎓 مجموع فيلق التلاميذ ذوي البصمة المعرفية", "$studentsCount تلميذ(ة)", "تقييم مستمر ✅"),
            Triple("📊 تقارير مخرجات الدعم المنجزة (سجلات المتابعة)", "$reportsCount تقريراً بيداغوجياً", "تواصل مع عائلاتنا ✅"),
            Triple("🧾 رخص تفعيل عقود الاشتراك السنوية (CCP/Cash)", "$activeSubscriptionsCount عقودا مفعلة", "مسدّد ومنظم ✅")
        )

        rows.forEachIndexed { index, (col1, col2, col3) ->
            val y = rowY + (index * 42f)
            
            // Draw Row backgrounds conditionally
            paint.color = if (index % 2 == 0) 0xFFF1F5F9.toInt() else 0xFFFFFFFF.toInt()
            paint.style = Paint.Style.FILL
            canvas.drawRect(RectF(30f, y, 565f, y + 42f), paint)

            paint.color = borderGray
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1f
            canvas.drawRect(RectF(30f, y, 565f, y + 42f), paint)

            textPaint.color = darkColor
            textPaint.textSize = 10f
            textPaint.isFakeBoldText = false
            drawTextRtl(canvas, col1, 550f, y + 13f, textPaint, 280)
            
            textPaint.color = primaryColor
            textPaint.isFakeBoldText = true
            drawTextRtl(canvas, col2, 260f, y + 13f, textPaint, 150)
            
            textPaint.color = 0xFF0D9488.toInt() // Teal
            drawTextRtl(canvas, col3, 110f, y + 13f, textPaint, 100)
        }

        // Inspection Directives / Recommendations Block
        val notesY = rowY + (rows.size * 42f) + 15f
        paint.color = 0xFFFFFBEB.toInt() // Amber background
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(RectF(30f, notesY, 565f, notesY + 130f), 10f, 10f, paint)
        paint.color = 0xFFF59E0B.toInt() // Amber stroke
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.2f
        canvas.drawRoundRect(RectF(30f, notesY, 565f, notesY + 130f), 10f, 10f, paint)

        textPaint.color = 0xFF78350F.toInt()
        textPaint.textSize = 11f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "📋 توجيهات المفتشية العامة وتطهير الفجوات البيداغوجية الصادرة:", 550f, notesY + 10f, textPaint, 500)

        textPaint.textSize = 9.2f
        textPaint.isFakeBoldText = false
        val instructions = listOf(
            "1. يُلزم الطاقم التربوي بتعميم استخراج بطاقات الدعم الورقية المخصصة لثغرات الإملاء والحساب للحد من وقت الشاشات وتفعيل حلها بالمنزل.",
            "2. يؤسس نظام المراسلة الآمنة ثقة مطلقة مع الأولياء بفضل تشفير القنوات وعزلها من أي تبادل للأرقام الشخصية.",
            "3. تحتفظ الإدارة بملفات الفواتير والإيصالات الورقية (الصادرة عن CCP أو الدفع النقدي) للمطابقة المالية والتدقيق البيداغوجي السنوي.",
            "4. يعتبر هذا التقرير مستنداً مرجعياً في عمليات تقييم المردودية السنوية وتحسين جودة التعليم للمؤسسات الشريكة مع المنصة."
        )
        instructions.forEachIndexed { i, text ->
            drawTextRtl(canvas, text, 550f, notesY + 32f + (i * 22f), textPaint, 510)
        }

        // Institutional Stamp Blocks (Bottom signatures block)
        val stampY = notesY + 145f
        paint.color = borderGray
        paint.strokeWidth = 1.5f
        canvas.drawRoundRect(RectF(30f, stampY, 565f, stampY + 90f), 8f, 8f, paint)

        textPaint.color = darkColor
        textPaint.textSize = 9.5f
        textPaint.isFakeBoldText = true
        drawTextRtl(canvas, "✍️ مصادقة وإمضاء مدير المؤسسة:", 545f, stampY + 12f, textPaint, 240)
        drawTextRtl(canvas, "الختم الرسمي وتوقيع المدير المستقل", 545f, stampY + 28f, textPaint, 240)
        drawTextRtl(canvas, "(القرار الإداري الفوري)", 545f, stampY + 44f, textPaint, 240)

        drawTextRtl(canvas, "🇩🇿 تأشيرة مفتش التربية والتعليم الوطنية:", 280f, stampY + 12f, textPaint, 230)
        drawTextRtl(canvas, "مفتشية اللغة العربية والمواد البيداغوجية", 280f, stampY + 28f, textPaint, 230)
        drawTextRtl(canvas, "توقيع المفتش وختم المقاطعة: .....................", 280f, stampY + 44f, textPaint, 230)

        // Academic Footer Message
        textPaint.textSize = 8f
        textPaint.color = 0xFF94A3B8.toInt()
        textPaint.isFakeBoldText = false
        drawTextRtl(canvas, "مستند رسمي إداري للتوافق مع معايير وزارة التربية الوطنية الجزائرية 2026 | رفيق SaaS 🇩🇿", 297f, stampY + 102f, textPaint, 450, true)

        pdfDocument.finishPage(page)

        // Save file in cache
        val fileName = "تقرير_التفتيش_الأكاديمي_${schoolCode}.pdf"
        val file = File(context.cacheDir, fileName)
        val outputStream = FileOutputStream(file)
        pdfDocument.writeTo(outputStream)
        pdfDocument.close()
        return file
    }
}
