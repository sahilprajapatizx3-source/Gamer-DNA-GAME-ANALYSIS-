package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddChart
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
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
import com.example.ui.components.ErrorRetryPanel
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
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepCrimsonContainer
import com.example.ui.theme.EliteGold
import com.example.ui.theme.EliteGoldContainer
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.VerifiedEmerald

@Composable
fun ProfileScreen(
    userEmail: String?,
    profileState: UiState<PlayerProfile?>,
    performanceLogsState: UiState<List<PerformanceLog>>,
    myClipsState: UiState<List<GameplayClip>>,
    certificateState: UiState<EsportsCertificate?>,
    isAdmin: Boolean,
    isBusy: Boolean,
    onSaveProfile: (
        playerName: String,
        freeFireUid: String,
        bio: String,
        avatarData: String,
        bannerData: String,
        profilePublic: Boolean,
        uidVisible: Boolean,
        onDone: () -> Unit
    ) -> Unit,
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
    ) -> Unit,
    onOpenRewards: () -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }
    var showMatchDialog by remember { mutableStateOf(false) }

    val profile = (profileState as? UiState.Success)?.data
    val logs = (performanceLogsState as? UiState.Success)?.data.orEmpty()
    val myClips = (myClipsState as? UiState.Success)?.data.orEmpty()
    val certificate = (certificateState as? UiState.Success)?.data

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        when (profileState) {
            is UiState.Loading -> item { LoadingPanel("Loading player profile...") }
            is UiState.Error -> item {
                Box(Modifier.padding(16.dp)) { ErrorRetryPanel(profileState.message) }
            }
            is UiState.Success -> {
                if (profile == null) {
                    item { LoadingPanel("Setting up profile...") }
                } else {
                    // Banner + Overlapping Avatar + Edit CTA
                    item {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(155.dp)
                            ) {
                                ProofImagePreview(
                                    imageData = profile.bannerData,
                                    fallbackDrawable = R.drawable.img_profile_banner_1797390039645,
                                    contentDescription = "Profile banner",
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(ObsidianVoid.copy(alpha = 0.2f), ObsidianVoid)
                                            )
                                        )
                                )
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    VerificationStatusPill(status = if (profile.profilePublic) "PUBLIC" else "PRIVATE")
                                    Surface(
                                        onClick = { showEditDialog = true },
                                        color = CarbonElevated.copy(alpha = 0.92f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, NeonCrimson),
                                        modifier = Modifier.testTag("edit_profile_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Edit profile", tint = NeonCrimson, modifier = Modifier.size(15.dp))
                                            Text("EDIT", style = MaterialTheme.typography.labelMedium, color = PureWhite)
                                        }
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .offset(y = (-28).dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    PlayerAvatar(
                                        playerName = profile.playerName,
                                        avatarData = profile.avatarData,
                                        size = 76.dp,
                                        verified = profile.verifiedPlayer
                                    )
                                    Column(modifier = Modifier.padding(bottom = 4.dp)) {
                                        Text(
                                            text = profile.playerName,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = PureWhite
                                        )
                                        Text(
                                            text = if (profile.freeFireUid.isNotBlank()) {
                                                "FF MAX UID: ${profile.freeFireUid}${if (!profile.uidVisible) " (Hidden)" else ""}"
                                            } else {
                                                "Tap Edit to add Free Fire MAX UID"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = NeonCrimson
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusPill(
                                        label = JourneyCurriculum.formatRankDisplay(profile.performanceRank),
                                        containerColor = DeepCrimsonContainer,
                                        contentColor = NeonCrimson
                                    )
                                    StatusPill(
                                        label = "LV.${profile.level} • ${profile.totalXp} XP",
                                        containerColor = CarbonElevated,
                                        contentColor = ChromeSilver
                                    )
                                    if (profile.eliteBadgeAwarded) {
                                        VerificationStatusPill(status = "ELITE")
                                    }
                                }

                                if (profile.bio.isNotBlank()) {
                                    Text(
                                        text = profile.bio,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ChromeSilver
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = onOpenRewards,
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("profile_rewards_button")
                                    ) {
                                        Icon(Icons.Filled.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("CERTIFICATE", style = MaterialTheme.typography.labelLarge)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val body = MediaUtils.buildShareablePortfolioText(
                                                profile = profile,
                                                certificate = certificate,
                                                publicClipsCount = myClips.count { it.clipPublic }
                                            )
                                            MediaUtils.shareText(context, "GAMER DNA Portfolio — ${profile.playerName}", body)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, SteelBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("profile_share_button")
                                    ) {
                                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("SHARE", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                                    }
                                }
                            }
                        }
                    }

                    // Complete Stats Grid
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SectionHeader(
                                title = "Verified Career Stats",
                                actionLabel = "Log Match",
                                onActionClick = { showMatchDialog = true }
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                StatMetricTile("Elims", "${profile.totalEliminations}", NeonCrimson, modifier = Modifier.weight(1f))
                                StatMetricTile("K/D", String.format("%.2f", profile.kdRatio), PureWhite, modifier = Modifier.weight(1f))
                                StatMetricTile("Best Match", "${profile.highestSingleMatchElims}", EliteGold, modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                StatMetricTile("Matches", "${profile.totalMatches}", modifier = Modifier.weight(1f))
                                StatMetricTile("Wins", "${profile.totalWins}", VerifiedEmerald, modifier = Modifier.weight(1f))
                                StatMetricTile("Win Rate", "${String.format("%.1f", profile.winRate)}%", modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                StatMetricTile("30-Day", "${profile.verifiedDaysCount}/30", VerifiedEmerald, sublabel = profile.journeyStatus.replace("_", " "), modifier = Modifier.weight(1f))
                                StatMetricTile("Clips", "${myClips.size}", sublabel = "${myClips.count { it.clipPublic }} public", modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    // Badges
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SectionHeader(title = "Achievement Badges")
                            if (profile.badges.isEmpty()) {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        "Complete verified missions or match evidence reviews to unlock official badges.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ChromeSilver
                                    )
                                }
                            } else {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

                    // Performance History (Match Evidence Log)
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SectionHeader(
                                title = "Performance History",
                                actionLabel = "+ Add Evidence",
                                onActionClick = { showMatchDialog = true }
                            )
                            if (logs.isEmpty()) {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Filled.AddChart, contentDescription = null, tint = NeonCrimson)
                                        Text(
                                            "No match logs submitted yet. Submit your Free Fire MAX scoreboard screenshots for verified career tracking.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ChromeSilver
                                        )
                                    }
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    logs.take(8).forEach { log ->
                                        GlassCard(contentPadding = 12.dp, modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "${MatchModeOption.fromCode(log.matchMode).label} • #${log.placement}${if (log.wonMatch) " BOOYAH" else ""}",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = PureWhite
                                                    )
                                                    Text(
                                                        text = "${log.eliminations} Elims • ${log.deaths} Deaths • ${log.damageDealt} DMG",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = ChromeSilver
                                                    )
                                                    if (log.reviewerNote.isNotBlank()) {
                                                        Text(
                                                            text = "Admin: ${log.reviewerNote}",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = AshGrey
                                                        )
                                                    }
                                                }
                                                VerificationStatusPill(status = log.status)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Account, Privacy & Admin Panel Access
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SectionHeader(title = "Account & Security")
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Filled.Person, contentDescription = null, tint = ChromeSilver)
                                        Column {
                                            Text("Google Account", style = MaterialTheme.typography.labelMedium, color = AshGrey)
                                            Text(userEmail ?: "Signed in with Google", style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                                        }
                                    }
                                    if (isAdmin) {
                                        Button(
                                            onClick = onOpenAdmin,
                                            colors = ButtonDefaults.buttonColors(containerColor = DeepCrimsonContainer),
                                            border = BorderStroke(1.dp, NeonCrimson),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("profile_open_admin_button")
                                        ) {
                                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = NeonCrimson)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("OPEN ADMIN CONTROL PANEL", color = PureWhite, style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = onSignOut,
                                        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.7f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("sign_out_button")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = DangerRed)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("LOG OUT", color = DangerRed, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog && profile != null) {
        EditProfileDialog(
            profile = profile,
            isBusy = isBusy,
            onDismiss = { showEditDialog = false },
            onSave = { name, ffUid, bio, avatar, banner, isPublic, uidVisible ->
                onSaveProfile(name, ffUid, bio, avatar, banner, isPublic, uidVisible) {
                    showEditDialog = false
                }
            }
        )
    }

    if (showMatchDialog && profile != null) {
        SubmitMatchEvidenceDialog(
            playerName = profile.playerName,
            isBusy = isBusy,
            onDismiss = { showMatchDialog = false },
            onSubmit = { mode, elims, deaths, won, damage, placement, screenshot, notes ->
                onSubmitMatchEvidence(
                    profile.playerName, mode, elims, deaths, won, damage, placement, screenshot, notes
                ) {
                    showMatchDialog = false
                }
            }
        )
    }
}

@Composable
private fun EditProfileDialog(
    profile: PlayerProfile,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        playerName: String,
        freeFireUid: String,
        bio: String,
        avatarData: String,
        bannerData: String,
        profilePublic: Boolean,
        uidVisible: Boolean
    ) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(profile.playerName) }
    var ffUid by remember { mutableStateOf(profile.freeFireUid) }
    var bio by remember { mutableStateOf(profile.bio) }
    var avatarData by remember { mutableStateOf(profile.avatarData) }
    var bannerData by remember { mutableStateOf(profile.bannerData) }
    var profilePublic by remember { mutableStateOf(profile.profilePublic) }
    var uidVisible by remember { mutableStateOf(profile.uidVisible) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            MediaUtils.encodeUriToBase64Thumbnail(context, uri, maxDimension = 300)?.let {
                avatarData = it
                errorText = null
            } ?: run { errorText = "Could not process avatar image." }
        }
    }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            MediaUtils.encodeUriToBase64Thumbnail(context, uri, maxDimension = 460)?.let {
                bannerData = it
                errorText = null
            } ?: run { errorText = "Could not process banner image." }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = { Text("EDIT PLAYER PROFILE", style = MaterialTheme.typography.headlineSmall, color = PureWhite) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, NeonCrimson)
                    ) {
                        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Avatar Photo", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = { bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, SteelBorder)
                    ) {
                        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Banner Art", style = MaterialTheme.typography.labelMedium)
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(30) },
                    label = { Text("Player Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ffUid,
                    onValueChange = { ffUid = it.filter { c -> c.isDigit() }.take(20) },
                    label = { Text("Free Fire MAX UID") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it.take(240) },
                    label = { Text("Player Introduction") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Public Profile", style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                        Text("Visible to other players & ranked on leaderboard", style = MaterialTheme.typography.bodySmall, color = AshGrey)
                    }
                    Switch(
                        checked = profilePublic,
                        onCheckedChange = { profilePublic = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = NeonCrimson)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Display Free Fire UID Publicly", style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                        Text("Show UID on public leaderboard & portfolio", style = MaterialTheme.typography.bodySmall, color = AshGrey)
                    }
                    Switch(
                        checked = uidVisible,
                        onCheckedChange = { uidVisible = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = NeonCrimson)
                    )
                }
                if (errorText != null) {
                    Text(errorText.orEmpty(), style = MaterialTheme.typography.bodySmall, color = NeonCrimson)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson),
                onClick = {
                    if (name.trim().length < 2) {
                        errorText = "Player name must be at least 2 characters."
                    } else {
                        onSave(name, ffUid, bio, avatarData, bannerData, profilePublic, uidVisible)
                    }
                },
                modifier = Modifier.testTag("save_profile_button")
            ) {
                Text(if (isBusy) "Saving..." else "Save Profile")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = ChromeSilver)
            }
        }
    )
}
