package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.audio.UiSoundEffect
import com.example.i18n.AppLocalization
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.LocalSawanColors
import com.example.ui.theme.SawanMusicTheme
import com.example.ui.viewmodel.SawanViewModel

object Routes {
    const val HOME = "home"
    const val DISCOGRAPHY = "discography"
    const val UPLOAD = "upload"
    const val STATISTICS = "statistics"
    const val MORE = "more"
    const val EARNINGS = "earnings"
    const val FAN_MAP = "fan_map"
    const val SAWAN_AI = "sawan_ai"
    const val NOTIFICATIONS = "notifications"
    const val SUPPORT = "support"
    const val SOCIAL_CONNECT = "social_connect"
    const val CREATOR_FEATURES = "creator_features"
    const val ADMIN_PANEL = "admin_panel"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun SawanAppRoot(viewModel: SawanViewModel) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val authSuccess by viewModel.authSuccess.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbar.collectAsStateWithLifecycle()
    val showConfetti by viewModel.showConfetti.collectAsStateWithLifecycle()

    val releases by viewModel.releases.collectAsStateWithLifecycle()
    val tracks by viewModel.tracks.collectAsStateWithLifecycle()
    val earnings by viewModel.earnings.collectAsStateWithLifecycle()
    val payments by viewModel.payments.collectAsStateWithLifecycle()
    val payoutSettings by viewModel.payoutSettings.collectAsStateWithLifecycle()
    val geoStats by viewModel.geoStats.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val tickets by viewModel.tickets.collectAsStateWithLifecycle()
    val socialConnections by viewModel.socialConnections.collectAsStateWithLifecycle()
    val achievements by viewModel.achievements.collectAsStateWithLifecycle()
    val platforms by viewModel.platforms.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()

    val adminUsers by viewModel.adminUsers.collectAsStateWithLifecycle()
    val adminReleases by viewModel.adminReleases.collectAsStateWithLifecycle()
    val adminTickets by viewModel.adminTickets.collectAsStateWithLifecycle()
    val adminPayments by viewModel.adminPayments.collectAsStateWithLifecycle()

    val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
    val aiLoading by viewModel.aiLoading.collectAsStateWithLifecycle()
    val playerState by viewModel.audioPlayer.state.collectAsStateWithLifecycle()

    val strings = remember(prefs.language) { AppLocalization.of(prefs.language) }
    val snackbarHostState = remember { SnackbarHostState() }
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(snackbarMsg) {
        val msg = snackbarMsg
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    SawanMusicTheme(
        themeMode = prefs.themeMode,
        accentPreset = prefs.accentPreset
    ) {
        val user = currentUser
        if (user == null) {
            AuthScreen(
                authError = authError,
                authSuccess = authSuccess,
                animationsEnabled = prefs.animationsEnabled,
                onLogin = { e, p -> viewModel.login(e, p) },
                onSignUp = { e, p, d, a -> viewModel.signUp(e, p, d, a) },
                onResetPassword = { e, p -> viewModel.resetPassword(e, p) },
                onDemoArtist = { viewModel.loginDemoArtist() },
                onDemoAdmin = { viewModel.loginDemoAdmin() },
                onClearMessages = { viewModel.clearAuthMessages() }
            )
        } else {
            key(user.uid) {
                val navController = rememberNavController()
                val navBackStack by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStack?.destination?.route ?: Routes.HOME

                val mainTabs = remember(strings) {
                    listOf(
                        BottomNavTab(Routes.HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
                        BottomNavTab(Routes.DISCOGRAPHY, strings.navDiscography, Icons.Filled.Album, Icons.Outlined.Album, "nav_discography"),
                        BottomNavTab(Routes.UPLOAD, strings.navUpload, Icons.Filled.CloudUpload, Icons.Outlined.CloudUpload, "nav_upload"),
                        BottomNavTab(Routes.STATISTICS, strings.navStatistics, Icons.Filled.BarChart, Icons.Outlined.BarChart, "nav_statistics"),
                        BottomNavTab(Routes.MORE, strings.navMore, Icons.Filled.MoreHoriz, Icons.Outlined.MoreHoriz, "nav_more")
                    )
                }

                val isMainTabRoute = mainTabs.any { it.route == currentRoute }

                fun navigateTab(route: String) {
                    viewModel.playSound(UiSoundEffect.NAVIGATE)
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                fun navigateScreen(route: String) {
                    viewModel.playSound(UiSoundEffect.NAVIGATE)
                    navController.navigate(route) { launchSingleTop = true }
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.surface)
                            )
                        )
                ) {
                    val useSideRail = maxWidth >= 720.dp
                    val ext = LocalSawanColors.current

                    ParticlesBackdrop(enabled = prefs.animationsEnabled)

                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useSideRail && isMainTabRoute) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                header = { SawanBrandHeaderLogo(Modifier.padding(12.dp)) }
                            ) {
                                mainTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTab(tab.route) },
                                        icon = { Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, contentDescription = tab.label) },
                                        label = { Text(tab.label) },
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }

