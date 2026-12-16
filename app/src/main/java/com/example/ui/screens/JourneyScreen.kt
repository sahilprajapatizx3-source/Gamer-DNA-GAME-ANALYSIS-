package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Videocam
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.JourneyMission
import com.example.data.MediaUtils
import com.example.data.MissionSubmission
import com.example.data.PlayerProfile
import com.example.data.UiState
import com.example.ui.components.ErrorRetryPanel
import com.example.ui.components.GlassCard
import com.example.ui.components.LoadingPanel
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
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VerifiedEmeraldContainer

private data class PhaseFilter(val label: String, val range: IntRange)

private val journeyPhaseFilters = listOf(
    PhaseFilter("All 30 Days", 1..30),
    PhaseFilter("Days 1–5 Aim", 1..5),
    PhaseFilter("Days 6–10 Accuracy", 6..10),
    PhaseFilter("Days 11–15 Strategy", 11..15),
    PhaseFilter("Days 16–20 Ranked", 16..20),
    PhaseFilter("Days 21–25 Clips", 21..25),
    PhaseFilter("Days 26–30 Pro Path", 26..30)
)

@Composable
fun JourneyScreen(
    profile: PlayerProfile?,
    missionsState: UiState<List<JourneyMission>>,
    submissionsState: UiState<List<MissionSubmission>>,
    isBusy: Boolean,
    onOpenRewards: () -> Unit,
    onSubmitMission: (
        playerName: String,
        mission: JourneyMission,
        proofSummary: String,
        screenshotData: String,
        videoLink: String,
        reportedKills: Long,
        reportedMatches: Long,
        reportedWins: Long,
        existingSubmission: MissionSubmission?,
        onDone: () -> Unit
    ) -> Unit
) {
    var selectedPhaseIndex by remember { mutableIntStateOf(0) }
    var activeMission by remember { mutableStateOf<JourneyMission?>(null) }

    val missions = (missionsState as? UiState.Success)?.data.orEmpty()
    val submissions = (submissionsState as? UiState.Success)?.data.orEmpty()
    val submissionByDay = remember(submissions) { submissions.associateBy { it.dayNumber } }

    val approvedCount = submissions.count { it.status == "APPROVED" }
    val pendingCount = submissions.count { it.status == "PENDING" }
    val progress = (approvedCount / 30f).coerceIn(0f, 1f)

    val activeRange = journeyPhaseFilters[selectedPhaseIndex].range
    val filteredMissions = remember(missions, activeRange) {
        missions.filter { it.dayNumber.toInt() in activeRange }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header & Overall Progress
        item {
            GlassCard(accentBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "30-DAY ESPORTS JOURNEY",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite
                        )
                        Text(
                            text = "Rewards & XP unlock only after admin verification.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChromeSilver
                        )
                    }
                    Surface(
                        onClick = onOpenRewards,
                        color = EliteGoldContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EliteGold.copy(alpha = 0.7f)),
                        modifier = Modifier.testTag("journey_rewards_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WorkspacePremium,
                                contentDescription = "View Certificate",
                                tint = EliteGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text("REWARDS", style = MaterialTheme.typography.labelMedium, color = EliteGold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "$approvedCount / 30 VERIFIED",
                        style = MaterialTheme.typography.titleLarge,
                        color = VerifiedEmerald
                    )
                    Text(
                        text = "$pendingCount IN REVIEW",
                        style = MaterialTheme.typography.labelLarge,
                        color = PendingAmber
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = NeonCrimson,
                    trackColor = ObsidianSurface
                )
            }
        }

        // Phase Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(journeyPhaseFilters.indices.toList()) { index ->
                    val filter = journeyPhaseFilters[index]
                    FilterChip(
                        selected = selectedPhaseIndex == index,
                        onClick = { selectedPhaseIndex = index },
                        label = { Text(filter.label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepCrimsonContainer,
                            selectedLabelColor = NeonCrimson,
                            containerColor = CarbonCard,
                            labelColor = ChromeSilver
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedPhaseIndex == index,
                            borderColor = SteelBorder,
                            selectedBorderColor = NeonCrimson
                        )
                    )
                }
            }
        }

        if (missionsState is UiState.Loading || submissionsState is UiState.Loading) {
            item { LoadingPanel("Loading 30-day mission roadmap...") }
        } else if (submissionsState is UiState.Error) {
            item { ErrorRetryPanel(submissionsState.message) }
        } else {
            items(filteredMissions, key = { it.dayNumber }) { mission ->
                val submission = submissionByDay[mission.dayNumber]
                MissionDayCard(
                    mission = mission,
                    submission = submission,
                    onClick = { activeMission = mission }
                )
            }
        }
    }

    val selected = activeMission
    if (selected != null && profile != null) {
        val existingSub = submissionByDay[selected.dayNumber]
        MissionSubmissionDialog(
            mission = selected,
            existingSubmission = existingSub,
            isBusy = isBusy,
            onDismiss = { activeMission = null },
            onSubmit = { summary, screenshot, videoLink, kills, matches, wins ->
                onSubmitMission(
                    profile.playerName,
                    selected,
                    summary,
                    screenshot,
                    videoLink,
                    kills,
                    matches,
                    wins,
                    existingSub
                ) {
                    activeMission = null
                }
            }
        )
    }
}

