package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.EsportsCertificate
import com.example.data.GameplayClip
import com.example.data.JourneyCurriculum
import com.example.data.JourneyMission
import com.example.data.MatchModeOption
import com.example.data.MissionSubmission
import com.example.data.PerformanceLog
import com.example.data.PlayerProfile
import com.example.data.UiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ErrorRetryPanel
import com.example.ui.components.GlassCard
import com.example.ui.components.LoadingPanel
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.ProofImagePreview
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
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VerifiedEmeraldContainer

private enum class AdminSection(val label: String) {
    MISSIONS("Mission Queue"),
    MATCHES("Match Proof"),
    PLAYERS("Players & Stats"),
    MODERATION("Clips & Certs"),
    CHALLENGES("30-Day Editor")
}

@Composable
fun AdminPanelScreen(
    isAdmin: Boolean,
    playersState: UiState<List<PlayerProfile>>,
    submissionsState: UiState<List<MissionSubmission>>,
    performanceLogsState: UiState<List<PerformanceLog>>,
    clipsState: UiState<List<GameplayClip>>,
    certificatesState: UiState<List<EsportsCertificate>>,
    missionsState: UiState<List<JourneyMission>>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onReviewMission: (MissionSubmission, Boolean, String) -> Unit,
    onReviewPerformanceLog: (PerformanceLog, Boolean, String) -> Unit,
    onToggleSuspendPlayer: (PlayerProfile) -> Unit,
    onAwardBadge: (PlayerProfile, String, () -> Unit) -> Unit,
    onUpdateVerifiedStats: (
        PlayerProfile, Long, Long, Long, Long, Double, Double, Long, () -> Unit
    ) -> Unit,
    onIssueCertificate: (PlayerProfile) -> Unit,
    onToggleRevokeCertificate: (EsportsCertificate) -> Unit,
    onDeleteClip: (String) -> Unit,
    onSaveMission: (Long, String, String, String, Long, () -> Unit) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedSection by remember { mutableStateOf(AdminSection.MISSIONS) }
    var editingPlayerStats by remember { mutableStateOf<PlayerProfile?>(null) }
    var awardingBadgePlayer by remember { mutableStateOf<PlayerProfile?>(null) }
    var editingMission by remember { mutableStateOf<JourneyMission?>(null) }

    val players = (playersState as? UiState.Success)?.data.orEmpty()
    val submissions = (submissionsState as? UiState.Success)?.data.orEmpty()
    val logs = (performanceLogsState as? UiState.Success)?.data.orEmpty()
    val clips = (clipsState as? UiState.Success)?.data.orEmpty()
    val certs = (certificatesState as? UiState.Success)?.data.orEmpty()
    val missions = (missionsState as? UiState.Success)?.data.orEmpty()

    if (!isAdmin) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid)
                .padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            EmptyStatePanel(
                icon = Icons.Filled.AdminPanelSettings,
                title = "Restricted Admin Dashboard",
                subtitle = "Only authorized GAMER DNA administrators can verify match statistics, approve missions, and issue official certificates.",
                actionText = "Return to App",
                onAction = onBack
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("admin_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PureWhite)
                }
                Column {
                    Text(
                        text = "ADMIN GOVERNANCE PANEL",
                        style = MaterialTheme.typography.headlineSmall,
                        color = NeonCrimson
                    )
                    Text(
                        text = "${players.size} Players • ${submissions.count { it.status == "PENDING" }} Missions Pending • ${logs.count { it.status == "PENDING" }} Matches Pending",
                        style = MaterialTheme.typography.bodySmall,
                        color = ChromeSilver
                    )
                }
            }
        }

        // Admin Section Switcher
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AdminSection.entries) { section ->
                    FilterChip(
                        selected = selectedSection == section,
                        onClick = { selectedSection = section },
                        label = { Text(section.label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepCrimsonContainer,
                            selectedLabelColor = NeonCrimson,
                            containerColor = CarbonCard,
                            labelColor = ChromeSilver
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedSection == section,
                            borderColor = SteelBorder,
                            selectedBorderColor = NeonCrimson
                        ),
                        modifier = Modifier.testTag("admin_tab_${section.name.lowercase()}")
                    )
                }
            }
        }

        when (selectedSection) {
            AdminSection.MISSIONS -> {
                when (submissionsState) {
                    is UiState.Loading -> item { LoadingPanel("Loading mission queue...") }
                    is UiState.Error -> item { ErrorRetryPanel(submissionsState.message) }
                    is UiState.Success -> {
                        if (submissions.isEmpty()) {
                            item {
                                EmptyStatePanel(
                                    icon = Icons.Filled.MilitaryTech,
                                    title = "No Mission Submissions Yet",
                                    subtitle = "Submitted 30-day mission proofs from players will appear here for review."
                                )
                            }
                        } else {
                            items(submissions, key = { it.id }) { sub ->
                                AdminMissionReviewCard(
                                    submission = sub,
                                    isBusy = isBusy,
                                    onApprove = { note -> onReviewMission(sub, true, note) },
                                    onReject = { note -> onReviewMission(sub, false, note) }
                                )
                            }
                        }
                    }
                }
            }

            AdminSection.MATCHES -> {
                when (performanceLogsState) {
                    is UiState.Loading -> item { LoadingPanel("Loading match evidence...") }
                    is UiState.Error -> item { ErrorRetryPanel(performanceLogsState.message) }
                    is UiState.Success -> {
                        if (logs.isEmpty()) {
                            item {
                                EmptyStatePanel(
                                    icon = Icons.Filled.Verified,
                                    title = "No Match Evidence Pending",
                                    subtitle = "Player-submitted match scoreboards will appear here for verification."
                                )
                            }
                        } else {
                            items(logs, key = { it.id }) { log ->
                                AdminMatchLogCard(
                                    log = log,
                                    isBusy = isBusy,
                                    onVerify = { note -> onReviewPerformanceLog(log, true, note) },
                                    onReject = { note -> onReviewPerformanceLog(log, false, note) }
                                )
                            }
                        }
                    }
                }
            }

            AdminSection.PLAYERS -> {
                when (playersState) {
                    is UiState.Loading -> item { LoadingPanel("Loading registered players...") }
                    is UiState.Error -> item { ErrorRetryPanel(playersState.message) }
                    is UiState.Success -> {
                        items(players, key = { it.userId }) { player ->
                            val hasCert = certs.any { it.userId == player.userId && !it.revoked }
                            AdminPlayerCard(
                                player = player,
                                hasCertificate = hasCert,
                                isBusy = isBusy,
                                onEditStats = { editingPlayerStats = player },
                                onAwardBadge = { awardingBadgePlayer = player },
                                onIssueCertificate = { onIssueCertificate(player) },
                                onToggleSuspend = { onToggleSuspendPlayer(player) }
                            )
                        }
                    }
                }
            }

            AdminSection.MODERATION -> {
                item {
                    Text(
                        text = "ISSUED CERTIFICATES (${certs.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = EliteGold
                    )
                }
                if (certs.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("No certificates issued yet.", style = MaterialTheme.typography.bodySmall, color = ChromeSilver)
                        }
                    }
                } else {
                    items(certs, key = { it.userId }) { cert ->
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cert.playerName, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                    Text("${cert.certificateCode} • ${cert.completionDateLabel}", style = MaterialTheme.typography.bodySmall, color = ChromeSilver)
                                }
                                OutlinedButton(
                                    enabled = !isBusy,
                                    onClick = { onToggleRevokeCertificate(cert) },
                                    border = BorderStroke(1.dp, if (cert.revoked) VerifiedEmerald else DangerRed)
                                ) {
                                    Text(if (cert.revoked) "Restore" else "Revoke", color = if (cert.revoked) VerifiedEmerald else DangerRed)
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "GAMEPLAY CLIPS MODERATION (${clips.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = NeonCrimson
                    )
                }
                items(clips, key = { it.id }) { clip ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(clip.title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                Text(
                                    "${clip.playerName} • ${clip.eliminations} Elims • ${if (clip.clipPublic) "Public" else "Private"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ChromeSilver
                                )
                            }
                            IconButton(
                                enabled = !isBusy,
                                onClick = { onDeleteClip(clip.id) }
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Remove clip", tint = DangerRed)
                            }
                        }
                    }
                }
            }

            AdminSection.CHALLENGES -> {
                items(missions, key = { it.dayNumber }) { mission ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "DAY ${mission.dayNumber} • +${mission.xpReward} XP",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonCrimson
                                )
                                Text(mission.title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                Text(mission.phase, style = MaterialTheme.typography.bodySmall, color = AshGrey)
                            }
                            IconButton(onClick = { editingMission = mission }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit mission", tint = ChromeSilver)
                            }
                        }
                    }
                }
            }
        }
    }

    val statsTarget = editingPlayerStats
    if (statsTarget != null) {
        AdminEditStatsDialog(
            player = statsTarget,
            isBusy = isBusy,
            onDismiss = { editingPlayerStats = null },
            onSave = { elims, matches, wins, peak, kd, cons, days ->
                onUpdateVerifiedStats(statsTarget, elims, matches, wins, peak, kd, cons, days) {
                    editingPlayerStats = null
                }
            }
        )
    }

    val badgeTarget = awardingBadgePlayer
    if (badgeTarget != null) {
        AdminAwardBadgeDialog(
            player = badgeTarget,
            isBusy = isBusy,
            onDismiss = { awardingBadgePlayer = null },
            onAward = { badge ->
                onAwardBadge(badgeTarget, badge) { awardingBadgePlayer = null }
            }
        )
    }

    val missionTarget = editingMission
    if (missionTarget != null) {
        AdminEditMissionDialog(
            mission = missionTarget,
            isBusy = isBusy,
            onDismiss = { editingMission = null },
            onSave = { phase, title, desc, xp ->
                onSaveMission(missionTarget.dayNumber, phase, title, desc, xp) {
                    editingMission = null
                }
            }
        )
    }
}