                        Scaffold(
                            containerColor = androidx.compose.ui.graphics.Color.Transparent,
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            contentWindowInsets = WindowInsets.safeDrawing,
                            bottomBar = {
                                Column {
                                    if (playerState.currentTrack != null) {
                                        MiniMusicPlayerBar(
                                            playerState = playerState,
                                            onTogglePlay = { viewModel.audioPlayer.togglePlayPause() },
                                            onNext = { viewModel.audioPlayer.next() },
                                            onExpand = { viewModel.audioPlayer.setFullScreenOpen(true) },
                                            onClose = { viewModel.audioPlayer.stopAndClear() }
                                        )
                                    }
                                    if (!useSideRail && isMainTabRoute) {
                                        NavigationBar(
                                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                                            tonalElevation = 8.dp
                                        ) {
                                            mainTabs.forEach { tab ->
                                                val selected = currentRoute == tab.route
                                                NavigationBarItem(
                                                    selected = selected,
                                                    onClick = { navigateTab(tab.route) },
                                                    icon = {
                                                        Icon(
                                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                            contentDescription = tab.label
                                                        )
                                                    },
                                                    label = { Text(tab.label, maxLines = 1) },
                                                    colors = NavigationBarItemDefaults.colors(
                                                        selectedIconColor = ext.gradientStart,
                                                        selectedTextColor = ext.gradientStart,
                                                        indicatorColor = ext.gradientStart.copy(alpha = 0.16f)
                                                    ),
                                                    modifier = Modifier.testTag(tab.testTag)
                                                )
                                            }
                                        }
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
                                    startDestination = Routes.HOME
                                ) {
                                    composable(Routes.HOME) {
                                        HomeScreen(
                                            user = user,
                                            strings = strings,
                                            demoModeEnabled = prefs.demoModeEnabled,
                                            animationsEnabled = prefs.animationsEnabled,
                                            releases = releases,
                                            tracks = tracks,
                                            earnings = earnings,
                                            notifications = notifications,
                                            announcements = announcements,
                                            onQuickUpload = { navigateTab(Routes.UPLOAD) },
                                            onOpenNotifications = { navigateScreen(Routes.NOTIFICATIONS) },
                                            onOpenEarnings = { navigateScreen(Routes.EARNINGS) },
                                            onOpenStats = { navigateTab(Routes.STATISTICS) },
                                            onOpenSawanAi = { navigateScreen(Routes.SAWAN_AI) },
                                            onOpenFanMap = { navigateScreen(Routes.FAN_MAP) },
                                            onOpenDiscography = { navigateTab(Routes.DISCOGRAPHY) },
                                            onOpenWrapped = { navigateScreen(Routes.CREATOR_FEATURES) },
                                            onOpenCreatorCard = { navigateScreen(Routes.CREATOR_FEATURES) },
                                            onToggleDemoMode = { viewModel.toggleDemoMode(it) },
                                            onPlayRelease = { rel ->
                                                val relTracks = tracks.filter { it.releaseId == rel.releaseId }
                                                viewModel.playTrackList(rel, relTracks, 0)
                                            }
                                        )
                                    }
                                    composable(Routes.DISCOGRAPHY) {
                                        DiscographyScreen(
                                            strings = strings,
                                            demoModeEnabled = prefs.demoModeEnabled,
                                            releases = releases,
                                            tracks = tracks,
                                            onDisableDemo = { viewModel.toggleDemoMode(false) },
                                            onPlayTrackList = { rel, list, idx -> viewModel.playTrackList(rel, list, idx) },
                                            onGoUpload = { navigateTab(Routes.UPLOAD) }
                                        )
                                    }
                                    composable(Routes.UPLOAD) {
                                        UploadReleaseScreen(
                                            user = user,
                                            platforms = platforms,
                                            onPlayPreviewTrack = { t, art, rTitle -> viewModel.playSingleTrack(t, art, rTitle) },
                                            onSubmitRelease = { title, primary, feat, type, genre, sub, lang, rDate, origDate, copy, rec, exp, inst, art, crop, plats, trks, onDone ->
                                                viewModel.submitRelease(title, primary, feat, type, genre, sub, lang, rDate, origDate, copy, rec, exp, inst, art, crop, plats, trks, onDone)
                                            },
                                            onViewDiscography = { navigateTab(Routes.DISCOGRAPHY) }
                                        )
                                    }
                                    composable(Routes.STATISTICS) {
                                        StatisticsScreen(
                                            strings = strings,
                                            demoModeEnabled = prefs.demoModeEnabled,
                                            animationsEnabled = prefs.animationsEnabled,
                                            releases = releases,
                                            tracks = tracks,
                                            earnings = earnings,
                                            geoStats = geoStats,
                                            onDisableDemo = { viewModel.toggleDemoMode(false) },
                                            onOpenEarnings = { navigateScreen(Routes.EARNINGS) },
                                            onOpenFanMap = { navigateScreen(Routes.FAN_MAP) },
                                            onOpenWrapped = { navigateScreen(Routes.CREATOR_FEATURES) },
                                            onOpenShareCard = { navigateScreen(Routes.CREATOR_FEATURES) },
                                            onPlayTrack = { t -> viewModel.playSingleTrack(t) }
                                        )
                                    }
                                    composable(Routes.MORE) {
                                        MoreScreen(
                                            user = user,
                                            strings = strings,
                                            prefs = prefs,
                                            onToggleDemoMode = { viewModel.toggleDemoMode(it) },
                                            onSetThemeMode = { viewModel.setThemeMode(it) },
                                            onSetAccentPreset = { viewModel.setAccentPreset(it) },
                                            onSetSoundsEnabled = { viewModel.setSoundsEnabled(it) },
                                            onSetAnimationsEnabled = { viewModel.setAnimationsEnabled(it) },
                                            onSetLanguage = { viewModel.setLanguage(it) },
                                            onUpdateProfile = { d, a, b, c, g, av, ban -> viewModel.updateProfile(d, a, b, c, g, av, ban) },
                                            onVerifyEmail = { code -> viewModel.verifyEmail(code) },
                                            onChangePassword = { o, n -> viewModel.changePassword(o, n) },
                                            onOpenSocialConnect = { navigateScreen(Routes.SOCIAL_CONNECT) },
                                            onOpenEarnings = { navigateScreen(Routes.EARNINGS) },
                                            onOpenNotifications = { navigateScreen(Routes.NOTIFICATIONS) },
                                            onOpenSupport = { navigateScreen(Routes.SUPPORT) },
                                            onOpenSawanAi = { navigateScreen(Routes.SAWAN_AI) },
                                            onOpenAchievements = { navigateScreen(Routes.CREATOR_FEATURES) },
                                            onOpenAdminPanel = { navigateScreen(Routes.ADMIN_PANEL) },
                                            onLogout = { viewModel.logout() }
                                        )
                                    }
                                    composable(Routes.EARNINGS) {
                                        EarningsScreen(
                                            demoModeEnabled = prefs.demoModeEnabled,
                                            animationsEnabled = prefs.animationsEnabled,
                                            earnings = earnings,
                                            payments = payments,
                                            payoutSettings = payoutSettings,
                                            onBack = { navController.popBackStack() },
                                            onDisableDemo = { viewModel.toggleDemoMode(false) },
                                            onSavePayoutSettings = { m, h, b, r, th -> viewModel.savePayoutSettings(m, h, b, r, th) },
                                            onExportCsv = { cb -> viewModel.exportCsv(cb) },
                                            onExportPdf = { cb -> viewModel.exportPdf(cb) }
                                        )
                                    }
                                    composable(Routes.FAN_MAP) {
                                        FanMapScreen(
                                            demoModeEnabled = prefs.demoModeEnabled,
                                            geoStats = geoStats,
                                            onBack = { navController.popBackStack() },
                                            onDisableDemo = { viewModel.toggleDemoMode(false) }
                                        )
                                    }
                                    composable(Routes.SAWAN_AI) {
                                        SawanAiScreen(
                                            messages = aiMessages,
                                            isLoading = aiLoading,
                                            onBack = { navController.popBackStack() },
                                            onSendPrompt = { mode, prompt -> viewModel.sendAiPrompt(mode, prompt) }
                                        )
                                    }
                                    composable(Routes.NOTIFICATIONS) {
                                        NotificationsScreen(
                                            notifications = notifications,
                                            pushEnabled = prefs.pushNotificationsEnabled,
                                            notifSoundsEnabled = prefs.notificationSoundsEnabled,
                                            onBack = { navController.popBackStack() },
                                            onMarkRead = { viewModel.markNotificationRead(it) },
                                            onMarkAllRead = { viewModel.markAllNotificationsRead() },
                                            onTogglePush = { viewModel.setPushNotificationsEnabled(it) },
                                            onToggleNotifSounds = { viewModel.setNotificationSoundsEnabled(it) }
                                        )
                                    }
                                    composable(Routes.SUPPORT) {
                                        SupportCenterScreen(
                                            tickets = tickets,
                                            onBack = { navController.popBackStack() },
                                            onSubmitTicket = { s, c, d, a, done -> viewModel.submitTicket(s, c, d, a, done) }
                                        )
                                    }
                                    composable(Routes.SOCIAL_CONNECT) {
                                        SocialConnectScreen(
                                            connections = socialConnections,
                                            onBack = { navController.popBackStack() }
                                        )
                                    }
                                    composable(Routes.CREATOR_FEATURES) {
                                        CreatorFeaturesScreen(
                                            user = user,
                                            releases = releases,
                                            tracks = tracks,
                                            earnings = earnings,
                                            achievements = achievements,
                                            demoModeEnabled = prefs.demoModeEnabled,
                                            onBack = { navController.popBackStack() },
                                            onTriggerCelebration = {
                                                viewModel.playSound(UiSoundEffect.ACHIEVEMENT)
                                            }
                                        )
                                    }
                                    composable(Routes.ADMIN_PANEL) {
                                        AdminPanelScreen(
                                            currentUser = user,
                                            users = adminUsers,
                                            releases = adminReleases,
                                            tickets = adminTickets,
                                            payments = adminPayments,
                                            platforms = platforms,
                                            onBack = { navController.popBackStack() },
                                            onUpdateReleaseStatus = { id, st, note -> viewModel.adminUpdateRelease(id, st, note) },
                                            onReplyTicket = { id, st, rep -> viewModel.adminReplyTicket(id, st, rep) },
                                            onTogglePlatform = { id, en -> viewModel.adminTogglePlatform(id, en) },
                                            onPostAnnouncement = { t, m -> viewModel.adminPostAnnouncement(t, m) },
                                            onUpdatePaymentStatus = { id, st -> viewModel.adminUpdatePayment(id, st) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (playerState.isFullScreenOpen && playerState.currentTrack != null) {
                        FullScreenPlayerModal(
                            playerState = playerState,
                            onDismiss = { viewModel.audioPlayer.setFullScreenOpen(false) },
                            onTogglePlay = { viewModel.audioPlayer.togglePlayPause() },
                            onNext = { viewModel.audioPlayer.next() },
                            onPrev = { viewModel.audioPlayer.previous() },
                            onSeek = { viewModel.audioPlayer.seekTo(it) },
                            onVolumeChange = { viewModel.audioPlayer.setVolume(it) },
                            onSelectQueueIndex = { idx -> viewModel.audioPlayer.playQueue(playerState.queue, idx) }
                        )
                    }

                    ConfettiCelebrationOverlay(
                        visible = showConfetti && prefs.animationsEnabled,
                        onDismiss = { viewModel.dismissConfetti() }
                    )
                }
            }
        }
    }
}