@Composable
private fun MissionDayCard(
    mission: JourneyMission,
    submission: MissionSubmission?,
    onClick: () -> Unit
) {
    val status = submission?.status ?: "NOT_SUBMITTED"
    val accentBorder = status == "APPROVED" || status == "PENDING"
    GlassCard(
        accentBorder = accentBorder,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("mission_day_${mission.dayNumber}_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = if (status == "APPROVED") VerifiedEmeraldContainer else DeepCrimsonContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        1.dp,
                        if (status == "APPROVED") VerifiedEmerald else NeonCrimson
                    )
                ) {
                    Text(
                        text = "DAY ${mission.dayNumber.toString().padStart(2, '0')}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (status == "APPROVED") VerifiedEmerald else NeonCrimson,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                StatusPill(
                    label = "+${mission.xpReward} XP",
                    containerColor = CarbonElevated,
                    contentColor = EliteGold,
                    icon = Icons.Filled.Bolt
                )
            }
            if (submission != null) {
                VerificationStatusPill(status = submission.status)
            } else {
                StatusPill(
                    label = "OPEN",
                    containerColor = ObsidianSurface,
                    contentColor = AshGrey
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = mission.phase.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = NeonCrimson
        )
        Text(
            text = mission.title,
            style = MaterialTheme.typography.titleLarge,
            color = PureWhite
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = mission.description,
            style = MaterialTheme.typography.bodyMedium,
            color = ChromeSilver
        )

        if (submission != null && submission.reviewerNote.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    1.dp,
                    if (submission.status == "REJECTED") DangerRed.copy(alpha = 0.6f) else VerifiedEmerald.copy(alpha = 0.5f)
                )
            ) {
                Text(
                    text = "Admin Note: ${submission.reviewerNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            val actionLabel = when (status) {
                "APPROVED" -> "Verified Proof"
                "PENDING" -> "Awaiting Admin Review"
                "REJECTED" -> "Resubmit Proof"
                else -> "Submit Task Proof"
            }
            Text(
                text = actionLabel.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = when (status) {
                    "APPROVED" -> VerifiedEmerald
                    "PENDING" -> PendingAmber
                    else -> NeonCrimson
                }
            )
        }
    }
}