@Composable
private fun AdminMissionReviewCard(
    submission: MissionSubmission,
    isBusy: Boolean,
    onApprove: (String) -> Unit,
    onReject: (String) -> Unit
) {
    var note by remember(submission.id) { mutableStateOf(submission.reviewerNote) }

    GlassCard(accentBorder = submission.status == "PENDING", modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "DAY ${submission.dayNumber} • ${submission.playerName}",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite
                )
                Text(submission.missionTitle, style = MaterialTheme.typography.bodySmall, color = NeonCrimson)
            }
            VerificationStatusPill(status = submission.status)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(submission.proofSummary, style = MaterialTheme.typography.bodyMedium, color = ChromeSilver)
        Text(
            "Session: ${submission.reportedKills} kills • ${submission.reportedMatches} matches • ${submission.reportedWins} wins • +${submission.xpReward} XP",
            style = MaterialTheme.typography.bodySmall,
            color = AshGrey
        )
        if (submission.screenshotData.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            ProofImagePreview(
                imageData = submission.screenshotData,
                contentDescription = "Mission proof screenshot",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
        }
        if (submission.videoLink.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text("Video: ${submission.videoLink}", style = MaterialTheme.typography.bodySmall, color = EliteGold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = note,
            onValueChange = { note = it.take(300) },
            label = { Text("Reviewer Note (optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                enabled = !isBusy,
                onClick = { onApprove(note.ifBlank { "Verified by GAMER DNA Admin" }) },
                colors = ButtonDefaults.buttonColors(containerColor = VerifiedEmeraldContainer),
                border = BorderStroke(1.dp, VerifiedEmerald),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = VerifiedEmerald, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Approve", color = VerifiedEmerald)
            }
            OutlinedButton(
                enabled = !isBusy,
                onClick = { onReject(note.ifBlank { "Evidence insufficient; please resubmit clear proof." }) },
                border = BorderStroke(1.dp, DangerRed),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.Close, contentDescription = null, tint = DangerRed, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reject", color = DangerRed)
            }
        }
    }
}

@Composable
private fun AdminMatchLogCard(
    log: PerformanceLog,
    isBusy: Boolean,
    onVerify: (String) -> Unit,
    onReject: (String) -> Unit
) {
    var note by remember(log.id) { mutableStateOf(log.reviewerNote) }

    GlassCard(accentBorder = log.status == "PENDING", modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(log.playerName, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                Text(
                    "${MatchModeOption.fromCode(log.matchMode).label} • ${log.eliminations}K / ${log.deaths}D • #${log.placement}${if (log.wonMatch) " WIN" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonCrimson
                )
            }
            VerificationStatusPill(status = log.status)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text("Damage: ${log.damageDealt} • ${log.notes}", style = MaterialTheme.typography.bodySmall, color = ChromeSilver)
        if (log.screenshotData.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            ProofImagePreview(
                imageData = log.screenshotData,
                contentDescription = "Match scoreboard proof",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = note,
            onValueChange = { note = it.take(300) },
            label = { Text("Verification Note") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                enabled = !isBusy,
                onClick = { onVerify(note.ifBlank { "Scoreboard verified" }) },
                colors = ButtonDefaults.buttonColors(containerColor = VerifiedEmeraldContainer),
                border = BorderStroke(1.dp, VerifiedEmerald),
                modifier = Modifier.weight(1f)
            ) {
                Text("Verify Stats", color = VerifiedEmerald)
            }
            OutlinedButton(
                enabled = !isBusy,
                onClick = { onReject(note.ifBlank { "Match screenshot could not be verified" }) },
                border = BorderStroke(1.dp, DangerRed),
                modifier = Modifier.weight(1f)
            ) {
                Text("Reject", color = DangerRed)
            }
        }
    }
}

@Composable
private fun AdminPlayerCard(
    player: PlayerProfile,
    hasCertificate: Boolean,
    isBusy: Boolean,
    onEditStats: () -> Unit,
    onAwardBadge: () -> Unit,
    onIssueCertificate: () -> Unit,
    onToggleSuspend: () -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PlayerAvatar(player.playerName, player.avatarData, size = 48.dp, verified = player.verifiedPlayer)
            Column(modifier = Modifier.weight(1f)) {
                Text(player.playerName, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                Text(
                    "UID: ${player.freeFireUid.ifBlank { "None" }} • Score ${player.performanceScore} • ${player.verifiedDaysCount}/30 Days",
                    style = MaterialTheme.typography.bodySmall,
                    color = ChromeSilver
                )
            }
            VerificationStatusPill(status = player.accountStatus)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StatusPill(
                label = JourneyCurriculum.formatRankDisplay(player.performanceRank),
                containerColor = DeepCrimsonContainer,
                contentColor = NeonCrimson
            )
            StatusPill(
                label = "K/D ${String.format("%.2f", player.kdRatio)}",
                containerColor = CarbonElevated,
                contentColor = PureWhite
            )
            if (hasCertificate) {
                StatusPill(
                    label = "CERTIFIED",
                    containerColor = EliteGoldContainer,
                    contentColor = EliteGold
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                enabled = !isBusy,
                onClick = onEditStats,
                modifier = Modifier.weight(1f),
                border = BorderStroke(1.dp, VerifiedEmerald)
            ) {
                Text("Verify Stats", style = MaterialTheme.typography.labelMedium, color = VerifiedEmerald)
            }
            OutlinedButton(
                enabled = !isBusy,
                onClick = onAwardBadge,
                modifier = Modifier.weight(1f),
                border = BorderStroke(1.dp, EliteGold)
            ) {
                Text("Badge", style = MaterialTheme.typography.labelMedium, color = EliteGold)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                enabled = !isBusy && player.verifiedDaysCount >= 30L && !hasCertificate,
                onClick = onIssueCertificate,
                colors = ButtonDefaults.buttonColors(containerColor = EliteGoldContainer),
                border = BorderStroke(1.dp, EliteGold),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = EliteGold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    if (hasCertificate) "Cert Issued" else if (player.verifiedDaysCount >= 30L) "Issue Cert" else "Need 30d",
                    style = MaterialTheme.typography.labelMedium,
                    color = EliteGold
                )
            }
            OutlinedButton(
                enabled = !isBusy,
                onClick = onToggleSuspend,
                border = BorderStroke(1.dp, DangerRed),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.Block, contentDescription = null, tint = DangerRed, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    if (player.accountStatus == "SUSPENDED") "Reinstate" else "Suspend",
                    style = MaterialTheme.typography.labelMedium,
                    color = DangerRed
                )
            }
        }
    }
}

