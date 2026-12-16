package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ClipTypeOption
import com.example.data.GameplayClip
import com.example.data.MediaUtils
import com.example.data.PlayerProfile
import com.example.data.UiState
import com.example.ui.components.EmptyStatePanel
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
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.VerifiedEmerald

@Composable
fun ClipsScreen(
    profile: PlayerProfile?,
    currentUserId: String,
    publicClipsState: UiState<List<GameplayClip>>,
    myClipsState: UiState<List<GameplayClip>>,
    isBusy: Boolean,
    onUploadClip: (
        playerName: String,
        title: String,
        description: String,
        clipType: ClipTypeOption,
        videoUrl: String,
        thumbnailData: String,
        eliminations: Long,
        matchMode: String,
        damageDealt: Long,
        clipPublic: Boolean,
        profileIsPublic: Boolean,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteClip: (String) -> Unit
) {
    val context = LocalContext.current
    var showOnlyMine by remember { mutableStateOf(false) }
    var selectedType by remember { mutableStateOf<ClipTypeOption?>(null) }
    var showUploadDialog by remember { mutableStateOf(false) }
    var clipPendingDelete by remember { mutableStateOf<GameplayClip?>(null) }

    val activeState = if (showOnlyMine) myClipsState else publicClipsState
    val rawClips = (activeState as? UiState.Success)?.data.orEmpty()
    val filteredClips = remember(rawClips, selectedType) {
        if (selectedType == null) rawClips else rawClips.filter { it.clipType == selectedType!!.code }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(accentBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "GAMEPLAY CLIPS GALLERY",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite
                        )
                        Text(
                            text = "Upload Free Fire MAX highlights, clutches, and match stat reels.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChromeSilver
                        )
                    }
                    Button(
                        onClick = { showUploadDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson),
                        modifier = Modifier.testTag("upload_clip_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("UPLOAD", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showOnlyMine,
                        onClick = { showOnlyMine = false },
                        label = { Text("Public Showcase") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepCrimsonContainer,
                            selectedLabelColor = NeonCrimson
                        ),
                        modifier = Modifier.testTag("clips_tab_public")
                    )
                    FilterChip(
                        selected = showOnlyMine,
                        onClick = { showOnlyMine = true },
                        label = { Text("My Clips") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepCrimsonContainer,
                            selectedLabelColor = NeonCrimson
                        ),
                        modifier = Modifier.testTag("clips_tab_mine")
                    )
                }
            }
        }

        // Clip Type Filter Row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedType == null,
                        onClick = { selectedType = null },
                        label = { Text("All Types") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CarbonElevated,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
                items(ClipTypeOption.entries) { option ->
                    FilterChip(
                        selected = selectedType == option,
                        onClick = { selectedType = if (selectedType == option) null else option },
                        label = { Text(option.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepCrimsonContainer,
                            selectedLabelColor = NeonCrimson
                        )
                    )
                }
            }
        }

        when (activeState) {
            is UiState.Loading -> item { LoadingPanel("Loading gameplay clips...") }
            is UiState.Error -> item { ErrorRetryPanel(activeState.message) }
            is UiState.Success -> {
                if (filteredClips.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Filled.VideoLibrary,
                            title = if (showOnlyMine) "No Personal Clips Yet" else "No Public Highlights Yet",
                            subtitle = "Upload your first Free Fire MAX clutch or ranked highlight with match stats.",
                            actionText = "Upload Gameplay Clip",
                            onAction = { showUploadDialog = true }
                        )
                    }
                } else {
                    items(filteredClips, key = { it.id }) { clip ->
                        GameplayClipCard(
                            clip = clip,
                            isOwner = clip.userId == currentUserId,
                            onShare = {
                                val text = buildString {
                                    appendLine("GAMER DNA Highlight: ${clip.title}")
                                    appendLine("Player: ${clip.playerName} | Mode: ${clip.matchMode}")
                                    appendLine("Stats: ${clip.eliminations} Elims • ${clip.damageDealt} Damage")
                                    if (clip.description.isNotBlank()) appendLine(clip.description)
                                    if (clip.videoUrl.startsWith("http")) append("Watch: ${clip.videoUrl}")
                                }
                                MediaUtils.shareText(context, "GAMER DNA Clip — ${clip.title}", text)
                            },
                            onOpenLink = {
                                if (clip.videoUrl.startsWith("http")) {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(clip.videoUrl)))
                                    }
                                }
                            },
                            onDelete = { clipPendingDelete = clip }
                        )
                    }
                }
            }
        }
    }

    if (showUploadDialog && profile != null) {
        UploadClipDialog(
            profile = profile,
            isBusy = isBusy,
            onDismiss = { showUploadDialog = false },
            onSubmit = { title, desc, type, videoUrl, thumb, elims, mode, dmg, isPublic ->
                onUploadClip(
                    profile.playerName,
                    title,
                    desc,
                    type,
                    videoUrl,
                    thumb,
                    elims,
                    mode,
                    dmg,
                    isPublic,
                    profile.profilePublic
                ) {
                    showUploadDialog = false
                }
            }
        )
    }

    val toDelete = clipPendingDelete
    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { clipPendingDelete = null },
            containerColor = CarbonCard,
            title = { Text("Delete Clip?", color = PureWhite) },
            text = {
                Text(
                    "Remove \"${toDelete.title}\" permanently from your GAMER DNA gallery?",
                    color = ChromeSilver
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                    onClick = {
                        onDeleteClip(toDelete.id)
                        clipPendingDelete = null
                    }
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { clipPendingDelete = null }) {
                    Text("Cancel", color = ChromeSilver)
                }
            }
        )
    }
}

