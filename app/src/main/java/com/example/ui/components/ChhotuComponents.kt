package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfileEntity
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
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SaffronFlame

enum class ChhotuBottomTab(val route: String, val label: String) {
    HOME("chhotu_home", "Home"),
    CHATS("chhotu_ai", "Chats"),
    TOOLS("chhotu_tools", "Tools"),
    HISTORY("chhotu_history", "History"),
    PROFILE("chhotu_profile", "Profile")
}

data class ChhotuToolVisual(
    val icon: ImageVector,
    val gradientStart: Color,
    val gradientEnd: Color
)

fun chhotuToolVisual(toolId: String): ChhotuToolVisual {
    return when (toolId) {
        "ai_chat" -> ChhotuToolVisual(Icons.AutoMirrored.Filled.Chat, Color(0xFF1D7AFC), Color(0xFF00B8FF))
        "image_gen" -> ChhotuToolVisual(Icons.Filled.Image, Color(0xFF0E9F6E), Color(0xFF046C4E))
        "voice_ai" -> ChhotuToolVisual(Icons.Filled.Mic, Color(0xFF7E3AF2), Color(0xFF5521B5))
        "video_gen" -> ChhotuToolVisual(Icons.Filled.Videocam, Color(0xFFE02424), Color(0xFF9B1C1C))
        "music_gen" -> ChhotuToolVisual(Icons.Filled.MusicNote, Color(0xFFD97706), Color(0xFF92400E))
        "internet_search" -> ChhotuToolVisual(Icons.Filled.Public, Color(0xFF0284C7), Color(0xFF0369A1))
        "image_understanding" -> ChhotuToolVisual(Icons.Filled.ImageSearch, Color(0xFF16A34A), Color(0xFF15803D))
        "coding" -> ChhotuToolVisual(Icons.Filled.Code, Color(0xFF4F46E5), Color(0xFF3730A3))
        "app_testing" -> ChhotuToolVisual(Icons.Filled.Build, Color(0xFF2563EB), Color(0xFF1E40AF))
        "youtube_creator" -> ChhotuToolVisual(Icons.Filled.PlayCircle, Color(0xFFFF5A1F), Color(0xFFC81E1E))
        "story_writer" -> ChhotuToolVisual(Icons.Filled.AutoStories, Color(0xFFDB2777), Color(0xFF9D174D))
        "translation" -> ChhotuToolVisual(Icons.Filled.Translate, Color(0xFF0D9488), Color(0xFF115E59))
        "document_assistant" -> ChhotuToolVisual(Icons.Filled.Description, Color(0xFF0EA5E9), Color(0xFF1D4ED8))
        "learning" -> ChhotuToolVisual(Icons.Filled.School, Color(0xFF8B5CF6), Color(0xFF6D28D9))
        else -> ChhotuToolVisual(Icons.Filled.AutoAwesome, NeonBlueGlow, NeonViolet)
    }
}

@Composable
fun ChhotuAiBrandLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(34.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(NeonBlue.copy(alpha = 0.35f), NeonBlueGlow.copy(alpha = 0.10f), Color.Transparent)
            ),
            radius = w * 0.48f,
            center = Offset(cx, cy)
        )
        drawCircle(
            brush = Brush.linearGradient(listOf(NeonBlue, NeonBlueGlow)),
            radius = w * 0.36f,
            center = Offset(cx, cy),
            style = Stroke(width = w * 0.08f)
        )
        drawCircle(
            color = NeonBlue,
            radius = w * 0.14f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = Color.White,
            radius = w * 0.055f,
            center = Offset(cx - w * 0.04f, cy - h * 0.04f)
        )
    }
}

