package com.example.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SaaSMetric
import com.example.ui.components.BrandFooter

@Composable
fun AdminSpace(
    metrics: SaaSMetric,
    onSimulateSubscription: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "مؤشرات نمو واستدامة منصة رفيق EdTech / SaaS 📈:",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF475569),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            textAlign = TextAlign.End
        )

        // Metrics Grid - Designed as a beautiful futuristic Dark Slate box
        SaasMetricsCard(metrics = metrics)

        Spacer(modifier = Modifier.height(16.dp))

        // Subscription Interactive Simulator Card
        SubscriptionMetricsCard(onSimulateSubscription = onSimulateSubscription)

        Spacer(modifier = Modifier.height(18.dp))

        // Web Next.js Investor Dashboard simulation
        SchoolManagementCard()

        Spacer(modifier = Modifier.height(16.dp))

        BrandFooter()
    }
}
