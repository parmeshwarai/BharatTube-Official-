package com.example

import android.app.PictureInPictureParams
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ads.AdMobInterstitialController
import com.example.data.model.VideoEntity
import com.example.data.model.VideoFormat
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.example.ui.components.BharatTab
import com.example.ui.components.BharatTubeBottomBar
import com.example.ui.components.BharatTubeLogoMark
import com.example.ui.components.BharatTubeTopBar
import com.example.ui.components.ChhotuBottomBar
import com.example.ui.components.ChhotuBottomTab
import com.example.ui.components.ChhotuNavigationDrawerContent
import com.example.ui.components.CreateOptionsBottomSheet
import com.example.ui.components.SwitchOrCreateAccountDialog
import com.example.ui.screens.AboutChannelScreen
import com.example.ui.screens.AdvertiserScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CameraCaptureMode
import com.example.ui.screens.CameraCaptureScreen
import com.example.ui.screens.ChannelScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.ChhotuAdminCenterScreen
import com.example.ui.screens.ChhotuAiAssistantScreen
import com.example.ui.screens.ChhotuHistoryMemoryScreen
import com.example.ui.screens.ChhotuHomeScreen
import com.example.ui.screens.ChhotuPlansUsageScreen
import com.example.ui.screens.ChhotuProfileScreen
import com.example.ui.screens.ChhotuToolWorkspaceScreen
import com.example.ui.screens.ChhotuToolsHubScreen
import com.example.ui.screens.CreateChannelScreen
import com.example.ui.screens.CreatePostScreen
import com.example.ui.screens.CreatorStudioScreen
import com.example.ui.screens.EditChannelScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.LiveFeedScreen
import com.example.ui.screens.LiveStreamScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileMenuScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingDetailScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShortsScreen
import com.example.ui.screens.SubscriptionsScreen
import com.example.ui.screens.SuperAdminScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.screens.UploadCheckingFlowScreen
import com.example.ui.screens.UploadDetailsScreen
import com.example.ui.screens.UploadScreen
import com.example.ui.screens.VideoAnalyticsDetailScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.screens.YourVideosScreen
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BharatTubeTheme
import com.example.ui.theme.SaffronFlame
import com.example.ui.viewmodel.BharatTubeViewModel

class MainActivity : ComponentActivity() {
    private lateinit var adMobController: AdMobInterstitialController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        adMobController = AdMobInterstitialController(applicationContext).apply {
            initializeAndPreload()
        }
        setContent {
            val viewModel: BharatTubeViewModel = viewModel(factory = BharatTubeViewModel.Factory)
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()

            BharatTubeTheme(
                darkTheme = prefs.isDarkTheme,
                appearanceMode = prefs.appearanceMode,
                fontSizeMode = prefs.fontSizeMode
            ) {
                BharatTubeApp(
                    viewModel = viewModel,
                    activity = this,
                    adMobController = adMobController,
                    onEnterPip = { enterPipIfSupported() }
                )
            }
        }
    }

    private fun enterPipIfSupported() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))
                .build()
            enterPictureInPictureMode(params)
        }
    }
}

