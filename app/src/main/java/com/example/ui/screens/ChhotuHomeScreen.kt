package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.chhotuai.SystemHealthSnapshot
import com.example.data.model.ChhotuCatalog
import com.example.data.model.ChhotuToolSpec
import com.example.data.model.PlatformSettingsEntity
import com.example.data.model.UserProfileEntity
import com.example.ui.components.chhotuToolVisual
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ChhotuNavyBorder
import com.example.ui.theme.ChhotuNavyCard
import com.example.ui.theme.ChhotuNavyDeep
import com.example.ui.theme.ChhotuNavySurface
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.LotusCoral
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonBlueGlow
import com.example.ui.theme.NeonMint
import com.example.ui.theme.SaffronFlame

@Composable
fun ChhotuHomeScreen(
    user: UserProfileEntity?,
    settings: PlatformSettingsEntity,
    healthSnapshot: SystemHealthSnapshot?,
    unreadNotificationCount: Int,
    onOpenDrawer: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenNotifications: () -> Unit,
    onQuickAsk: (String) -> Unit,
    onOpenTool: (String) -> Unit,
    onOpenAllTools: () -> Unit,
    onOpenBharatTubeFeed: () -> Unit,
    onOpenShorts: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenOwnerControlCenter: () -> Unit
) {
    var askPrompt by remember { mutableStateOf("") }
    val openAiConfigured = healthSnapshot?.backendState?.openAiConfigured == true

    val bgBrush = Brush.verticalGradient(
        listOf(ChhotuNavyDeep, ChhotuNavySurface, ChhotuNavyDeep)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Header inside BharatTube's Chhotu AI Section
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onOpenBharatTubeFeed,
                        modifier = Modifier.size(48.dp).testTag("chhotu_home_back_bharattube")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to BharatTube",
                            tint = SaffronFlame,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.size(48.dp).testTag("chhotu_home_menu_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Menu,
                            contentDescription = "Open Menu",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                                    append("Chhotu ")
                                }
                                withStyle(SpanStyle(color = NeonBlue, fontWeight = FontWeight.ExtraBold)) {
                                    append("AI")
                                }
                            },
                            fontSize = 22.sp
                        )
                        Text(
                            text = "BharatTube AI • स्मार्ट असिस्टेंट",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFB5C7EA),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onOpenPlans,
                        modifier = Modifier.size(48.dp).testTag("chhotu_home_crown_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WorkspacePremium,
                            contentDescription = "Plans & Usage",
                            tint = AmberGold,
                            modifier = Modifier.size(25.dp)
                        )
                    }

                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.size(48.dp).testTag("chhotu_home_bell_btn")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadNotificationCount > 0) {
                                    Badge { Text(unreadNotificationCount.coerceAtMost(99).toString()) }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = "Notifications",
                                tint = Color.White,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }
                }
            }

            // 3D Robot Mascot + Speech Bubble Greeting
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(NeonBlue.copy(alpha = 0.42f), NeonBlueGlow.copy(alpha = 0.14f), Color.Transparent)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_chhotu_robot_mascot),
                            contentDescription = "Chhotu AI Mascot",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(102.dp)
                                .clip(CircleShape)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 6.dp),
                        color = ChhotuNavyCard.copy(alpha = 0.94f),
                        border = BorderStroke(1.2.dp, NeonBlue.copy(alpha = 0.55f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "नमस्ते${user?.username?.let { " $it" } ?: ""}! मैं छोटू AI हूं।",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = AmberGold
                            )
                            Text(
                                text = "आपकी क्या मदद कर सकता हूं?",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (settings.chhotuAiEnabled) EmeraldVerified else LotusCoral)
                                )
                                Text(
                                    text = when {
                                        !settings.chhotuAiEnabled -> "Paused by Admin"
                                        openAiConfigured && settings.openAiProviderEnabled -> "OpenAI + Chhotu AI Active"
                                        else -> "Built-in Chhotu AI Active"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF9EB4DB)
                                )
                            }
                        }
                    }
                }
            }

            // "कुछ भी पूछें..." Input Bar matching Screen 1
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ChhotuNavyCard,
                    border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(NeonBlue, NeonBlueGlow))),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SmartToy,
                            contentDescription = null,
                            tint = NeonBlue,
                            modifier = Modifier.padding(start = 6.dp).size(22.dp)
                        )
                        OutlinedTextField(
                            value = askPrompt,
                            onValueChange = { askPrompt = it },
                            placeholder = {
                                Text("कुछ भी पूछें...", color = Color(0xFF8FA4CC), maxLines = 1)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    val clean = askPrompt.trim()
                                    if (clean.isNotEmpty()) {
                                        askPrompt = ""
                                        onQuickAsk(clean)
                                    }
                                }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                cursorColor = NeonBlue
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chhotu_home_ask_input")
                        )
                        IconButton(
                            onClick = { onOpenTool("voice_ai") },
                            modifier = Modifier.size(48.dp).testTag("chhotu_home_mic_btn")
                        ) {
                            Icon(Icons.Filled.Mic, contentDescription = "Voice AI", tint = Color(0xFFB5C7EA))
                        }
                        FilledIconButton(
                            onClick = {
                                val clean = askPrompt.trim()
                                if (clean.isNotEmpty()) {
                                    askPrompt = ""
                                    onQuickAsk(clean)
                                } else {
                                    onOpenTool("ai_chat")
                                }
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = NeonBlueGlow),
                            modifier = Modifier.size(48.dp).testTag("chhotu_home_send_btn")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Ask Chhotu AI",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // 14 AI Tools Section Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "AI Tools (${ChhotuCatalog.tools.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "सभी स्मार्ट AI टूल्स एक जगह",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF93A7CE)
                        )
                    }
                    Surface(
                        onClick = onOpenAllTools,
                        shape = RoundedCornerShape(12.dp),
                        color = NeonBlueGlow.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "See All →",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonBlue,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Grid of all 14 AI Tool Cards (3 per row on phones, crisp vibrant gradients like Screen 1)
            val toolRows = ChhotuCatalog.tools.chunked(3)
            items(toolRows) { rowTools ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowTools.forEach { tool ->
                        ChhotuHomeToolCard(
                            tool = tool,
                            isDisabledByAdmin = ChhotuCatalog.isToolDisabled(settings, tool.id),
                            isNotConnected = tool.isExternalNotConnected || (tool.requiresOpenAiKey && !openAiConfigured),
                            onClick = { onOpenTool(tool.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(3 - rowTools.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // BharatTube Quick Bridge (Preserves existing Video/Shorts/Studio/Owner workflows cleanly)
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ChhotuNavyCard,
                    border = BorderStroke(1.dp, SaffronFlame.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "BharatTube Platform",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = SaffronFlame,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Videos • Shorts • Studio",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF9EB4DB)
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                BridgeQuickChip(
                                    label = "Videos Feed",
                                    icon = Icons.Filled.VideoLibrary,
                                    accent = SaffronFlame,
                                    onClick = onOpenBharatTubeFeed
                                )
                            }
                            item {
                                BridgeQuickChip(
                                    label = "Shorts",
                                    icon = Icons.Filled.PlayCircle,
                                    accent = LotusCoral,
                                    onClick = onOpenShorts
                                )
                            }
                            item {
                                BridgeQuickChip(
                                    label = "Creator Studio",
                                    icon = Icons.Filled.WorkspacePremium,
                                    accent = EmeraldVerified,
                                    onClick = onOpenStudio
                                )
                            }
                            if (user?.isAdmin == true) {
                                item {
                                    BridgeQuickChip(
                                        label = "Owner Center",
                                        icon = Icons.Filled.AdminPanelSettings,
                                        accent = NeonMint,
                                        onClick = onOpenOwnerControlCenter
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

@Composable
private fun ChhotuHomeToolCard(
    tool: ChhotuToolSpec,
    isDisabledByAdmin: Boolean,
    isNotConnected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = chhotuToolVisual(tool.id)
    val brush = if (isDisabledByAdmin) {
        Brush.verticalGradient(listOf(Color(0xFF222A3D), Color(0xFF192030)))
    } else {
        Brush.verticalGradient(listOf(visual.gradientStart, visual.gradientEnd))
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDisabledByAdmin) Color(0xFF334155) else Color.White.copy(alpha = 0.22f)
        ),
        modifier = modifier
            .height(114.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(brush)
            .clickable(onClick = onClick)
            .testTag("home_tool_${tool.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            if (isDisabledByAdmin) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = LotusCoral.copy(alpha = 0.92f),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = "Off",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            } else if (isNotConnected) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.48f),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = "Not Conn.",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFFDE68A),
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = visual.icon,
                    contentDescription = tool.title,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = tool.title,
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "(${tool.hindiLabel})",
                    fontSize = 9.sp,
                    color = Color.White.copy(alpha = 0.86f),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BridgeQuickChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = Modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Text(label, color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}