@Composable
private fun AdminEditStatsDialog(
    player: PlayerProfile,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (Long, Long, Long, Long, Double, Double, Long) -> Unit
) {
    var elims by remember { mutableStateOf(player.totalEliminations.toString()) }
    var matches by remember { mutableStateOf(player.totalMatches.toString()) }
    var wins by remember { mutableStateOf(player.totalWins.toString()) }
    var peak by remember { mutableStateOf(player.highestSingleMatchElims.toString()) }
    var kd by remember { mutableStateOf(player.kdRatio.toString()) }
    var consistency by remember { mutableStateOf(player.consistencyScore.toString()) }
    var verifiedDays by remember { mutableStateOf(player.verifiedDaysCount.toString()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = { Text("VERIFY STATS: ${player.playerName}", style = MaterialTheme.typography.titleLarge, color = PureWhite) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(elims, { elims = it.filter(Char::isDigit) }, label = { Text("Elims") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(peak, { peak = it.filter(Char::isDigit) }, label = { Text("Best Match") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(matches, { matches = it.filter(Char::isDigit) }, label = { Text("Matches") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(wins, { wins = it.filter(Char::isDigit) }, label = { Text("Wins") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(kd, { kd = it }, label = { Text("K/D Ratio") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(consistency, { consistency = it }, label = { Text("Consistency %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(verifiedDays, { verifiedDays = it.filter(Char::isDigit).take(2) }, label = { Text("Verified Journey Days (0-30)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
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
                    val e = elims.toLongOrNull() ?: 0L
                    val m = matches.toLongOrNull() ?: 0L
                    val w = wins.toLongOrNull() ?: 0L
                    val p = peak.toLongOrNull() ?: 0L
                    val k = kd.toDoubleOrNull() ?: 0.0
                    val c = consistency.toDoubleOrNull() ?: 0.0
                    val d = verifiedDays.toLongOrNull() ?: 0L
                    if (w > m) {
                        errorText = "Wins cannot exceed matches."
                    } else if (d !in 0L..30L) {
                        errorText = "Verified days must be between 0 and 30."
                    } else {
                        onSave(e, m, w, p, k, c, d)
                    }
                }
            ) { Text("Save Verified") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = ChromeSilver) } }
    )
}

@Composable
private fun AdminAwardBadgeDialog(
    player: PlayerProfile,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onAward: (String) -> Unit
) {
    var badge by remember { mutableStateOf("Clutch Master") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = { Text("AWARD OFFICIAL BADGE", color = EliteGold) },
        text = {
            OutlinedTextField(
                value = badge,
                onValueChange = { badge = it.take(60) },
                label = { Text("Badge Name for ${player.playerName}") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                enabled = !isBusy && badge.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson),
                onClick = { onAward(badge) }
            ) { Text("Award") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = ChromeSilver) } }
    )
}

@Composable
private fun AdminEditMissionDialog(
    mission: JourneyMission,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Long) -> Unit
) {
    var phase by remember { mutableStateOf(mission.phase) }
    var title by remember { mutableStateOf(mission.title) }
    var desc by remember { mutableStateOf(mission.description) }
    var xp by remember { mutableStateOf(mission.xpReward.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = { Text("EDIT DAY ${mission.dayNumber} MISSION", color = PureWhite) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(phase, { phase = it.take(80) }, label = { Text("Phase") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(title, { title = it.take(120) }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(desc, { desc = it.take(600) }, label = { Text("Description") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(xp, { xp = it.filter(Char::isDigit).take(4) }, label = { Text("XP Reward (10-5000)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                enabled = !isBusy && title.trim().length >= 2 && desc.trim().length >= 5,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson),
                onClick = { onSave(phase, title, desc, (xp.toLongOrNull() ?: 150L).coerceIn(10L, 5000L)) }
            ) { Text("Save Mission") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = ChromeSilver) } }
    )
}