@Composable
fun BharatTubeApp(
    viewModel: BharatTubeViewModel,
    activity: MainActivity,
    adMobController: AdMobInterstitialController,
    onEnterPip: () -> Unit
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }

    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val settings by viewModel.platformSettings.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val allChannels by viewModel.allChannels.collectAsStateWithLifecycle()
    val myChannels by viewModel.myChannels.collectAsStateWithLifecycle()
    val allVideos by viewModel.allVideos.collectAsStateWithLifecycle()
    val recommendedVideos by viewModel.recommendedVideos.collectAsStateWithLifecycle()
    val shortsFeed by viewModel.shortsFeed.collectAsStateWithLifecycle()
    val liveStreams by viewModel.liveStreams.collectAsStateWithLifecycle()
    val uploads by viewModel.uploads.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val playlistRefs by viewModel.playlistRefs.collectAsStateWithLifecycle()
    val allComments by viewModel.allComments.collectAsStateWithLifecycle()
    val watchHistory by viewModel.watchHistory.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val adCampaigns by viewModel.adCampaigns.collectAsStateWithLifecycle()
    val payouts by viewModel.payouts.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val supportTickets by viewModel.supportTickets.collectAsStateWithLifecycle()
    val communityPosts by viewModel.communityPosts.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()
    val chhotuChatHistory by viewModel.chhotuChatHistory.collectAsStateWithLifecycle()
    val chhotuSessions by viewModel.chhotuSessions.collectAsStateWithLifecycle()
    val activeChhotuSessionId by viewModel.activeChhotuSessionId.collectAsStateWithLifecycle()
    val activeSessionMessages by viewModel.activeSessionMessages.collectAsStateWithLifecycle()
    val chhotuMemories by viewModel.chhotuMemories.collectAsStateWithLifecycle()
    val subscriptionState by viewModel.subscriptionState.collectAsStateWithLifecycle()
    val subscriptionPayments by viewModel.subscriptionPayments.collectAsStateWithLifecycle()
    val allSubscriptionStates by viewModel.allSubscriptionStates.collectAsStateWithLifecycle()
    val allSubscriptionPayments by viewModel.allSubscriptionPayments.collectAsStateWithLifecycle()
    val toolUsageLogs by viewModel.toolUsageLogs.collectAsStateWithLifecycle()
    val chhotuErrorReports by viewModel.chhotuErrorReports.collectAsStateWithLifecycle()
    val systemHealthSnapshot by viewModel.systemHealthSnapshot.collectAsStateWithLifecycle()
    val chhotuBusy by viewModel.chhotuBusy.collectAsStateWithLifecycle()
    val aiApiSettingsState by viewModel.aiApiSettingsState.collectAsStateWithLifecycle()
    val aiApiTestBusy by viewModel.aiApiTestBusy.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    val openVideoWithAd: (VideoEntity) -> Unit = { video ->
        if (video.isLive) {
            if (settings.advertisementsEnabled) {
                adMobController.showThenProceed(activity) {
                    navController.navigate("live/${video.id}")
                }
            } else {
                navController.navigate("live/${video.id}")
            }
        } else {
            navController.navigate("player/${video.id}")
        }
    }

    val context = LocalContext.current
    var showCreateSheet by remember { mutableStateOf(false) }
    var showMaintenanceAccountDialog by remember { mutableStateOf(false) }
    var reportTargetVideo by remember { mutableStateOf<VideoEntity?>(null) }
    val shareVideoIntent: (VideoEntity) -> Unit = { video ->
        viewModel.recordVideoShare(video.id)
        val shareText = "Watch '${video.title}' by ${video.channelName} on BharatTube!\nhttps://bharattube.in/watch/${video.id}"
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, video.title)
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share via BharatTube"))
    }
    val boostedUserIds = remember(allUsers) { allUsers.associate { it.uid to it.boostPercent } }
    val isAppBlockedForNonOwner = (!settings.appEnabled || settings.maintenanceMode) && currentUser?.isAdmin != true

    val chhotuTopLevelRoutes = ChhotuBottomTab.entries.map { it.route }.toSet()
    val bharatTubeBottomRoutes = setOf(
        BharatTab.HOME.route,
        "bharattube_home",
        BharatTab.SHORTS.route,
        BharatTab.LIVE.route,
        BharatTab.PROFILE.route
    )
    val isChhotuTab = currentRoute in chhotuTopLevelRoutes
    val isChhotuSection = isChhotuTab || currentRoute?.startsWith("chhotu_") == true
    val isBharatTubeTopLevel = currentRoute in bharatTubeBottomRoutes || currentRoute?.startsWith("shorts") == true
    val showBharatTubeTopBar = currentRoute in setOf(
        BharatTab.HOME.route,
        "bharattube_home",
        BharatTab.LIVE.route,
        "subscriptions",
        "explore"
    )
    val returnToBharatTubeFeed: () -> Unit = {
        navController.navigate(BharatTab.HOME.route) {
            popUpTo(BharatTab.HOME.route) { inclusive = true }
            launchSingleTop = true
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = isChhotuSection,
        drawerContent = {
            ChhotuNavigationDrawerContent(
                user = currentUser,
                currentRoute = currentRoute,
                onNavigate = { targetRoute ->
                    navController.navigate(targetRoute) {
                        launchSingleTop = true
                    }
                },
                onCloseDrawer = {
                    drawerScope.launch { drawerState.close() }
                }
            )
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (showBharatTubeTopBar) {
                    BharatTubeTopBar(
                        unreadNotificationCount = notifications.count { !it.isRead },
                        onChhotuAiClick = {
                            navController.navigate("chhotu_home") { launchSingleTop = true }
                        },
                        onNotificationsClick = { navController.navigate("notifications") },
                        onSearchClick = { navController.navigate("search") }
                    )
                }
            },
            bottomBar = {
                when {
                    isChhotuTab -> {
                        ChhotuBottomBar(
                            currentRoute = currentRoute,
                            onSelectTab = { tab ->
                                navController.navigate(tab.route) {
                                    popUpTo("chhotu_home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                    isBharatTubeTopLevel -> {
                        val activeTabRoute = when {
                            currentRoute?.startsWith("shorts") == true -> BharatTab.SHORTS.route
                            currentRoute == "bharattube_home" -> BharatTab.HOME.route
                            else -> currentRoute
                        }
                        BharatTubeBottomBar(
                            currentRoute = activeTabRoute,
                            onSelectTab = { tab ->
                                navController.navigate(tab.route) {
                                    popUpTo(BharatTab.HOME.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onCreateClick = { showCreateSheet = true }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = BharatTab.HOME.route
                ) {
                    composable("chhotu_home") {
                        ChhotuHomeScreen(
                            user = currentUser,
                            settings = settings,
                            healthSnapshot = systemHealthSnapshot,
                            unreadNotificationCount = notifications.count { !it.isRead },
                            onOpenDrawer = { drawerScope.launch { drawerState.open() } },
                            onOpenPlans = { navController.navigate("chhotu_plans") },
                            onOpenNotifications = { navController.navigate("notifications") },
                            onQuickAsk = { prompt ->
                                val lang = if (prefs.preferredLanguage == "hi") "hi" else "en"
                                viewModel.sendChhotuSessionMessage(
                                    text = prompt,
                                    languageCode = lang,
                                    forceNewSession = true
                                )
                                navController.navigate("chhotu_ai") { launchSingleTop = true }
                            },
                            onOpenTool = { toolId ->
                                if (toolId == "ai_chat") {
                                    navController.navigate("chhotu_ai") { launchSingleTop = true }
                                } else {
                                    navController.navigate("chhotu_tool/$toolId")
                                }
                            },
                            onOpenAllTools = { navController.navigate("chhotu_tools") { launchSingleTop = true } },
                            onOpenBharatTubeFeed = returnToBharatTubeFeed,
                            onOpenShorts = { navController.navigate(BharatTab.SHORTS.route) { launchSingleTop = true } },
                            onOpenStudio = { navController.navigate("studio") },
                            onOpenOwnerControlCenter = { navController.navigate("admin") }
                        )
                    }

                    composable("chhotu_tools") {
                        ChhotuToolsHubScreen(
                            settings = settings,
                            healthSnapshot = systemHealthSnapshot,
                            onOpenTool = { toolId ->
                                if (toolId == "ai_chat") {
                                    navController.navigate("chhotu_ai") { launchSingleTop = true }
                                } else {
                                    navController.navigate("chhotu_tool/$toolId")
                                }
                            },
                            onOpenSettings = { navController.navigate("settings") },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = "chhotu_tool/{toolId}",
                        arguments = listOf(navArgument("toolId") { type = NavType.StringType })
                    ) { entry ->
                        val toolId = entry.arguments?.getString("toolId") ?: "ai_chat"
                        ChhotuToolWorkspaceScreen(
                            toolId = toolId,
                            user = currentUser,
                            settings = settings,
                            subscriptionState = subscriptionState,
                            healthSnapshot = systemHealthSnapshot,
                            isBusy = chhotuBusy,
                            defaultLanguage = prefs.preferredLanguage,
                            onBack = { navController.popBackStack() },
                            onOpenFullChat = { navController.navigate("chhotu_ai") { launchSingleTop = true } },
                            onOpenPlans = { navController.navigate("chhotu_plans") },
                            onOpenAdminCenter = { navController.navigate("chhotu_admin") },
                            onRunTextPrompt = { prompt, lang, aName, aUri, aType ->
                                viewModel.sendChhotuSessionMessage(
                                    text = prompt,
                                    languageCode = lang,
                                    attachmentName = aName,
                                    attachmentUri = aUri,
                                    attachmentType = aType,
                                    toolId = toolId,
                                    forceNewSession = true
                                )
                            },
                            onRunImageGen = viewModel::runImageGenerator,
                            onRunImageUnderstanding = viewModel::runImageUnderstanding,
                            onAttemptVideoOrMusic = viewModel::attemptVideoOrMusicTool,
                            onRunSystemCheck = { viewModel.runChhotuHealthCheck(manualTrigger = true) },
                            onReadDocSnippet = viewModel::readDocumentSnippet,
                            onShowSnackbar = viewModel::showMessage
                        )
                    }

                    composable("chhotu_history") {
                        ChhotuHistoryMemoryScreen(
                            sessions = chhotuSessions,
                            memories = chhotuMemories,
                            memoryEnabled = prefs.memoryEnabled,
                            onOpenSession = { sid ->
                                viewModel.selectChhotuSession(sid)
                                navController.navigate("chhotu_ai") { launchSingleTop = true }
                            },
                            onRenameSession = viewModel::renameChhotuSession,
                            onDeleteSession = viewModel::deleteChhotuSession,
                            onClearAllHistory = viewModel::clearChhotuHistory,
                            onToggleMemoryEnabled = viewModel::setMemoryEnabled,
                            onSaveMemory = viewModel::saveChhotuMemory,
                            onDeleteMemory = viewModel::deleteChhotuMemory,
                            onClearAllMemory = viewModel::clearAllChhotuMemories,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("chhotu_plans") {
                        ChhotuPlansUsageScreen(
                            subscriptionState = subscriptionState,
                            payments = subscriptionPayments,
                            settings = settings,
                            onBack = { navController.popBackStack() },
                            onUpgradeVideoPlan = viewModel::upgradeVideoPlan,
                            onUpgradeMusicPlan = viewModel::upgradeMusicPlan
                        )
                    }

                    composable("chhotu_profile") {
                        ChhotuProfileScreen(
                            user = currentUser,
                            allUsers = allUsers,
                            prefs = prefs,
                            subscriptionState = subscriptionState,
                            payments = subscriptionPayments,
                            onUpdateProfile = viewModel::updateUserProfile,
                            onSwitchUser = viewModel::switchUser,
                            onCreateLocalAccount = viewModel::createLocalAccount,
                            onOpenPlans = { navController.navigate("chhotu_plans") },
                            onOpenSettings = { navController.navigate("settings") },
                            onOpenSupport = { navController.navigate("support") },
                            onOpenAuth = { navController.navigate("auth") },
                            onOpenBharatTubeProfile = { navController.navigate(BharatTab.PROFILE.route) },
                            onOpenCreatorStudio = { navController.navigate("studio") },
                            onOpenChhotuAdmin = { navController.navigate("chhotu_admin") },
                            onOpenOwnerControlCenter = { navController.navigate("admin") },
                            onSignOut = viewModel::signOut,
                            onDeleteAccount = { viewModel.deleteCurrentAccount() },
                            onBackToBharatTube = returnToBharatTubeFeed
                        )
                    }

                    composable("bharattube_home") {
                        HomeScreen(
                            recommendedVideos = recommendedVideos,
                            shorts = shortsFeed,
                            liveStreams = liveStreams,
                            channels = allChannels,
                            selectedCategory = selectedCategory,
                            settings = settings,
                            countryCode = prefs.preferredCountry,
                            languageCode = prefs.preferredLanguage,
                            onSelectCategory = viewModel::selectCategory,
                            onOpenVideo = openVideoWithAd,
                            onOpenShort = { idx -> navController.navigate("shorts?index=$idx") },
                            onOpenLive = openVideoWithAd,
                            onOpenChannel = { chId -> navController.navigate("channel/$chId") },
                            onToggleWatchLater = viewModel::toggleWatchLater,
                            onOpenCreateChannel = { navController.navigate("create_channel") },
                            onOpenSubscriptionsFeed = { navController.navigate("subscriptions") },
                            onOpenTrending = { navController.navigate("explore") },
                            onReportVideo = { reportTargetVideo = it },
                            onShareVideo = shareVideoIntent
                        )
                    }

                    composable(BharatTab.HOME.route) {
                        HomeScreen(
                            recommendedVideos = recommendedVideos,
                            shorts = shortsFeed,
                            liveStreams = liveStreams,
                            channels = allChannels,
                            selectedCategory = selectedCategory,
                            settings = settings,
                            countryCode = prefs.preferredCountry,
                            languageCode = prefs.preferredLanguage,
                            onSelectCategory = viewModel::selectCategory,
                            onOpenVideo = openVideoWithAd,
                            onOpenShort = { idx -> navController.navigate("shorts?index=$idx") },
                            onOpenLive = openVideoWithAd,
                            onOpenChannel = { chId -> navController.navigate("channel/$chId") },
                            onToggleWatchLater = viewModel::toggleWatchLater,
                            onOpenCreateChannel = { navController.navigate("create_channel") },
                            onOpenSubscriptionsFeed = { navController.navigate("subscriptions") },
                            onOpenTrending = { navController.navigate("explore") },
                            onReportVideo = { reportTargetVideo = it },
                            onShareVideo = shareVideoIntent
                        )
                    }

                composable(BharatTab.LIVE.route) {
                    LiveFeedScreen(
                        liveStreams = liveStreams,
                        allVideos = allVideos,
                        channels = allChannels,
                        settings = settings,
                        onOpenLive = openVideoWithAd,
                        onOpenChannel = { chId -> navController.navigate("channel/$chId") },
                        onToggleWatchLater = viewModel::toggleWatchLater,
                        onReportVideo = { reportTargetVideo = it },
                        onStartLive = { navController.navigate("camera?mode=LIVE") }
                    )
                }

                composable("subscriptions") {
                    SubscriptionsScreen(
                        channels = allChannels,
                        videos = allVideos,
                        onOpenVideo = openVideoWithAd,
                        onOpenChannel = { chId -> navController.navigate("channel/$chId") },
                        onToggleSubscribe = viewModel::toggleSubscribe,
                        onToggleWatchLater = viewModel::toggleWatchLater
                    )
                }

                composable("auth") {
                    AuthScreen(
                        allUsers = allUsers,
                        googleLoginEnabled = settings.googleLoginEnabled,
                        onBack = { navController.popBackStack() },
                        onGoogleSignIn = { name, email ->
                            viewModel.signInWithGoogle(name, email) { navController.popBackStack() }
                        },
                        onRequestOtp = viewModel::requestAuthOtp,
                        onVerifyOtpLogin = { phone, otp, displayName ->
                            viewModel.verifyPhoneOtpLogin(phone, otp, displayName) { navController.popBackStack() }
                        },
                        onEmailLogin = { email, password ->
                            viewModel.loginWithEmail(email, password) { navController.popBackStack() }
                        },
                        onEmailRegister = { name, email, password ->
                            viewModel.registerWithEmail(name, email, password) { navController.popBackStack() }
                        },
                        onResetPassword = { identifier, otp, newPassword ->
                            viewModel.resetPasswordWithOtp(identifier, otp, newPassword) { navController.popBackStack() }
                        },
                        onSwitchExistingUser = { uid ->
                            viewModel.switchUser(uid)
                            navController.popBackStack()
                        },
                        onOpenTerms = { navController.navigate("support?tab=2") },
                        onOpenPrivacy = { navController.navigate("support?tab=3") }
                    )
                }

                composable(
                    route = "camera?mode={mode}",
                    arguments = listOf(navArgument("mode") { type = NavType.StringType; defaultValue = "VIDEO" })
                ) { entry ->
                    val modeName = entry.arguments?.getString("mode") ?: "VIDEO"
                    val initialMode = runCatching { CameraCaptureMode.valueOf(modeName) }
                        .getOrDefault(CameraCaptureMode.VIDEO)
                    CameraCaptureScreen(
                        initialMode = initialMode,
                        onBack = { navController.popBackStack() },
                        onMediaReady = { uriString, isShort ->
                            val encoded = Uri.encode(uriString)
                            navController.navigate("upload_details?uri=$encoded&isShort=$isShort")
                        },
                        onStartLive = { streamTitle ->
                            viewModel.startLiveBroadcast(streamTitle) { liveVideo ->
                                navController.navigate("live/${liveVideo.id}") {
                                    popUpTo(BharatTab.HOME.route) { inclusive = false }
                                }
                            }
                        }
                    )
                }

                composable(
                    route = "upload_details?uri={uri}&isShort={isShort}&videoId={videoId}&title={title}&desc={desc}&thumb={thumb}&cat={cat}",
                    arguments = listOf(
                        navArgument("uri") { type = NavType.StringType; defaultValue = "" },
                        navArgument("isShort") { type = NavType.BoolType; defaultValue = false },
                        navArgument("videoId") { type = NavType.StringType; defaultValue = "" },
                        navArgument("title") { type = NavType.StringType; defaultValue = "" },
                        navArgument("desc") { type = NavType.StringType; defaultValue = "" },
                        navArgument("thumb") { type = NavType.StringType; defaultValue = "" },
                        navArgument("cat") { type = NavType.StringType; defaultValue = "Entertainment" }
                    )
                ) { entry ->
                    val decodedUri = Uri.decode(entry.arguments?.getString("uri") ?: "")
                    val isShort = entry.arguments?.getBoolean("isShort") ?: false
                    val existingVideoId = entry.arguments?.getString("videoId")?.ifBlank { null }
                    val initialTitle = Uri.decode(entry.arguments?.getString("title") ?: "")
                    val initialDesc = Uri.decode(entry.arguments?.getString("desc") ?: "")
                    val initialThumb = Uri.decode(entry.arguments?.getString("thumb") ?: "")
                    val initialCat = Uri.decode(entry.arguments?.getString("cat") ?: "Entertainment")
                    UploadDetailsScreen(
                        videoUri = decodedUri,
                        initialIsShort = isShort,
                        initialTitle = initialTitle,
                        initialDescription = initialDesc,
                        initialThumbnailUri = initialThumb,
                        initialCategory = initialCat,
                        playlists = playlists,
                        onBack = { navController.popBackStack() },
                        onCreatePlaylist = viewModel::createPlaylist,
                        onPublish = { title, desc, vidUri, thumbUri, format, vis, cat, tags, allowComments, audience, plId ->
                            viewModel.publishVideoNow(
                                title = title,
                                description = desc,
                                videoUri = vidUri,
                                thumbnailUri = thumbUri,
                                format = format,
                                visibility = vis,
                                category = cat,
                                hashtags = tags,
                                allowComments = allowComments,
                                audienceType = audience,
                                playlistId = plId,
                                existingVideoId = existingVideoId
                            ) { uploadedVideo ->
                                if (settings.chhotuAiEnabled) {
                                    navController.navigate("upload_check/${uploadedVideo.id}") {
                                        popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                } else {
                                    navController.navigate(BharatTab.HOME.route) {
                                        popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                }
                            }
                        }
                    )
                }

                composable(
                    route = "upload_check/{videoId}",
                    arguments = listOf(navArgument("videoId") { type = NavType.StringType })
                ) { entry ->
                    val vidId = entry.arguments?.getString("videoId") ?: ""
                    UploadCheckingFlowScreen(
                        videoId = vidId,
                        observeVideo = viewModel::observeVideo,
                        strictModeEnabled = settings.chhotuAiStrictMode,
                        onBack = { navController.popBackStack() },
                        onGoHome = {
                            navController.navigate(BharatTab.HOME.route) {
                                popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        onFixAndReupload = { v ->
                            val uriEnc = Uri.encode(v.videoUri.ifBlank { "sample_upload://fix/${v.id}" })
                            val titleEnc = Uri.encode(v.title)
                            val descEnc = Uri.encode(v.description)
                            val thumbEnc = Uri.encode(v.thumbnailKey)
                            val catEnc = Uri.encode(v.category)
                            val isShortArg = v.format == com.example.data.model.VideoFormat.SHORT.name
                            navController.navigate(
                                "upload_details?uri=$uriEnc&isShort=$isShortArg&videoId=${v.id}&title=$titleEnc&desc=$descEnc&thumb=$thumbEnc&cat=$catEnc"
                            )
                        },
                        onOpenYourVideos = { navController.navigate("your_videos") }
                    )
                }

                composable("create_post") {
                    val activeChannel = myChannels.firstOrNull() ?: allChannels.firstOrNull()
                    CreatePostScreen(
                        activeChannel = activeChannel,
                        onBack = { navController.popBackStack() },
                        onPublishPost = viewModel::createCommunityPost
                    )
                }

                composable("explore") {
                    ExploreScreen(
                        videos = allVideos,
                        channels = allChannels,
                        currentCountry = prefs.preferredCountry,
                        currentLanguage = prefs.preferredLanguage,
                        boostedUserIds = boostedUserIds,
                        trendingBoostEnabled = settings.trendingBoostEnabled,
                        workBoostPercent = settings.workBoostPercent,
                        onSelectCountry = viewModel::setCountry,
                        onSelectLanguage = viewModel::setLanguage,
                        onOpenVideo = openVideoWithAd,
                        onOpenChannel = { chId -> navController.navigate("channel/$chId") },
                        onToggleSubscribe = viewModel::toggleSubscribe,
                        onToggleWatchLater = viewModel::toggleWatchLater,
                        onReportVideo = { reportTargetVideo = it },
                        onShareVideo = shareVideoIntent
                    )
                }

                composable("upload") {
                    UploadScreen(
                        uploads = uploads,
                        defaultLanguage = prefs.preferredLanguage,
                        defaultCountry = prefs.preferredCountry,
                        onStartUpload = viewModel::startUpload,
                        onPauseUpload = viewModel::pauseUpload,
                        onResumeUpload = viewModel::resumeUpload,
                        onCancelUpload = viewModel::cancelUpload
                    )
                }

                composable(BharatTab.SHORTS.route) {
                    ShortsScreen(
                        shorts = shortsFeed,
                        initialIndex = 0,
                        channels = allChannels,
                        settings = settings,
                        observeComments = viewModel::observeComments,
                        onRecordPlay = viewModel::recordVideoPlay,
                        onToggleLike = viewModel::toggleLike,
                        onToggleSubscribe = viewModel::toggleSubscribe,
                        onAddComment = viewModel::addComment,
                        onOpenChannel = { chId -> navController.navigate("channel/$chId") },
                        currentUser = currentUser,
                        onPinComment = viewModel::togglePinComment,
                        onHideComment = viewModel::toggleHideComment,
                        onDeleteComment = viewModel::deleteComment,
                        onSubmitReport = viewModel::submitReport
                    )
                }

                composable(
                    route = "shorts?index={index}",
                    arguments = listOf(navArgument("index") { type = NavType.IntType; defaultValue = 0 })
                ) { entry ->
                    val idx = entry.arguments?.getInt("index") ?: 0
                    ShortsScreen(
                        shorts = shortsFeed,
                        initialIndex = idx,
                        channels = allChannels,
                        settings = settings,
                        observeComments = viewModel::observeComments,
                        onRecordPlay = viewModel::recordVideoPlay,
                        onToggleLike = viewModel::toggleLike,
                        onToggleSubscribe = viewModel::toggleSubscribe,
                        onAddComment = viewModel::addComment,
                        onOpenChannel = { chId -> navController.navigate("channel/$chId") },
                        currentUser = currentUser,
                        onPinComment = viewModel::togglePinComment,
                        onHideComment = viewModel::toggleHideComment,
                        onDeleteComment = viewModel::deleteComment,
                        onSubmitReport = viewModel::submitReport
                    )
                }

                composable(BharatTab.PROFILE.route) {
                    ProfileScreen(
                        user = currentUser,
                        allUsers = allUsers,
                        myChannels = myChannels,
                        allVideos = allVideos,
                        playlists = playlists,
                        playlistRefs = playlistRefs,
                        prefs = prefs,
                        onSelectChannel = viewModel::setActiveChannel,
                        onCreateChannel = { navController.navigate("create_channel") },
                        onEditChannel = { navController.navigate("edit_channel") },
                        onManageVideos = { navController.navigate("your_videos") },
                        onOpenAbout = { chId -> navController.navigate("about_channel/$chId") },
                        onOpenProfileMenu = { navController.navigate("profile_menu") },
                        onOpenSettings = { navController.navigate("settings") },
                        onOpenOwnerControlCenter = { navController.navigate("admin") },
                        onOpenSearch = { navController.navigate("search") },
                        onOpenChhotuAi = { navController.navigate("chhotu_home") { launchSingleTop = true } },
                        onOpenVideo = openVideoWithAd,
                        onOpenChhotuCheck = { v -> navController.navigate("upload_check/${v.id}") },
                        onOpenPlaylistsLibrary = { navController.navigate("library?tab=4") },
                        onOpenUpload = { navController.navigate("camera?mode=VIDEO") },
                        onSwitchUser = viewModel::switchUser,
                        onCreateLocalAccount = viewModel::createLocalAccount,
                        onSignInBack = viewModel::signInBack,
                        onOpenAuth = { navController.navigate("auth") },
                        onOpenStudio = { navController.navigate("studio") }
                    )
                }

                composable("profile_menu") {
                    val activeChannel = myChannels.firstOrNull { it.id == prefs.activeChannelId }
                        ?: myChannels.firstOrNull()
                    ProfileMenuScreen(
                        user = currentUser,
                        activeChannel = activeChannel,
                        allUsers = allUsers,
                        prefs = prefs,
                        onBack = { navController.popBackStack() },
                        onManageAccount = { navController.navigate("settings/account") },
                        onOpenYourChannel = {
                            navController.navigate(BharatTab.PROFILE.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenHistory = { navController.navigate("library?tab=1") },
                        onOpenYourVideos = { navController.navigate("your_videos") },
                        onOpenDownloads = { navController.navigate("settings/downloads") },
                        onOpenWatchLater = { navController.navigate("library?tab=2") },
                        onOpenSettings = { navController.navigate("settings") },
                        onOpenHelpFeedback = { navController.navigate("support") },
                        onOpenCreatorStudio = { navController.navigate("studio") },
                        onOpenChhotuAi = { navController.navigate("chhotu_home") { launchSingleTop = true } },
                        onOpenChat = { navController.navigate("chat") },
                        onOpenAdvertiser = { navController.navigate("advertiser") },
                        onOpenSuperAdmin = { navController.navigate("admin") },
                        onOpenChhotuAdmin = { navController.navigate("chhotu_admin") },
                        onSwitchUser = viewModel::switchUser,
                        onCreateLocalAccount = viewModel::createLocalAccount,
                        onSignOut = viewModel::signOut,
                        onOpenLikedVideos = { navController.navigate("library?tab=3") },
                        onOpenAuth = { navController.navigate("auth") }
                    )
                }

                composable("edit_channel") {
                    val activeChannel = myChannels.firstOrNull { it.id == prefs.activeChannelId }
                        ?: myChannels.firstOrNull()
                    EditChannelScreen(
                        channel = activeChannel,
                        onBack = { navController.popBackStack() },
                        onSave = viewModel::saveChannelEdit
                    )
                }

                composable("your_videos") {
                    val activeChannel = myChannels.firstOrNull { it.id == prefs.activeChannelId }
                        ?: myChannels.firstOrNull()
                    YourVideosScreen(
                        channel = activeChannel,
                        myChannels = myChannels,
                        allVideos = allVideos,
                        onBack = { navController.popBackStack() },
                        onUploadClick = { navController.navigate("camera?mode=VIDEO") },
                        onOpenProfileMenu = { navController.navigate("profile_menu") },
                        onOpenVideo = openVideoWithAd,
                        onOpenChhotuCheck = { v -> navController.navigate("upload_check/${v.id}") },
                        onOpenAnalytics = { v -> navController.navigate("video_analytics/${v.id}") },
                        onUpdateVideo = viewModel::updateVideoMetadata,
                        onToggleHideVideo = viewModel::toggleHideVideo,
                        onDeleteVideo = viewModel::deleteVideo
                    )
                }

                composable(
                    route = "about_channel/{channelId}",
                    arguments = listOf(navArgument("channelId") { type = NavType.StringType })
                ) { entry ->
                    val chId = entry.arguments?.getString("channelId") ?: ""
                    val targetChannel = allChannels.firstOrNull { it.id == chId }
                        ?: myChannels.firstOrNull()
                    val chVideos = allVideos.filter { it.channelId == targetChannel?.id }
                    AboutChannelScreen(
                        channel = targetChannel,
                        channelVideos = chVideos,
                        countryCode = prefs.preferredCountry,
                        onBack = { navController.popBackStack() },
                        onReportChannel = viewModel::submitReport
                    )
                }

                composable("settings") {
                    SettingsScreen(
                        onBack = { navController.popBackStack() },
                        onOpenSection = { section -> navController.navigate("settings/$section") },
                        onOpenSupport = { navController.navigate("support") },
                        onSignOut = viewModel::signOut,
                        user = currentUser,
                        aiApiState = aiApiSettingsState,
                        aiApiTestBusy = aiApiTestBusy,
                        onSaveAiApiKey = viewModel::saveAdminOpenAiKey,
                        onTestAiApiConnection = viewModel::testAdminOpenAiConnection,
                        onClearAiApiKey = viewModel::clearAdminOpenAiKey,
                        onOpenPlans = { navController.navigate("chhotu_plans") },
                        onOpenMemoryHistory = { navController.navigate("chhotu_history") }
                    )
                }

                composable(
                    route = "settings/{section}",
                    arguments = listOf(navArgument("section") { type = NavType.StringType })
                ) { entry ->
                    val section = entry.arguments?.getString("section") ?: "general"
                    val activeChannel = myChannels.firstOrNull { it.id == prefs.activeChannelId }
                        ?: myChannels.firstOrNull()
                    SettingDetailScreen(
                        sectionId = section,
                        user = currentUser,
                        activeChannel = activeChannel,
                        allUsers = allUsers,
                        allVideos = allVideos,
                        prefs = prefs,
                        onBack = { navController.popBackStack() },
                        onToggleDarkTheme = viewModel::toggleDarkTheme,
                        onSelectLanguage = viewModel::setLanguage,
                        onSelectCountry = viewModel::setCountry,
                        onToggleRestrictedMode = viewModel::toggleRestrictedMode,
                        onUpdateProfile = viewModel::updateUserProfile,
                        onSwitchUser = viewModel::switchUser,
                        onCreateLocalAccount = viewModel::createLocalAccount,
                        onOpenEditChannel = { navController.navigate("edit_channel") },
                        onOpenCreatorStudio = { navController.navigate("studio") },
                        onOpenNotificationsCenter = { navController.navigate("notifications") },
                        onOpenHistoryLibrary = { navController.navigate("library?tab=1") },
                        onOpenSupport = { navController.navigate("support") },
                        onOpenChhotuAi = { navController.navigate("chhotu_home") { launchSingleTop = true } },
                        onOpenVideo = openVideoWithAd,
                        onSetPushOptIn = viewModel::setPushOptIn,
                        onSetNotifyUploads = viewModel::setNotifyUploads,
                        onSetNotifyComments = viewModel::setNotifyComments,
                        onSetNotifyLive = viewModel::setNotifyLive,
                        onSetPlaybackAutoPlay = viewModel::setPlaybackAutoPlayNext,
                        onSetPlaybackQuality = viewModel::setPlaybackDefaultQuality,
                        onSetPlaybackCaptions = viewModel::setPlaybackCaptionsEnabled,
                        onSetPlaybackDataSaver = viewModel::setPlaybackDataSaver,
                        onSetDownloadsWifiOnly = viewModel::setDownloadsWifiOnly,
                        onSetDownloadsQuality = viewModel::setDownloadsQuality,
                        onToggleDownloadVideo = viewModel::toggleDownloadVideo,
                        onClearDownloads = viewModel::clearDownloads,
                        onSetPrivacySubsPrivate = viewModel::setPrivacySubscriptionsPrivate,
                        onSetPrivacyPlaylistsPrivate = viewModel::setPrivacyPlaylistsPrivate,
                        onToggleHistoryPaused = viewModel::toggleHistoryPaused,
                        onClearWatchHistory = viewModel::clearWatchHistory,
                        onClearSearchHistory = viewModel::clearSearchHistory,
                        onSignOut = viewModel::signOut,
                        onOpenAuth = { navController.navigate("auth") },
                        onOpenTerms = { navController.navigate("support?tab=2") },
                        onOpenPrivacy = { navController.navigate("support?tab=3") },
                        healthSnapshot = systemHealthSnapshot,
                        onSetAppearanceMode = viewModel::setAppearanceMode,
                        onSetFontSizeMode = viewModel::setFontSizeMode,
                        onSetMemoryEnabled = viewModel::setMemoryEnabled,
                        onSetAiResponseStyle = viewModel::setAiResponseStyle,
                        onSetAiResponseLanguage = viewModel::setAiResponseLanguage,
                        onSetAiAutoVoiceReply = viewModel::setAiAutoVoiceReply,
                        onSetNotifyAiUpdates = viewModel::setNotifyAiUpdates,
                        onSetNotifySubscriptionAlerts = viewModel::setNotifySubscriptionAlerts,
                        onChangePassword = viewModel::changePassword,
                        onDeleteAccount = { viewModel.deleteCurrentAccount() },
                        onOpenMemoryManager = { navController.navigate("chhotu_history") }
                    )
                }

                composable(
                    route = "player/{videoId}",
                    arguments = listOf(navArgument("videoId") { type = NavType.StringType })
                ) { entry ->
                    val videoId = entry.arguments?.getString("videoId") ?: ""
                    val downloadedIds = remember(prefs.downloadedVideoIdsCsv) {
                        prefs.downloadedVideoIdsCsv.split(",").filter { it.isNotBlank() }.toSet()
                    }
                    VideoPlayerScreen(
                        videoId = videoId,
                        observeVideo = viewModel::observeVideo,
                        observeComments = viewModel::observeComments,
                        allVideos = allVideos,
                        channels = allChannels,
                        playlists = playlists,
                        settings = settings,
                        userLanguage = prefs.preferredLanguage,
                        onBack = { navController.popBackStack() },
                        onRecordPlay = viewModel::recordVideoPlay,
                        onSavePosition = viewModel::savePlaybackPosition,
                        onSelectQuality = viewModel::updatePlaybackQuality,
                        onToggleLike = viewModel::toggleLike,
                        onToggleWatchLater = viewModel::toggleWatchLater,
                        onToggleSubscribe = viewModel::toggleSubscribe,
                        onToggleBell = viewModel::toggleChannelBell,
                        onAddComment = viewModel::addComment,
                        onLikeComment = viewModel::likeComment,
                        onAddToPlaylist = viewModel::addVideoToPlaylist,
                        onOpenVideo = openVideoWithAd,
                        onOpenChannel = { chId -> navController.navigate("channel/$chId") },
                        onSubmitReport = viewModel::submitReport,
                        onEnterPip = onEnterPip,
                        onShareVideo = viewModel::recordVideoShare,
                        currentUser = currentUser,
                        isDownloaded = videoId in downloadedIds,
                        onToggleDislike = viewModel::toggleDislike,
                        onToggleDownload = viewModel::toggleDownloadVideo,
                        onPinComment = viewModel::togglePinComment,
                        onHideComment = viewModel::toggleHideComment,
                        onDeleteComment = viewModel::deleteComment
                    )
                }

                composable(
                    route = "live/{videoId}",
                    arguments = listOf(navArgument("videoId") { type = NavType.StringType })
                ) { entry ->
                    val videoId = entry.arguments?.getString("videoId") ?: ""
                    LiveStreamScreen(
                        videoId = videoId,
                        observeVideo = viewModel::observeVideo,
                        user = currentUser,
                        messages = chatMessages,
                        onBack = { navController.popBackStack() },
                        onSendLiveChat = { rId, rTitle, isGrp, txt -> viewModel.sendChatMessage(rId, rTitle, isGrp, txt) },
                        onReportStream = { v -> viewModel.submitReport("LIVE_STREAM", v.id, v.title, "Stream Report", "Reported from Live player") }
                    )
                }

                composable(
                    route = "channel/{channelId}",
                    arguments = listOf(navArgument("channelId") { type = NavType.StringType })
                ) { entry ->
                    val chId = entry.arguments?.getString("channelId") ?: ""
                    ChannelScreen(
                        channelId = chId,
                        observeChannel = viewModel::observeChannel,
                        allVideos = allVideos,
                        communityPosts = communityPosts,
                        currentUserId = currentUser?.uid ?: "",
                        onBack = { navController.popBackStack() },
                        onToggleSubscribe = viewModel::toggleSubscribe,
                        onToggleBell = viewModel::toggleChannelBell,
                        onOpenVideo = openVideoWithAd,
                        onToggleWatchLater = viewModel::toggleWatchLater,
                        onCreatePost = viewModel::createCommunityPost,
                        onUpdateChannel = viewModel::updateChannel,
                        onReportVideo = { reportTargetVideo = it }
                    )
                }

                composable("create_channel") {
                    CreateChannelScreen(
                        onBack = { navController.popBackStack() },
                        onCreateChannel = { name, handle, desc, cat, links, avatar, banner ->
                            viewModel.createChannel(name, handle, desc, cat, links, avatar, banner) {
                                navController.popBackStack()
                            }
                        }
                    )
                }

                composable("studio") {
                    CreatorStudioScreen(
                        user = currentUser,
                        myChannels = myChannels,
                        allChannels = allChannels,
                        allVideos = allVideos,
                        allComments = allComments,
                        payouts = payouts,
                        settings = settings,
                        countryCode = prefs.preferredCountry,
                        onBack = { navController.popBackStack() },
                        onOpenNotifications = { navController.navigate("notifications") },
                        onOpenSettings = { navController.navigate("settings") },
                        onOpenVideoAnalytics = { v -> navController.navigate("video_analytics/${v.id}") },
                        onOpenChhotuCheck = { v -> navController.navigate("upload_check/${v.id}") },
                        onInitiatePayout = viewModel::initiatePayout,
                        onSavePayoutMethod = viewModel::updatePayoutMethodDetails,
                        onUploadVideo = { navController.navigate("camera?mode=VIDEO") },
                        onCreateShort = { navController.navigate("camera?mode=SHORT") },
                        onGoLive = { navController.navigate("camera?mode=LIVE") },
                        onUpdateVideo = viewModel::updateVideoMetadata,
                        onDeleteVideo = viewModel::deleteVideo,
                        onAddCommentReply = viewModel::addComment,
                        onPinComment = viewModel::togglePinComment,
                        onHideComment = viewModel::toggleHideComment,
                        onDeleteComment = viewModel::deleteComment
                    )
                }

                composable(
                    route = "video_analytics/{videoId}",
                    arguments = listOf(navArgument("videoId") { type = NavType.StringType })
                ) { entry ->
                    val vidId = entry.arguments?.getString("videoId") ?: ""
                    VideoAnalyticsDetailScreen(
                        videoId = vidId,
                        observeVideo = viewModel::observeVideo,
                        observeComments = viewModel::observeComments,
                        user = currentUser,
                        settings = settings,
                        countryCode = prefs.preferredCountry,
                        onBack = { navController.popBackStack() },
                        onShareAnalytics = { v -> viewModel.recordVideoShare(v.id) }
                    )
                }

                composable("admin") {
                    SuperAdminScreen(
                        currentUser = currentUser,
                        settings = settings,
                        users = allUsers,
                        channels = allChannels,
                        videos = allVideos,
                        payouts = payouts,
                        reports = reports,
                        auditLogs = auditLogs,
                        onBack = { navController.popBackStack() },
                        onOpenChhotuAdmin = { navController.navigate("chhotu_admin") },
                        onUpdateSettings = viewModel::updatePlatformSettings,
                        onModerateUser = viewModel::moderateUser,
                        onWarnUser = viewModel::warnUser,
                        onBlockUser = viewModel::blockUserEngagement,
                        onLimitUser = viewModel::limitUserWork,
                        onBoostUser = viewModel::boostUserWork,
                        onTriggerAutoPayoutSweep = viewModel::triggerAutoPayoutSweep,
                        onUpdatePayoutStatus = viewModel::updatePayoutStatus,
                        onResolveReport = viewModel::resolveReport,
                        onSetChannelVerified = viewModel::setChannelVerified,
                        onSetChannelMonetization = viewModel::setChannelMonetization,
                        aiApiState = aiApiSettingsState,
                        aiApiTestBusy = aiApiTestBusy,
                        onSaveAiApiKey = viewModel::saveAdminOpenAiKey,
                        onTestAiApiConnection = viewModel::testAdminOpenAiConnection,
                        onClearAiApiKey = viewModel::clearAdminOpenAiKey
                    )
                }

                composable("chhotu_ai") {
                    ChhotuAiAssistantScreen(
                        user = currentUser,
                        settings = settings,
                        messages = activeSessionMessages.ifEmpty { chhotuChatHistory },
                        healthSnapshot = systemHealthSnapshot,
                        isBusy = chhotuBusy,
                        defaultLanguage = prefs.preferredLanguage,
                        onBack = { navController.popBackStack() },
                        onOpenAdminControlCenter = { navController.navigate("chhotu_admin") },
                        onSendMessage = viewModel::sendChhotuMessage,
                        onClearHistory = viewModel::clearChhotuHistory,
                        onShowSnackbar = viewModel::showMessage,
                        sessions = chhotuSessions,
                        activeSessionId = activeChhotuSessionId,
                        memoryEnabled = prefs.memoryEnabled,
                        autoVoiceReplyDefault = prefs.aiAutoVoiceReply,
                        onSelectSession = { sid -> viewModel.selectChhotuSession(sid) },
                        onStartNewChat = { viewModel.startNewChhotuSession("New Chat") },
                        onSendRichMessage = { text, lang, aName, aUri, aType ->
                            viewModel.sendChhotuSessionMessage(text, lang, aName, aUri, aType)
                        },
                        onRegenerateMessage = viewModel::regenerateChhotuMessage,
                        onEditAndRegenerate = viewModel::editAndRegenerateChhotuMessage,
                        onAnalyzeImageWithVision = { uri, q, lang, onDone ->
                            viewModel.runImageUnderstanding(uri, q, lang) { res ->
                                res.onSuccess(onDone)
                                res.onFailure { err -> onDone(err.message ?: "Vision API Not Connected") }
                            }
                        },
                        onOpenMemoryManager = { navController.navigate("chhotu_history") },
                        showBackButton = true
                    )
                }

                composable("chhotu_admin") {
                    ChhotuAdminCenterScreen(
                        currentUser = currentUser,
                        settings = settings,
                        users = allUsers,
                        channels = allChannels,
                        videos = allVideos,
                        payouts = payouts,
                        reports = reports,
                        auditLogs = auditLogs,
                        chhotuErrorReports = chhotuErrorReports,
                        healthSnapshot = systemHealthSnapshot,
                        isChecking = chhotuBusy,
                        onBack = { navController.popBackStack() },
                        onRunSystemCheck = { viewModel.runChhotuHealthCheck(manualTrigger = true) },
                        onResolveErrorReport = viewModel::resolveChhotuErrorReport,
                        onExecuteConfirmedAction = viewModel::executeConfirmedAdminAction,
                        aiApiState = aiApiSettingsState,
                        aiApiTestBusy = aiApiTestBusy,
                        onSaveAiApiKey = viewModel::saveAdminOpenAiKey,
                        onTestAiApiConnection = viewModel::testAdminOpenAiConnection,
                        onClearAiApiKey = viewModel::clearAdminOpenAiKey,
                        subscriptions = allSubscriptionStates,
                        payments = allSubscriptionPayments,
                        toolLogs = toolUsageLogs,
                        onToggleToolEnabled = viewModel::toggleToolEnabled,
                        onUpdateAiProviderAndLimits = viewModel::updateAiProviderAndLimits,
                        onBroadcastNotification = viewModel::broadcastNotification
                    )
                }

                composable("advertiser") {
                    AdvertiserScreen(
                        campaigns = adCampaigns,
                        settings = settings,
                        isAdmin = currentUser?.isAdmin == true,
                        onBack = { navController.popBackStack() },
                        onCreateCampaign = viewModel::createAdCampaign,
                        onReviewCampaign = viewModel::reviewAdCampaign
                    )
                }

                composable("search") {
                    SearchScreen(
                        videos = allVideos,
                        channels = allChannels,
                        history = searchHistory,
                        boostedUserIds = boostedUserIds,
                        searchBoostEnabled = settings.searchBoostEnabled,
                        workBoostPercent = settings.workBoostPercent,
                        onBack = { navController.popBackStack() },
                        onRecordSearch = viewModel::recordSearch,
                        onClearHistory = viewModel::clearSearchHistory,
                        onOpenVideo = openVideoWithAd,
                        onOpenChannel = { chId -> navController.navigate("channel/$chId") },
                        onToggleWatchLater = viewModel::toggleWatchLater,
                        onVoiceUnavailable = { viewModel.showMessage("Voice search requires Google Speech Services on this device.") },
                        onReportVideo = { reportTargetVideo = it },
                        onShareVideo = shareVideoIntent
                    )
                }

                composable("notifications") {
                    NotificationsScreen(
                        notifications = notifications,
                        onBack = { navController.popBackStack() },
                        onMarkAllRead = viewModel::markNotificationsRead
                    )
                }

                composable("chat") {
                    ChatScreen(
                        user = currentUser,
                        messages = chatMessages,
                        onBack = { navController.popBackStack() },
                        onSendMessage = viewModel::sendChatMessage,
                        onReportChat = { rId, rTitle ->
                            viewModel.submitReport("CHAT", rId, rTitle, "Chat Safety", "Reported conversation for moderation")
                        }
                    )
                }

                composable(
                    route = "library?tab={tab}",
                    arguments = listOf(navArgument("tab") { type = NavType.IntType; defaultValue = 0 })
                ) { entry ->
                    val initialTab = entry.arguments?.getInt("tab") ?: 0
                    LibraryScreen(
                        videos = allVideos,
                        channels = allChannels,
                        watchHistory = watchHistory,
                        playlists = playlists,
                        playlistRefs = playlistRefs,
                        historyPaused = prefs.historyPaused,
                        initialTab = initialTab,
                        onBack = { navController.popBackStack() },
                        onToggleHistoryPaused = viewModel::toggleHistoryPaused,
                        onClearHistory = viewModel::clearWatchHistory,
                        onCreatePlaylist = viewModel::createPlaylist,
                        onDeletePlaylist = viewModel::deletePlaylist,
                        onOpenVideo = openVideoWithAd,
                        onOpenChannel = { chId -> navController.navigate("channel/$chId") },
                        onToggleWatchLater = viewModel::toggleWatchLater,
                        onRemoveFromPlaylist = viewModel::removeVideoFromPlaylist,
                        onReportVideo = { reportTargetVideo = it },
                        onShareVideo = shareVideoIntent
                    )
                }

                composable(
                    route = "support?tab={tab}",
                    arguments = listOf(navArgument("tab") { type = NavType.IntType; defaultValue = 0 })
                ) { entry ->
                    val tab = entry.arguments?.getInt("tab") ?: 0
                    SupportScreen(
                        tickets = supportTickets,
                        initialTab = tab,
                        onBack = { navController.popBackStack() },
                        onSubmitTicket = viewModel::submitSupportTicket
                    )
                }
            }
        }
    }
    }

    if (isAppBlockedForNonOwner) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0E1016))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF151822),
                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("app_maintenance_overlay")
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BharatTubeLogoMark(modifier = Modifier.size(56.dp))
                    Text(
                        text = if (!settings.appEnabled) "BharatTube is Currently Paused" else "Maintenance Mode Active",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (!settings.appEnabled) {
                            "The BharatTube platform is temporarily turned off by the Owner. Please check back shortly."
                        } else {
                            "We are performing scheduled upgrades to BharatTube. Normal access will resume soon."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFA0A5B8),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = { showMaintenanceAccountDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronFlame),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("maintenance_switch_account_button")
                    ) {
                        Text("Owner / Switch Account", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showMaintenanceAccountDialog) {
        SwitchOrCreateAccountDialog(
            currentUser = currentUser,
            allUsers = allUsers,
            defaultCountry = prefs.preferredCountry,
            defaultLanguage = prefs.preferredLanguage,
            onDismiss = { showMaintenanceAccountDialog = false },
            onSwitchUser = viewModel::switchUser,
            onCreateLocalAccount = viewModel::createLocalAccount
        )
    }

    if (showCreateSheet) {
        CreateOptionsBottomSheet(
            onDismiss = { showCreateSheet = false },
            onUploadVideo = {
                showCreateSheet = false
                navController.navigate("camera?mode=VIDEO")
            },
            onCreateShort = {
                showCreateSheet = false
                navController.navigate("camera?mode=SHORT")
            },
            onGoLive = {
                showCreateSheet = false
                navController.navigate("camera?mode=LIVE")
            },
            onCreatePost = {
                showCreateSheet = false
                navController.navigate("create_post")
            }
        )
    }

    reportTargetVideo?.let { target ->
        var selectedReason by remember(target.id) { mutableStateOf("Spam or Misleading") }
        var extraDetails by remember(target.id) { mutableStateOf("") }
        val reasons = listOf(
            "Spam or Misleading",
            "Abusive / Harassment",
            "Copyright Violation",
            "Violence or Unsafe",
            "Misinformation"
        )
        AlertDialog(
            onDismissRequest = { reportTargetVideo = null },
            title = { Text("Report Content") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = target.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    reasons.forEach { reason ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedReason = reason }
                        ) {
                            RadioButton(
                                selected = selectedReason == reason,
                                onClick = { selectedReason = reason }
                            )
                            Text(reason, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    OutlinedTextField(
                        value = extraDetails,
                        onValueChange = { extraDetails = it },
                        label = { Text("Details (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val targetType = when {
                            target.isLive -> "LIVE_STREAM"
                            target.format == VideoFormat.SHORT.name -> "SHORT"
                            else -> "VIDEO"
                        }
                        viewModel.submitReport(
                            targetType,
                            target.id,
                            target.title,
                            selectedReason,
                            extraDetails.ifBlank { "Reported from BharatTube feed" }
                        )
                        reportTargetVideo = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronFlame)
                ) { Text("Submit Report") }
            },
            dismissButton = {
                TextButton(onClick = { reportTargetVideo = null }) { Text("Cancel") }
            }
        )
    }
}