@Composable
private fun GameplayClipCard(
    clip: GameplayClip,
    isOwner: Boolean,
    onShare: () -> Unit,
    onOpenLink: () -> Unit,
    onDelete: () -> Unit
) {
    GlassCard(contentPadding = 0.dp, modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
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
                            listOf(ObsidianVoid.copy(alpha = 0.15f), ObsidianVoid.copy(alpha = 0.85f))
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatusPill(
                    label = ClipTypeOption.fromCode(clip.clipType).label.uppercase(),
                    containerColor = DeepCrimsonContainer.copy(alpha = 0.9f),
                    contentColor = NeonCrimson
                )
                VerificationStatusPill(status = if (clip.clipPublic) "PUBLIC" else "PRIVATE")
            }
            Icon(
                imageVector = Icons.Filled.PlayCircle,
                contentDescription = null,
                tint = PureWhite.copy(alpha = 0.9f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(48.dp)
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusPill(
                    label = "${clip.eliminations} ELIMS",
                    containerColor = ObsidianSurface.copy(alpha = 0.9f),
                    contentColor = NeonCrimson
                )
                StatusPill(
                    label = "${clip.damageDealt} DMG",
                    containerColor = ObsidianSurface.copy(alpha = 0.9f),
                    contentColor = EliteGold
                )
                StatusPill(
                    label = clip.matchMode.uppercase(),
                    containerColor = ObsidianSurface.copy(alpha = 0.9f),
                    contentColor = ChromeSilver
                )
            }
        }
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = clip.title,
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "By ${clip.playerName}",
                style = MaterialTheme.typography.labelMedium,
                color = NeonCrimson
            )
            if (clip.description.isNotBlank()) {
                Text(
                    text = clip.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ChromeSilver
                )
            }
            if (clip.videoUrl.isNotBlank()) {
                Text(
                    text = "Media: ${clip.videoUrl}",
                    style = MaterialTheme.typography.bodySmall,
                    color = AshGrey,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (clip.videoUrl.startsWith("http")) {
                    TextButton(onClick = onOpenLink) {
                        Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Watch", color = VerifiedEmerald)
                    }
                }
                if (clip.clipPublic) {
                    TextButton(onClick = onShare) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Share", color = ChromeSilver)
                    }
                }
                if (isOwner) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Delete clip",
                            tint = DangerRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UploadClipDialog(
    profile: PlayerProfile,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        title: String,
        description: String,
        clipType: ClipTypeOption,
        videoUrl: String,
        thumbnailData: String,
        eliminations: Long,
        matchMode: String,
        damageDealt: Long,
        clipPublic: Boolean
    ) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var clipType by remember { mutableStateOf(ClipTypeOption.HIGHLIGHT) }
    var videoUrl by remember { mutableStateOf("") }
    var thumbnailData by remember { mutableStateOf("") }
    var elimsText by remember { mutableStateOf("0") }
    var damageText by remember { mutableStateOf("0") }
    var matchMode by remember { mutableStateOf("BR Ranked") }
    var clipPublic by remember { mutableStateOf(profile.profilePublic) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val thumbPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val encoded = MediaUtils.encodeUriToBase64Thumbnail(context, uri)
            if (encoded != null) {
                thumbnailData = encoded
                errorText = null
            } else {
                errorText = "Unable to load selected cover image."
            }
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            videoUrl = "device-video://${uri.lastPathSegment ?: "highlight_clip.mp4"}"
            errorText = null
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = {
            Text("UPLOAD GAMEPLAY CLIP", style = MaterialTheme.typography.headlineSmall, color = PureWhite)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text("Clip Title") },
                    placeholder = { Text("1v4 Bermuda Final Zone Clutch") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ClipTypeOption.entries) { option ->
                        FilterChip(
                            selected = clipType == option,
                            onClick = { clipType = option },
                            label = { Text(option.label, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepCrimsonContainer,
                                selectedLabelColor = NeonCrimson
                            )
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            videoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, if (videoUrl.isNotBlank()) VerifiedEmerald else NeonCrimson)
                    ) {
                        Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pick Video", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = {
                            thumbPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, if (thumbnailData.isNotBlank()) VerifiedEmerald else SteelBorder)
                    ) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cover Image", style = MaterialTheme.typography.labelMedium)
                    }
                }

                if (thumbnailData.isNotBlank()) {
                    ProofImagePreview(
                        imageData = thumbnailData,
                        contentDescription = "Clip cover preview",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }

                OutlinedTextField(
                    value = videoUrl,
                    onValueChange = { videoUrl = it.take(500) },
                    label = { Text("Video URL or Picked Video") },
                    placeholder = { Text("https://... or tap Pick Video") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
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
                        value = damageText,
                        onValueChange = { damageText = it.filter { c -> c.isDigit() }.take(5) },
                        label = { Text("Damage") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = matchMode,
                    onValueChange = { matchMode = it.take(40) },
                    label = { Text("Match Mode") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(400) },
                    label = { Text("Description & Breakdown") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                if (profile.profilePublic) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Public Highlight Clip", style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                            Text("Allow other players to view and share", style = MaterialTheme.typography.bodySmall, color = AshGrey)
                        }
                        Switch(
                            checked = clipPublic,
                            onCheckedChange = { clipPublic = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = NeonCrimson)
                        )
                    }
                } else {
                    Surface(
                        color = ObsidianSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SteelBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = NeonCrimson, modifier = Modifier.size(16.dp))
                            Text(
                                "Your profile is Private — clips are automatically saved as Private.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChromeSilver
                            )
                        }
                    }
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
                    val elims = elimsText.toLongOrNull() ?: 0L
                    val dmg = damageText.toLongOrNull() ?: 0L
                    when {
                        title.trim().length < 2 -> errorText = "Enter a clip title (at least 2 characters)."
                        videoUrl.trim().isBlank() && thumbnailData.isBlank() ->
                            errorText = "Pick a video/cover image or enter a gameplay clip URL."
                        elims !in 0L..100L -> errorText = "Eliminations must be between 0 and 100."
                        dmg !in 0L..50000L -> errorText = "Damage must be between 0 and 50,000."
                        else -> onSubmit(title, description, clipType, videoUrl, thumbnailData, elims, matchMode, dmg, clipPublic)
                    }
                },
                modifier = Modifier.testTag("confirm_upload_clip_button")
            ) {
                Text(if (isBusy) "Saving..." else "Publish Clip")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = ChromeSilver)
            }
        }
    )
}
