package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig

@Composable
fun BrandFooter(
    modifier: Modifier = Modifier,
    onPrivacyClick: (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "رفيق التعلّم | Rafiq Learning",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF94A3B8)
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "المنصة الذكية للتفريد البيداغوجي ومتابعة الأداء • v${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color(0xFFCBD5E1),
                    fontSize = 10.sp
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "سياسة الخصوصية وحماية البيانات • القانون 18-07",
                fontSize = 10.sp,
                color = Color(0xFF93C5FD),
                textAlign = TextAlign.Center,
                textDecoration = TextDecoration.Underline,
                modifier = if (onPrivacyClick != null) {
                    Modifier.clickable { onPrivacyClick() }
                } else {
                    Modifier
                }
            )
        }
    }
}
