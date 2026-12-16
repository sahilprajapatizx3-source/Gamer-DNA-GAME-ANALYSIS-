package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.auth.signOutUser
import com.example.data.GamerDnaRepository
import com.example.data.UiState
import com.example.ui.GamerDnaViewModel
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ClipsScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.JourneyScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RewardsCertificateScreen
import com.example.ui.theme.AshGrey
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.DeepCrimsonContainer
import com.example.ui.theme.GamerDnaTheme
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VerifiedEmeraldContainer
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_HOME = "home"
const val ROUTE_JOURNEY = "journey"
const val ROUTE_LEADERBOARD = "leaderboard"
const val ROUTE_CLIPS = "clips"
const val ROUTE_PROFILE = "profile"
const val ROUTE_REWARDS = "rewards"
const val ROUTE_ADMIN = "admin"

private enum class MainTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(ROUTE_HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    JOURNEY(ROUTE_JOURNEY, "30-Day", Icons.Filled.MilitaryTech, Icons.Outlined.MilitaryTech),
    LEADERBOARD(ROUTE_LEADERBOARD, "Ranks", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    CLIPS(ROUTE_CLIPS, "Clips", Icons.Filled.VideoLibrary, Icons.Outlined.VideoLibrary),
    PROFILE(ROUTE_PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GamerDnaTheme {
                GamerDnaRootApp()
            }
        }
    }
}

@Composable
fun GamerDnaRootApp() {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            AuthenticatedGamerDnaShell(
                currentUserId = user.uid,
                userEmail = user.email
            )
        }
    }
}

