package com.example.ui.screens.auth

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DemoLoginChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFECEFF1), contentColor = Color(0xFF37474F)),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        modifier = modifier.height(32.dp)
    ) {
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun DemoLoginRow(
    selectedRole: String,
    roleColor: Color,
    onDemoLoginClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val demoText = when (selectedRole) {
            "student" -> "دخول كتلميذ تجريبي 👶"
            "parent" -> "دخول كولي تجريبي 🛡️"
            "teacher" -> "دخول كمعلم تجريبي 🏫"
            "admin" -> "دخول كمدير مدرسة تجريبي 💼"
            "super_admin" -> "دخول لمدير المنصة SaaS 👑"
            else -> "دخول للمعاينة السريعة"
        }
        
        Button(
            onClick = onDemoLoginClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = roleColor.copy(alpha = 0.12f),
                contentColor = roleColor
            ),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            modifier = Modifier
                .height(38.dp)
                .testTag("jury_quick_login_button")
        ) {
            Text(demoText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}
