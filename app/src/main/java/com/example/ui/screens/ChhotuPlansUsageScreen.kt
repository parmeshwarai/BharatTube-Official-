package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ChhotuCatalog
import com.example.data.model.ChhotuSubscriptionPaymentEntity
import com.example.data.model.ChhotuSubscriptionStateEntity
import com.example.data.model.PlatformSettingsEntity
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ChhotuNavyBorder
import com.example.ui.theme.ChhotuNavyCard
import com.example.ui.theme.ChhotuNavyDeep
import com.example.ui.theme.ChhotuNavySurface
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.LotusCoral
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonBlueGlow
import com.example.ui.theme.NeonViolet
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChhotuPlansUsageScreen(
    subscriptionState: ChhotuSubscriptionStateEntity,
    payments: List<ChhotuSubscriptionPaymentEntity>,
    settings: PlatformSettingsEntity,
    onBack: () -> Unit,
    onUpgradeVideoPlan: (String) -> Unit,
    onUpgradeMusicPlan: (String) -> Unit
) {
    val activeVideoPlan = remember(subscriptionState.videoPlanId) {
        ChhotuCatalog.getVideoPlan(subscriptionState.videoPlanId)
    }
    val activeMusicPlan = remember(subscriptionState.musicPlanId) {
        ChhotuCatalog.getMusicPlan(subscriptionState.musicPlanId)
    }
    val expiryStr = remember(subscriptionState.videoPlanExpiresAtMs) {
        if (subscriptionState.videoPlanExpiresAtMs <= 0L) "No expiry (Free tier)"
        else SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(subscriptionState.videoPlanExpiresAtMs))
    }

    Scaffold(
        containerColor = ChhotuNavyDeep,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ChhotuNavySurface),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = AmberGold)
                        Spacer(Modifier.width(10.dp))
                        Text("Plans and Usage", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Current Plan & Daily Usage Summary
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ChhotuNavyCard),
                    border = BorderStroke(1.2.dp, NeonBlue.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Current Video Plan: ${activeVideoPlan.name}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                                Text("Valid till: $expiryStr", style = MaterialTheme.typography.bodySmall, color = NeonBlue)
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (activeVideoPlan.isFree) EmeraldVerified.copy(alpha = 0.16f) else AmberGold.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = if (activeVideoPlan.isFree) "FREE" else "ACTIVE",
                                    color = if (activeVideoPlan.isFree) EmeraldVerified else AmberGold,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        activeVideoPlan.benefits.forEach { b ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldVerified, modifier = Modifier.size(14.dp))
                                Text(b, style = MaterialTheme.typography.bodySmall, color = Color(0xFFD6E2FF))
                            }
                        }

                        val videoRemain = (activeVideoPlan.dailyLimitSeconds - subscriptionState.videoSecondsUsedToday).coerceAtLeast(0)
                        val chatRemain = (settings.dailyChatLimit - subscriptionState.chatsUsedToday).coerceAtLeast(0)
                        val imgRemain = (settings.dailyImageGenLimit - subscriptionState.imagesGeneratedToday).coerceAtLeast(0)

                        UsageProgressRow(
                            label = "Daily Video Quota",
                            detail = "$videoRemain / ${activeVideoPlan.dailyLimitSeconds} sec left",
                            progress = if (activeVideoPlan.dailyLimitSeconds > 0) subscriptionState.videoSecondsUsedToday.toFloat() / activeVideoPlan.dailyLimitSeconds else 0f
                        )
                        UsageProgressRow(
                            label = "Daily AI Chats",
                            detail = "$chatRemain / ${settings.dailyChatLimit} left",
                            progress = if (settings.dailyChatLimit > 0) subscriptionState.chatsUsedToday.toFloat() / settings.dailyChatLimit else 0f
                        )
                        UsageProgressRow(
                            label = "Daily Image Gen",
                            detail = "$imgRemain / ${settings.dailyImageGenLimit} left",
                            progress = if (settings.dailyImageGenLimit > 0) subscriptionState.imagesGeneratedToday.toFloat() / settings.dailyImageGenLimit else 0f
                        )
                    }
                }
            }

            // Free + Paid Video Plans matching Screen 5
            item {
                Text("Video Generator Plans", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
            }

            items(ChhotuCatalog.videoPlans, key = { it.id }) { plan ->
                val isCurrent = subscriptionState.videoPlanId == plan.id
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ChhotuNavyCard),
                    border = BorderStroke(
                        width = if (isCurrent) 1.6.dp else 1.dp,
                        color = if (isCurrent) EmeraldVerified else AmberGold.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("plan_card_${plan.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.Videocam, contentDescription = null, tint = NeonBlue, modifier = Modifier.size(18.dp))
                                Text(plan.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Text(
                                text = if (plan.isFree) "Free" else "₹${plan.priceInr} / ${plan.durationDays} days",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = AmberGold
                            )
                            Text(
                                text = "${plan.perVideoLabel} • ${plan.dailyLimitLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFB5C7EA)
                            )
                        }
                        if (isCurrent) {
                            Surface(color = EmeraldVerified.copy(alpha = 0.16f), shape = RoundedCornerShape(10.dp)) {
                                Text("Current", color = EmeraldVerified, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                            }
                        } else if (!plan.isFree) {
                            Button(
                                onClick = { onUpgradeVideoPlan(plan.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = AmberGold),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(44.dp).testTag("buy_${plan.id}")
                            ) {
                                Icon(Icons.Filled.Diamond, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Buy Now", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Music Generator Plans matching Screen 5 ("No Free Plan")
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ChhotuNavyCard),
                    border = BorderStroke(1.2.dp, NeonViolet.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.MusicNote, contentDescription = null, tint = Color(0xFFE879F9))
                            Spacer(Modifier.width(8.dp))
                            Text("Music Generator Plans", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f))
                            Surface(color = LotusCoral, shape = RoundedCornerShape(8.dp)) {
                                Text("No Free Plan", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }

                        ChhotuCatalog.musicPlans.forEach { mPlan ->
                            val isActive = subscriptionState.musicPlanId == mPlan.id
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ChhotuNavySurface,
                                border = BorderStroke(1.dp, if (isActive) EmeraldVerified else ChhotuNavyBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${mPlan.name}: ₹${mPlan.priceInr} / ${mPlan.durationDays} days", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                                        Text("${mPlan.badgeLabel} • ${mPlan.dailyLimitSeconds / 60} min daily limit", style = MaterialTheme.typography.bodySmall, color = Color(0xFFB5C7EA))
                                    }
                                    if (isActive) {
                                        Text("Active", color = EmeraldVerified, fontWeight = FontWeight.Bold)
                                    } else {
                                        Button(
                                            onClick = { onUpgradeMusicPlan(mPlan.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = NeonBlueGlow),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.testTag("buy_${mPlan.id}")
                                        ) {
                                            Text("Buy Now", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Payment History
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = NeonBlue)
                    Text("Payment & Activation History (${payments.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            if (payments.isEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(14.dp), color = ChhotuNavyCard, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No plan upgrades recorded yet. Upgrades activate locally on this device.",
                            color = Color(0xFF9EB4DB),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            } else {
                items(payments, key = { it.id }) { pay ->
                    val dateStr = remember(pay.createdAt) {
                        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(pay.createdAt))
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ChhotuNavyCard,
                        border = BorderStroke(1.dp, ChhotuNavyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${pay.planName} (${pay.planCategory})", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                Text("Ref: ${pay.transactionRef} • $dateStr", color = Color(0xFF9EB4DB), style = MaterialTheme.typography.labelSmall)
                                Text("Local Plan Activation • Valid ${pay.durationDays} days", color = EmeraldVerified, style = MaterialTheme.typography.labelSmall)
                            }
                            Text("₹${pay.amountInr}", color = AmberGold, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UsageProgressRow(label: String, detail: String, progress: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = Color(0xFFB5C7EA))
            Text(detail, style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.SemiBold)
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            color = NeonBlue,
            trackColor = ChhotuNavySurface,
            modifier = Modifier.fillMaxWidth().height(6.dp)
        )
    }
}