@Composable
private fun AuthenticatedGamerDnaShell(
    currentUserId: String,
    userEmail: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: GamerDnaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GamerDnaViewModel(GamerDnaRepository(db), currentUserId)
            }
        }
    )

    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val feedback by viewModel.feedback.collectAsStateWithLifecycle()

    val myProfileState by viewModel.myProfileState.collectAsStateWithLifecycle()
    val missionsState by viewModel.missionsState.collectAsStateWithLifecycle()
    val mySubmissionsState by viewModel.mySubmissionsState.collectAsStateWithLifecycle()
    val myPerformanceLogsState by viewModel.myPerformanceLogsState.collectAsStateWithLifecycle()
    val publicPlayersState by viewModel.publicPlayersState.collectAsStateWithLifecycle()
    val publicClipsState by viewModel.publicClipsState.collectAsStateWithLifecycle()
    val myClipsState by viewModel.myClipsState.collectAsStateWithLifecycle()
    val myCertificateState by viewModel.myCertificateState.collectAsStateWithLifecycle()

    val adminPlayersState by viewModel.adminPlayersState.collectAsStateWithLifecycle()
    val adminSubmissionsState by viewModel.adminSubmissionsState.collectAsStateWithLifecycle()
    val adminLogsState by viewModel.adminPerformanceLogsState.collectAsStateWithLifecycle()
    val adminClipsState by viewModel.adminClipsState.collectAsStateWithLifecycle()
    val adminCertsState by viewModel.adminCertificatesState.collectAsStateWithLifecycle()

    var currentTabRoute by rememberSaveable { mutableStateOf(ROUTE_HOME) }
    var activeOverlayRoute by rememberSaveable { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedback) {
        val current = feedback
        if (current != null) {
            snackbarHostState.showSnackbar(current.text)
            viewModel.clearFeedback()
        }
    }

    val profile = (myProfileState as? UiState.Success)?.data
    val myClips = (myClipsState as? UiState.Success)?.data.orEmpty()
    val certificate = (myCertificateState as? UiState.Success)?.data

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        val useNavRail = maxWidth >= 680.dp

        Scaffold(
            containerColor = ObsidianVoid,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    val isErr = feedback?.isError == true
                    Snackbar(
                        snackbarData = data,
                        containerColor = if (isErr) DangerRedContainer else VerifiedEmeraldContainer,
                        contentColor = PureWhite
                    )
                }
            },
            bottomBar = {
                if (!useNavRail && activeOverlayRoute == null) {
                    NavigationBar(
                        containerColor = ObsidianSurface,
                        tonalElevation = 0.dp
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTabRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTabRoute = tab.route },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NeonCrimson,
                                    selectedTextColor = NeonCrimson,
                                    indicatorColor = DeepCrimsonContainer,
                                    unselectedIconColor = AshGrey,
                                    unselectedTextColor = AshGrey
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail && activeOverlayRoute == null) {
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTabRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTabRoute = tab.route },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NeonCrimson,
                                    selectedTextColor = NeonCrimson,
                                    indicatorColor = DeepCrimsonContainer,
                                    unselectedIconColor = AshGrey,
                                    unselectedTextColor = AshGrey
                                ),
                                modifier = Modifier.testTag("rail_tab_${tab.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    val activeScreen = activeOverlayRoute ?: currentTabRoute
                    Crossfade(targetState = activeScreen, label = "gamer_dna_screen") { screen ->
                        when (screen) {
                            ROUTE_HOME -> HomeDashboardScreen(
                                profileState = myProfileState,
                                myClipsState = myClipsState,
                                publicClipsState = publicClipsState,
                                performanceLogsState = myPerformanceLogsState,
                                certificateState = myCertificateState,
                                isAdmin = isAdmin,
                                isBusy = isBusy,
                                onNavigateJourney = { currentTabRoute = ROUTE_JOURNEY },
                                onNavigateClips = { currentTabRoute = ROUTE_CLIPS },
                                onNavigateProfile = { currentTabRoute = ROUTE_PROFILE },
                                onOpenRewards = { activeOverlayRoute = ROUTE_REWARDS },
                                onOpenAdmin = { activeOverlayRoute = ROUTE_ADMIN },
                                onSubmitMatchEvidence = { name, mode, elims, deaths, won, dmg, place, shot, notes, done ->
                                    viewModel.submitPerformanceEvidence(name, mode, elims, deaths, won, dmg, place, shot, notes, done)
                                }
                            )

                            ROUTE_JOURNEY -> JourneyScreen(
                                profile = profile,
                                missionsState = missionsState,
                                submissionsState = mySubmissionsState,
                                isBusy = isBusy,
                                onOpenRewards = { activeOverlayRoute = ROUTE_REWARDS },
                                onSubmitMission = { name, mission, summary, shot, video, kills, matches, wins, existing, done ->
                                    viewModel.submitMission(name, mission, summary, shot, video, kills, matches, wins, existing, done)
                                }
                            )

                            ROUTE_LEADERBOARD -> LeaderboardScreen(
                                publicPlayersState = publicPlayersState,
                                currentUserId = currentUserId
                            )

                            ROUTE_CLIPS -> ClipsScreen(
                                profile = profile,
                                currentUserId = currentUserId,
                                publicClipsState = publicClipsState,
                                myClipsState = myClipsState,
                                isBusy = isBusy,
                                onUploadClip = { name, title, desc, type, url, thumb, elims, mode, dmg, pub, profPub, done ->
                                    viewModel.uploadClip(name, title, desc, type, url, thumb, elims, mode, dmg, pub, profPub, done)
                                },
                                onDeleteClip = { clipId -> viewModel.deleteClip(clipId) }
                            )

                            ROUTE_PROFILE -> ProfileScreen(
                                userEmail = userEmail,
                                profileState = myProfileState,
                                performanceLogsState = myPerformanceLogsState,
                                myClipsState = myClipsState,
                                certificateState = myCertificateState,
                                isAdmin = isAdmin,
                                isBusy = isBusy,
                                onSaveProfile = { name, uid, bio, avatar, banner, pub, uidVis, done ->
                                    viewModel.saveProfile(name, uid, bio, avatar, banner, pub, uidVis, done)
                                },
                                onSubmitMatchEvidence = { name, mode, elims, deaths, won, dmg, place, shot, notes, done ->
                                    viewModel.submitPerformanceEvidence(name, mode, elims, deaths, won, dmg, place, shot, notes, done)
                                },
                                onOpenRewards = { activeOverlayRoute = ROUTE_REWARDS },
                                onOpenAdmin = { activeOverlayRoute = ROUTE_ADMIN },
                                onSignOut = {
                                    signOutUser(
                                        credentialManager = credentialManager,
                                        scope = scope
                                    )
                                }
                            )

                            ROUTE_REWARDS -> RewardsCertificateScreen(
                                profile = profile,
                                certificate = certificate,
                                myClips = myClips,
                                onBack = { activeOverlayRoute = null }
                            )

                            ROUTE_ADMIN -> AdminPanelScreen(
                                isAdmin = isAdmin,
                                playersState = adminPlayersState,
                                submissionsState = adminSubmissionsState,
                                performanceLogsState = adminLogsState,
                                clipsState = adminClipsState,
                                certificatesState = adminCertsState,
                                missionsState = missionsState,
                                isBusy = isBusy,
                                onBack = { activeOverlayRoute = null },
                                onReviewMission = { sub, approve, note -> viewModel.reviewMission(sub, approve, note) },
                                onReviewPerformanceLog = { log, verify, note -> viewModel.reviewPerformanceLog(log, verify, note) },
                                onToggleSuspendPlayer = { p -> viewModel.toggleSuspendPlayer(p) },
                                onAwardBadge = { p, badge, done -> viewModel.awardBadge(p, badge, done) },
                                onUpdateVerifiedStats = { p, e, m, w, pk, kd, c, d, done ->
                                    viewModel.adminUpdateVerifiedStats(p, e, m, w, pk, kd, c, d, done)
                                },
                                onIssueCertificate = { p -> viewModel.issueCertificate(p) },
                                onToggleRevokeCertificate = { c -> viewModel.toggleRevokeCertificate(c) },
                                onDeleteClip = { id -> viewModel.deleteClip(id) },
                                onSaveMission = { day, phase, title, desc, xp, done ->
                                    viewModel.saveMissionDefinition(day, phase, title, desc, xp, done)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
