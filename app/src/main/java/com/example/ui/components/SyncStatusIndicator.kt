package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SyncStatusIndicator(
    isSyncing: Boolean,
    pendingSyncCount: Int,
    isOnline: Boolean,
    modifier: Modifier = Modifier
) {
    val syncText: String
    val syncColor: Color
    val showProgress: Boolean

    if (!isOnline) {
        syncText = "أوفلاين (Offline) 🔴"
        syncColor = Color(0xFF7F8C8D)
        showProgress = false
    } else if (isSyncing) {
        syncText = "جاري المزامنة (Syncing) 🔄"
        syncColor = Color(0xFF0288D1)
        showProgress = true
    } else if (pendingSyncCount > 0) {
        syncText = "مزامنة معلقة (Sync pending: $pendingSyncCount) ⏳"
        syncColor = Color(0xFFD84315)
        showProgress = false
    } else {
        syncText = "تمت المزامنة (Synced) ✨"
        syncColor = Color(0xFF2E7D32)
        showProgress = false
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        if (showProgress) {
            CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                strokeWidth = 2.dp,
                color = syncColor
            )
        } else {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(syncColor, CircleShape)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = syncText,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = syncColor
        )
    }
}
