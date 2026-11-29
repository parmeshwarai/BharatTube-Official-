package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.UserPreferences
import com.example.data.model.ChhotuCatalog
import com.example.data.model.ChhotuSubscriptionPaymentEntity
import com.example.data.model.ChhotuSubscriptionStateEntity
import com.example.data.model.UserProfileEntity
import com.example.ui.components.ChannelLogoAvatar
import com.example.ui.components.SwitchOrCreateAccountDialog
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChhotuProfileScreen(
    user: UserProfileEntity?,
    allUsers: List<UserProfileEntity>,
    prefs: UserPreferences,
    subscriptionState: ChhotuSubscriptionStateEntity,
    payments: List<ChhotuSubscriptionPaymentEntity>,
    onUpdateProfile: (UserProfileEntity) -> Unit,
    onSwitchUser: (String) -> Unit,
    onCreateLocalAccount: (String, String, String, String, String, Boolean) -> Unit,
    onOpenPlans: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenAuth: () -> Unit,
    onOpenBharatTubeProfile: () -> Unit,
    onOpenCreatorStudio: () -> Unit,
    onOpenChhotuAdmin: () -> Unit,
    onOpenOwnerControlCenter: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    onBackToBharatTube: () -> Unit = onOpenBharatTubeProfile
) {
    var showSwitchDialog by remember { mutableStateOf(false) }
    var confirmLogout by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null && user != null) {
            onUpdateProfile(user.copy(avatarUri = uri.toString()))
        }
    }

    val activeVideoPlan = remember(subscriptionState.videoPlanId) {
        ChhotuCatalog.getVideoPlan(subscriptionState.videoPlanId)
    }
    val activeMusicPlan = remember(subscriptionState.musicPlanId) {
        ChhotuCatalog.getMusicPlan(subscriptionState.musicPlanId)
    }

    Scaffold(
        containerColor = ChhotuNavyDeep,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ChhotuNavySurface),
                navigationIcon = {
                    IconButton(onClick = onBackToBharatTube, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to BharatTube", tint = SaffronFlame)
                    }
                },
                title = {
                    Text("AI Profile & Account", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                },
                actions = {
                    if (user?.isAdmin == true) {
                        IconButton(
                            onClick = onOpenOwnerControlCenter,
                            modifier = Modifier.size(48.dp).testTag("chhotu_profile_owner_btn")
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = "Owner Control Center", tint = AmberGold)
                        }
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.size(48.dp).testTag("chhotu_profile_settings_btn")
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = Color.White)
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
            // Identity Card with Zero-Permission Photo Picker Avatar
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ChhotuNavyCard),
                    border = BorderStroke(1.2.dp, NeonBlue.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.clickable {
                                    avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                            ) {
                                ChannelLogoAvatar(
                                    avatarUri = user?.avatarUri ?: "",
                                    contentDescription = user?.username ?: "Profile Photo",
                                    size = 74.dp,
                                    borderWidth = 2.dp,
                                    borderColor = NeonBlue
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = NeonBlueGlow,
                                    modifier = Modifier.align(Alignment.BottomEnd).size(24.dp)
                                ) {
                                    Icon(Icons.Filled.CameraAlt, contentDescription = "Change Photo", tint = Color.White, modifier = Modifier.padding(4.dp))
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = if (prefs.isSignedOut) "Signed Out" else (user?.username ?: "Guest User"),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = user?.email?.ifBlank { user.handle } ?: "@chhotu_user",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NeonBlue
                                )
                                Text(
                                    text = "${user?.handle ?: ""} • ${user?.authProvider ?: "Local"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF9EB4DB)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { showSwitchDialog = true },
                                border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.6f)),
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) {
                                Text("Switch Account", color = NeonBlue)
                            }
                            Button(
                                onClick = onOpenAuth,
                                colors = ButtonDefaults.buttonColors(containerColor = NeonBlueGlow),
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) {
                                Text("Sign In / Up", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Subscription & Usage Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ChhotuNavyCard),
                    border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = AmberGold)
                            Spacer(Modifier.width(8.dp))
                            Text("Subscription & Daily Usage", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Text(
                            text = "Video Plan: ${activeVideoPlan.name} (${activeVideoPlan.perVideoLabel} • ${activeVideoPlan.dailyLimitLabel})",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD6E2FF)
                        )
                        Text(
                            text = "Music Plan: ${activeMusicPlan?.name ?: "No Free Plan"} • Payments logged: ${payments.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF9EB4DB)
                        )
                        Text(
                            text = "Today's Usage: ${subscriptionState.chatsUsedToday} Chats • ${subscriptionState.imagesGeneratedToday} Images • ${subscriptionState.videoSecondsUsedToday}s Video",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonMint
                        )
                        Button(
                            onClick = onOpenPlans,
                            colors = ButtonDefaults.buttonColors(containerColor = AmberGold),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("chhotu_profile_upgrade_btn")
                        ) {
                            Text("Upgrade Plan & View Payment History", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // BharatTube & App Shortcuts
            item {
                Text("Connected Workspaces", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProfileNavRow("BharatTube Channel Profile", "Banner, Logo, Videos, Shorts, Playlists", Icons.Filled.Person, SaffronFlame, onOpenBharatTubeProfile)
                    ProfileNavRow("Creator Studio & Monetization", "Analytics, Payouts & Video Manager", Icons.Filled.VideoLibrary, EmeraldVerified, onOpenCreatorStudio)
                    ProfileNavRow("Settings", "Language, Appearance, Memory, AI & Account", Icons.Filled.Settings, NeonBlue, onOpenSettings)
                    ProfileNavRow("Help & Support", "FAQs, About Chhotu AI, Report Problem", Icons.AutoMirrored.Filled.HelpOutline, Color(0xFFB5C7EA), onOpenSupport)
                    if (user?.isAdmin == true) {
                        ProfileNavRow("Chhotu AI Admin Panel", "Tool limits, Usage stats, Broadcasts & API Key", Icons.Filled.AdminPanelSettings, NeonMint, onOpenChhotuAdmin)
                        ProfileNavRow("Owner Control Center", "BharatTube Revenue Split, Boosts & App Control", Icons.Filled.WorkspacePremium, AmberGold, onOpenOwnerControlCenter)
                    }
                }
            }

            // Logout & Delete Account
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { confirmLogout = true },
                        border = BorderStroke(1.dp, LotusCoral.copy(alpha = 0.65f)),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("chhotu_profile_logout_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = LotusCoral, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Logout", color = LotusCoral)
                    }
                    OutlinedButton(
                        onClick = { confirmDelete = true },
                        enabled = user?.isAdmin != true,
                        border = BorderStroke(1.dp, LotusCoral.copy(alpha = 0.45f)),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("chhotu_profile_delete_btn")
                    ) {
                        Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = LotusCoral, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Delete Account", color = LotusCoral)
                    }
                }
            }
        }
    }

    if (showSwitchDialog) {
        SwitchOrCreateAccountDialog(
            currentUser = user,
            allUsers = allUsers,
            defaultCountry = prefs.preferredCountry,
            defaultLanguage = prefs.preferredLanguage,
            onDismiss = { showSwitchDialog = false },
            onSwitchUser = onSwitchUser,
            onCreateLocalAccount = onCreateLocalAccount
        )
    }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("Logout from Chhotu AI?") },
            text = { Text("You can sign back in or switch accounts anytime.") },
            confirmButton = {
                Button(onClick = { confirmLogout = false; onSignOut() }, colors = ButtonDefaults.buttonColors(containerColor = LotusCoral)) {
                    Text("Logout")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmLogout = false }) { Text("Cancel") }
            }
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete Account Permanently?") },
            text = { Text("This deletes your local profile, saved memories, and chat history on this device.") },
            confirmButton = {
                Button(onClick = { confirmDelete = false; onDeleteAccount() }, colors = ButtonDefaults.buttonColors(containerColor = LotusCoral)) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProfileNavRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = ChhotuNavyCard,
        border = BorderStroke(1.dp, ChhotuNavyBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(12.dp), color = tint.copy(alpha = 0.16f), modifier = Modifier.size(42.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFF9EB4DB))
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Color(0xFF9EB4DB))
        }
    }
}
