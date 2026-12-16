package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddChart
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EsportsCertificate
import com.example.data.GameplayClip
import com.example.data.JourneyCurriculum
import com.example.data.MatchModeOption
import com.example.data.MediaUtils
import com.example.data.PerformanceLog
import com.example.data.PlayerProfile
import com.example.data.UiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ErrorRetryPanel
import com.example.ui.components.GamerDnaBrandMark
import com.example.ui.components.GlassCard
import com.example.ui.components.LoadingPanel
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.ProofImagePreview
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatMetricTile
import com.example.ui.components.StatusPill
import com.example.ui.components.VerificationStatusPill
import com.example.ui.theme.AshGrey
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.ChromeSilver
import com.example.ui.theme.DeepCrimsonContainer
import com.example.ui.theme.EliteGold
import com.example.ui.theme.EliteGoldContainer
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VerifiedEmeraldContainer

@Composable
fun HomeDashboardScreen(
    profileState: UiState<PlayerProfile?>,
    myClipsState: UiState<List<GameplayClip>>,
    publicClipsState: UiState<List<GameplayClip>>,
    performanceLogsState: UiState<List<PerformanceLog>>,
    certificateState: UiState<EsportsCertificate?>,
    isAdmin: Boolean,
    isBusy: Boolean,
    onNavigateJourney: () -> Unit,
    onNavigateClips: () -> Unit,
    onNavigateProfile: () -> Unit,
    onOpenRewards: () -> Unit,
    onOpenAdmin: () -> Unit,
    onSubmitMatchEvidence: (
        playerName: String,
        mode: MatchModeOption,
        elims: Long,
        deaths: Long,
        won: Boolean,
        damage: Long,
        placement: Long,
        screenshot: String,
        notes: String,
        onDone: () -> Unit
    ) -> Unit
) {
    var showMatchSubmitDialog by remember { mutableStateOf(false) }

    val profile = (profileState as? UiState.Success)?.data
    val myClips = (myClipsState as? UiState.Success)?.data.orEmpty()
    val publicClips = (publicClipsState as? UiState.Success)?.data.orEmpty()
    val latestClips = remember(myClips, publicClips) {
        (myClips + publicClips).distinctBy { it.id }.take(6)
    }
    val pendingLogsCount = ((performanceLogsState as? UiState.Success)?.data.orEmpty())
        .count { it.status == "PENDING" }
    val certificate = (certificateState as? UiState.Success)?.data

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Brand Bar + Admin Shortcut
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                GamerDnaBrandMark(compact = true)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isAdmin) {
                        Surface(
                            onClick = onOpenAdmin,
                            color = DeepCrimsonContainer,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, NeonCrimson),
                            modifier = Modifier.testTag("home_admin_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = "Open Admin Panel",
                                    tint = NeonCrimson,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "ADMIN",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureWhite
                                )
                            }
                        }
                    }
                    Surface(
                        onClick = onOpenRewards,
                        color = EliteGoldContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EliteGold.copy(alpha = 0.6f)),
                        modifier = Modifier.testTag("home_rewards_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WorkspacePremium,
                                contentDescription = "Esports Rewards",
                                tint = EliteGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "CERT",
                                style = MaterialTheme.typography.labelMedium,
                                color = EliteGold
                            )
                        }
                    }
                }
            }
        }

        // Loading / Error / Hero Profile Banner
        when (profileState) {
            is UiState.Loading -> {
                item { LoadingPanel("Loading player DNA profile...") }
            }
            is UiState.Error -> {
                item { ErrorRetryPanel(profileState.message) }
            }
            is UiState.Success -> {
                if (profile == null) {
                    item { LoadingPanel("Initializing your esports profile...") }
                } else {
                    item {
                        HeroPlayerCard(
                            profile = profile,
                            pendingLogsCount = pendingLogsCount,
                            onProfileClick = onNavigateProfile,
                            onLogMatchClick = { showMatchSubmitDialog = true }
                        )
                    }

                    // Verified Combat Telemetry Grid
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(
                                title = "Verified Performance",
                                actionLabel = "Log Match",
                                onActionClick = { showMatchSubmitDialog = true }
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StatMetricTile(
                                    label = "Total Elims",
                                    value = profile.totalEliminations.toString(),
                                    accent = NeonCrimson,
                                    sublabel = "Best: ${profile.highestSingleMatchElims}/match",
                                    modifier = Modifier.weight(1f)
                                )
                                StatMetricTile(
                                    label = "K/D Ratio",
                                    value = String.format("%.2f", profile.kdRatio),
                                    accent = PureWhite,
                                    sublabel = "Consistency ${profile.consistencyScore.toInt()}%",
                                    modifier = Modifier.weight(1f)
                                )
                                StatMetricTile(
                                    label = "DNA Score",
                                    value = profile.performanceScore.toString(),
                                    accent = VerifiedEmerald,
                                    sublabel = JourneyCurriculum.formatRankDisplay(profile.performanceRank),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StatMetricTile(
                                    label = "Matches",
                                    value = profile.totalMatches.toString(),
                                    sublabel = "Verified games",
                                    modifier = Modifier.weight(1f)
                                )
                                StatMetricTile(
                                    label = "Total Wins",
                                    value = profile.totalWins.toString(),
                                    accent = EliteGold,
                                    sublabel = "${String.format("%.1f", profile.winRate)}% Win Rate",
                                    modifier = Modifier.weight(1f)
                                )
                                StatMetricTile(
                                    label = "Trend (7d / 30d)",
                                    value = "${if (profile.weeklyImprovement >= 0) "+" else ""}${profile.weeklyImprovement.toInt()}%",
                                    accent = if (profile.weeklyImprovement >= 0) VerifiedEmerald else NeonCrimson,
                                    sublabel = "30d: ${if (profile.monthlyImprovement >= 0) "+" else ""}${profile.monthlyImprovement.toInt()}%",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 30-Day Esports Journey Progress Card
                    item {
                        val progress = (profile.verifiedDaysCount / 30f).coerceIn(0f, 1f)
                        GlassCard(
                            accentBorder = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onNavigateJourney)
                                .testTag("home_journey_card")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "30-DAY ESPORTS JOURNEY",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NeonCrimson
                                    )
                                    Text(
                                        text = "${profile.verifiedDaysCount} / 30 Days Verified",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = PureWhite
                                    )
                                }
                                VerificationStatusPill(status = profile.journeyStatus)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = NeonCrimson,
                                trackColor = ObsidianSurface
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (certificate != null && !certificate.revoked) {
                                        "Certificate Issued • ${certificate.certificateCode}"
                                    } else {
                                        "Complete verified daily proof to earn your Esports Certificate"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ChromeSilver,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Open 30-Day Journey",
                                    tint = NeonCrimson,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Recent Verified Achievements
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(
                                title = "Recent Achievements",
                                actionLabel = "Portfolio",
                                onActionClick = onOpenRewards
                            )
                            if (profile.badges.isEmpty()) {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.EmojiEvents,
                                            contentDescription = null,
                                            tint = EliteGold,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "No Verified Badges Yet",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = PureWhite
                                            )
                                            Text(
                                                text = "Submit Day 1 mission proof or match evidence for admin verification to unlock official badges.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ChromeSilver
                                            )
                                        }
                                    }
                                }
                            } else {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(profile.badges) { badge ->
                                        StatusPill(
                                            label = badge,
                                            containerColor = EliteGoldContainer,
                                            contentColor = EliteGold,
                                            icon = Icons.Filled.WorkspacePremium
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Latest Uploaded Gameplay Clips
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(
                                title = "Latest Gameplay Clips",
                                actionLabel = "All Clips",
                                onActionClick = onNavigateClips
                            )
                            if (latestClips.isEmpty()) {
                                EmptyStatePanel(
                                    icon = Icons.Filled.PlayCircle,
                                    title = "No Highlights Uploaded Yet",
                                    subtitle = "Upload your best Free Fire MAX clutches and ranked clips to build your showcase.",
                                    actionText = "Open Clips Gallery",
                                    onAction = onNavigateClips
                                )
                            } else {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    items(latestClips, key = { it.id }) { clip ->
                                        DashboardClipCard(
                                            clip = clip,
                                            onClick = onNavigateClips
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Fair Verification Integrity Banner
                    item {
                        Surface(
                            color = ObsidianSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SteelBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = null,
                                    tint = ChromeSilver,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = stringResource(R.string.verification_disclaimer),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AshGrey
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMatchSubmitDialog && profile != null) {
        SubmitMatchEvidenceDialog(
            playerName = profile.playerName,
            isBusy = isBusy,
            onDismiss = { showMatchSubmitDialog = false },
            onSubmit = { mode, elims, deaths, won, damage, placement, screenshot, notes ->
                onSubmitMatchEvidence(
                    profile.playerName,
                    mode,
                    elims,
                    deaths,
                    won,
                    damage,
                    placement,
                    screenshot,
                    notes
                ) {
                    showMatchSubmitDialog = false
                }
            }
        )
    }
}

@Composable
private fun HeroPlayerCard(
    profile: PlayerProfile,
    pendingLogsCount: Int,
    onProfileClick: () -> Unit,
    onLogMatchClick: () -> Unit
) {
    val xpProgress = JourneyCurriculum.xpProgressInCurrentLevel(profile.totalXp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CarbonCard)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_esports_1797390038650),
            contentDescription = "Esports dashboard banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianVoid.copy(alpha = 0.55f),
                            ObsidianVoid.copy(alpha = 0.92f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onProfileClick),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PlayerAvatar(
                    playerName = profile.playerName,
                    avatarData = profile.avatarData,
                    size = 58.dp,
                    verified = profile.verifiedPlayer
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "WELCOME BACK, COMPETITOR",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCrimson
                    )
                    Text(
                        text = profile.playerName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            label = JourneyCurriculum.formatRankDisplay(profile.performanceRank),
                            containerColor = DeepCrimsonContainer,
                            contentColor = NeonCrimson
                        )
                        if (profile.eliteBadgeAwarded) {
                            VerificationStatusPill(status = "ELITE")
                        }
                    }
                }
            }

            // Level & XP Bar
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "LEVEL ${profile.level}",
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite
                    )
                    Text(
                        text = "${profile.totalXp} VERIFIED XP",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChromeSilver
                    )
                }
                LinearProgressIndicator(
                    progress = { xpProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = NeonCrimson,
                    trackColor = CarbonElevated
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onLogMatchClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("submit_match_evidence_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddChart,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SUBMIT MATCH PROOF", style = MaterialTheme.typography.labelLarge)
                }
                if (pendingLogsCount > 0) {
                    StatusPill(
                        label = "$pendingLogsCount PENDING",
                        containerColor = CarbonElevated,
                        contentColor = PendingAmber
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardClipCard(
    clip: GameplayClip,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = CarbonCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SteelBorder),
        modifier = Modifier.width(220.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            ) {
                ProofImagePreview(
                    imageData = clip.thumbnailData,
                    fallbackDrawable = R.drawable.img_clip_cover_1797390039945,
                    contentDescription = clip.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(ObsidianVoid.copy(alpha = 0.1f), ObsidianVoid.copy(alpha = 0.78f))
                            )
                        )
                )
                StatusPill(
                    label = "${clip.eliminations} ELIMS",
                    containerColor = DeepCrimsonContainer.copy(alpha = 0.9f),
                    contentColor = NeonCrimson,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                )
                Icon(
                    imageVector = Icons.Filled.PlayCircle,
                    contentDescription = null,
                    tint = PureWhite.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(34.dp)
                )
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = clip.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${clip.playerName} • ${clip.matchMode}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ChromeSilver,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SubmitMatchEvidenceDialog(
    playerName: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        mode: MatchModeOption,
        elims: Long,
        deaths: Long,
        won: Boolean,
        damage: Long,
        placement: Long,
        screenshot: String,
        notes: String
    ) -> Unit
) {
    val context = LocalContext.current
    var selectedMode by remember { mutableStateOf(MatchModeOption.BR_RANKED) }
    var elimsText by remember { mutableStateOf("") }
    var deathsText by remember { mutableStateOf("1") }
    var damageText by remember { mutableStateOf("") }
    var placementText by remember { mutableStateOf("1") }
    var wonMatch by remember { mutableStateOf(false) }
    var notesText by remember { mutableStateOf("") }
    var screenshotData by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val encoded = MediaUtils.encodeUriToBase64Thumbnail(context, uri)
            if (encoded != null) {
                screenshotData = encoded
                validationError = null
            } else {
                validationError = "Could not process selected screenshot. Please choose a smaller image."
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = {
            Column {
                Text("SUBMIT MATCH EVIDENCE", style = MaterialTheme.typography.headlineSmall, color = PureWhite)
                Text(
                    "Submitted for admin verification before updating $playerName's official stats.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ChromeSilver
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(MatchModeOption.entries) { mode ->
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = { selectedMode = mode },
                            label = { Text(mode.label, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepCrimsonContainer,
                                selectedLabelColor = NeonCrimson
                            )
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = elimsText,
                        onValueChange = { elimsText = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("Elims") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = deathsText,
                        onValueChange = { deathsText = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Deaths") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = damageText,
                        onValueChange = { damageText = it.filter { c -> c.isDigit() }.take(5) },
                        label = { Text("Damage") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = placementText,
                        onValueChange = { placementText = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Rank #") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Booyah / Match Won", style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                    Switch(
                        checked = wonMatch,
                        onCheckedChange = {
                            wonMatch = it
                            if (it) placementText = "1"
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = NeonCrimson)
                    )
                }

                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, if (screenshotData.isNotBlank()) VerifiedEmerald else NeonCrimson)
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (screenshotData.isNotBlank()) "Scoreboard Screenshot Attached" else "Upload Scoreboard Screenshot")
                }

                if (screenshotData.isNotBlank()) {
                    ProofImagePreview(
                        imageData = screenshotData,
                        contentDescription = "Scoreboard preview",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }

                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it.take(300) },
                    label = { Text("Match Review Notes") },
                    placeholder = { Text("Map, weapon loadout, key rotation takeaways...") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonCrimson
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson),
                onClick = {
                    val elims = elimsText.toLongOrNull()
                    val deaths = deathsText.toLongOrNull() ?: 0L
                    val damage = damageText.toLongOrNull() ?: 0L
                    val placement = placementText.toLongOrNull() ?: 1L
                    when {
                        elims == null || elims !in 0L..100L -> validationError = "Enter valid eliminations (0-100)."
                        deaths !in 0L..50L -> validationError = "Deaths must be between 0 and 50."
                        damage !in 0L..50000L -> validationError = "Damage must be between 0 and 50,000."
                        placement !in 1L..52L -> validationError = "Placement must be between 1 and 52."
                        screenshotData.isBlank() && notesText.trim().length < 5 ->
                            validationError = "Attach a scoreboard screenshot or add at least 5 characters of notes."
                        else -> onSubmit(selectedMode, elims, deaths, wonMatch, damage, placement, screenshotData, notesText)
                    }
                }
            ) {
                Text(if (isBusy) "Submitting..." else "Submit Proof")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = ChromeSilver)
            }
        }
    )
}