@Composable
fun ChhotuBottomBar(
    currentRoute: String?,
    onSelectTab: (ChhotuBottomTab) -> Unit
) {
    Surface(
        color = ChhotuNavySurface,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            HorizontalDivider(color = ChhotuNavyBorder.copy(alpha = 0.7f), thickness = 0.8.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ChhotuBottomTab.entries.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val icon = when (tab) {
                        ChhotuBottomTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                        ChhotuBottomTab.CHATS -> if (selected) Icons.AutoMirrored.Filled.Chat else Icons.Outlined.ChatBubbleOutline
                        ChhotuBottomTab.TOOLS -> if (selected) Icons.Filled.GridView else Icons.Outlined.GridView
                        ChhotuBottomTab.HISTORY -> if (selected) Icons.Filled.History else Icons.Outlined.History
                        ChhotuBottomTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
                    }
                    val tint = if (selected) NeonBlue else Color(0xFF91A3C8)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .clickable { onSelectTab(tab) }
                            .testTag("chhotu_tab_${tab.route}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(NeonBlue)
                            )
                            Spacer(Modifier.height(4.dp))
                        } else {
                            Spacer(Modifier.height(7.dp))
                        }
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            color = tint,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChhotuNavigationDrawerContent(
    user: UserProfileEntity?,
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    onCloseDrawer: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = ChhotuNavyDeep,
        drawerContentColor = Color.White,
        modifier = Modifier.width(304.dp)
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ChhotuNavyCard,
                border = BorderStroke(1.dp, ChhotuNavyBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChhotuAiBrandLogo(modifier = Modifier.size(40.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Chhotu AI",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Inside BharatTube • स्मार्ट AI असिस्टेंट",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Text(
                text = "CHHOTU AI SECTION",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = NeonBlue.copy(alpha = 0.85f),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )

            DrawerNavRow("Chhotu AI Home", Icons.Filled.Home, currentRoute == "chhotu_home") {
                onCloseDrawer(); onNavigate("chhotu_home")
            }
            DrawerNavRow("Chat with Chhotu AI", Icons.Filled.SmartToy, currentRoute == "chhotu_ai") {
                onCloseDrawer(); onNavigate("chhotu_ai")
            }
            DrawerNavRow("All 14 AI Tools", Icons.Filled.GridView, currentRoute == "chhotu_tools") {
                onCloseDrawer(); onNavigate("chhotu_tools")
            }
            DrawerNavRow("History & Memory", Icons.Filled.History, currentRoute == "chhotu_history") {
                onCloseDrawer(); onNavigate("chhotu_history")
            }
            DrawerNavRow("Plans & Usage", Icons.Filled.WorkspacePremium, currentRoute == "chhotu_plans", tint = AmberGold) {
                onCloseDrawer(); onNavigate("chhotu_plans")
            }

            HorizontalDivider(color = ChhotuNavyBorder, modifier = Modifier.padding(vertical = 8.dp))
            Text(
                text = "BHARATTUBE MAIN APP",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = SaffronFlame,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )

            DrawerNavRow("← Back to BharatTube Feed", Icons.Filled.VideoLibrary, currentRoute == BharatTab.HOME.route, tint = SaffronFlame) {
                onCloseDrawer(); onNavigate(BharatTab.HOME.route)
            }
            DrawerNavRow("BharatTube Shorts", Icons.Filled.PlayCircle, currentRoute == "shorts") {
                onCloseDrawer(); onNavigate("shorts")
            }
            DrawerNavRow("Live Streams", Icons.Filled.Sensors, currentRoute == "live_tab") {
                onCloseDrawer(); onNavigate("live_tab")
            }
            DrawerNavRow("Creator Studio & Earnings", Icons.Filled.AutoAwesome, currentRoute == "studio", tint = EmeraldVerified) {
                onCloseDrawer(); onNavigate("studio")
            }
            DrawerNavRow("Channel Profile", Icons.Filled.Person, currentRoute == "profile") {
                onCloseDrawer(); onNavigate("profile")
            }

            HorizontalDivider(color = ChhotuNavyBorder, modifier = Modifier.padding(vertical = 8.dp))

            DrawerNavRow("Settings", Icons.Filled.Settings, currentRoute == "settings") {
                onCloseDrawer(); onNavigate("settings")
            }
            DrawerNavRow("Help & Support", Icons.AutoMirrored.Filled.HelpOutline, currentRoute == "support") {
                onCloseDrawer(); onNavigate("support")
            }

            if (user?.isAdmin == true) {
                HorizontalDivider(color = ChhotuNavyBorder, modifier = Modifier.padding(vertical = 8.dp))
                Text(
                    text = "ADMIN & OWNER ONLY",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = NeonMint,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
                DrawerNavRow("Chhotu AI Admin Panel", Icons.Filled.AdminPanelSettings, currentRoute == "chhotu_admin", tint = NeonMint) {
                    onCloseDrawer(); onNavigate("chhotu_admin")
                }
                DrawerNavRow("Owner Control Center", Icons.Filled.WorkspacePremium, currentRoute == "admin", tint = AmberGold) {
                    onCloseDrawer(); onNavigate("admin")
                }
            }
        }
    }
}

@Composable
private fun DrawerNavRow(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        icon = { Icon(icon, contentDescription = null, tint = if (selected) NeonBlue else tint) },
        selected = selected,
        onClick = onClick,
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = ChhotuNavyCard,
            unselectedContainerColor = Color.Transparent,
            selectedTextColor = NeonBlue,
            unselectedTextColor = Color(0xFFD6E2FF)
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.height(48.dp)
    )
}