@Composable
private fun MissionSubmissionDialog(
    mission: JourneyMission,
    existingSubmission: MissionSubmission?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        summary: String,
        screenshot: String,
        videoLink: String,
        kills: Long,
        matches: Long,
        wins: Long
    ) -> Unit
) {
    val context = LocalContext.current
    val readOnly = existingSubmission != null && existingSubmission.status != "REJECTED"

    var summary by remember(mission.dayNumber) { mutableStateOf(existingSubmission?.proofSummary.orEmpty()) }
    var screenshotData by remember(mission.dayNumber) { mutableStateOf(existingSubmission?.screenshotData.orEmpty()) }
    var videoLink by remember(mission.dayNumber) { mutableStateOf(existingSubmission?.videoLink.orEmpty()) }
    var killsText by remember(mission.dayNumber) { mutableStateOf((existingSubmission?.reportedKills ?: 0L).toString()) }
    var matchesText by remember(mission.dayNumber) { mutableStateOf((existingSubmission?.reportedMatches ?: 1L).toString()) }
    var winsText by remember(mission.dayNumber) { mutableStateOf((existingSubmission?.reportedWins ?: 0L).toString()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val encoded = MediaUtils.encodeUriToBase64Thumbnail(context, uri)
            if (encoded != null) {
                screenshotData = encoded
                errorText = null
            } else {
                errorText = "Unable to process screenshot image."
            }
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            videoLink = "device-video://${uri.lastPathSegment ?: "gameplay_clip.mp4"}"
            errorText = null
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "DAY ${mission.dayNumber} MISSION",
                        style = MaterialTheme.typography.headlineSmall,
                        color = NeonCrimson
                    )
                    if (existingSubmission != null) {
                        VerificationStatusPill(status = existingSubmission.status)
                    }
                }
                Text(
                    text = mission.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = mission.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = ChromeSilver
                )
                StatusPill(
                    label = "VERIFIED REWARD: +${mission.xpReward} XP",
                    containerColor = EliteGoldContainer,
                    contentColor = EliteGold,
                    icon = Icons.Filled.Bolt
                )

                if (existingSubmission?.reviewerNote?.isNotBlank() == true) {
                    Surface(
                        color = ObsidianSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, PendingAmber.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "Admin Feedback: ${existingSubmission.reviewerNote}",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (!readOnly) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                imagePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, if (screenshotData.isNotBlank()) VerifiedEmerald else NeonCrimson)
                        ) {
                            Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (screenshotData.isNotBlank()) "Screenshot ✓" else "Screenshot", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = {
                                videoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                            },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, if (videoLink.isNotBlank()) VerifiedEmerald else SteelBorder)
                        ) {
                            Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pick Video", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                if (screenshotData.isNotBlank()) {
                    ProofImagePreview(
                        imageData = screenshotData,
                        contentDescription = "Submitted mission screenshot",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }

                OutlinedTextField(
                    value = videoLink,
                    onValueChange = { if (!readOnly) videoLink = it.take(500) },
                    readOnly = readOnly,
                    label = { Text("Gameplay Video Link / Clip Ref") },
                    placeholder = { Text("Paste highlight URL or pick gameplay video") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = killsText,
                        onValueChange = { if (!readOnly) killsText = it.filter { c -> c.isDigit() }.take(3) },
                        readOnly = readOnly,
                        label = { Text("Kills") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = matchesText,
                        onValueChange = { if (!readOnly) matchesText = it.filter { c -> c.isDigit() }.take(2) },
                        readOnly = readOnly,
                        label = { Text("Matches") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = winsText,
                        onValueChange = { if (!readOnly) winsText = it.filter { c -> c.isDigit() }.take(2) },
                        readOnly = readOnly,
                        label = { Text("Wins") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = summary,
                    onValueChange = { if (!readOnly) summary = it.take(500) },
                    readOnly = readOnly,
                    label = { Text("Practice Notes & Evidence Summary") },
                    placeholder = { Text("Describe drills completed, sensitivity tweaks, or match takeaways...") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorText != null) {
                    Text(
                        text = errorText.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonCrimson
                    )
                }
            }
        },
        confirmButton = {
            if (!readOnly) {
                Button(
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson),
                    onClick = {
                        val kills = killsText.toLongOrNull() ?: 0L
                        val matches = matchesText.toLongOrNull() ?: 0L
                        val wins = winsText.toLongOrNull() ?: 0L
                        when {
                            summary.trim().length < 5 -> errorText = "Enter at least 5 characters describing your practice proof."
                            screenshotData.isBlank() && videoLink.trim().isBlank() ->
                                errorText = "Attach a screenshot or gameplay video link as evidence."
                            wins > matches -> errorText = "Wins cannot exceed matches played."
                            else -> onSubmit(summary, screenshotData, videoLink, kills, matches, wins)
                        }
                    },
                    modifier = Modifier.testTag("submit_mission_task_button")
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (isBusy) "Submitting..."
                        else if (existingSubmission?.status == "REJECTED") "Resubmit Task"
                        else "Submit Task"
                    )
                }
            } else {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = CarbonElevated)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Done", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            if (!readOnly) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = ChromeSilver)
                }
            }
        }
    )
}
