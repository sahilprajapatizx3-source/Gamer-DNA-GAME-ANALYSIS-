package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.JourneyCurriculum
import com.example.data.LeaderboardCategory
import com.example.data.PlayerProfile
import com.example.data.UiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ErrorRetryPanel
import com.example.ui.components.GlassCard
import com.example.ui.components.LoadingPanel
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.ProofImagePreview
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
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VerifiedEmeraldContainer

@Composable
fun LeaderboardScreen(
    publicPlayersState: UiState<List<PlayerProfile>>,
    currentUserId: String
) {
    var selectedCategory by remember { mutableStateOf(LeaderboardCategory.OVERALL_SCORE) }
    var inspectedPlayer by remember { mutableStateOf<PlayerProfile?>(null) }

    val players = (publicPlayersState as? UiState.Success)?.data.orEmpty()

    val rankedPlayers = remember(players, selectedCategory) {
        val officialPool = players.filter { it.verifiedPlayer || it.verifiedDaysCount > 0L || it.totalMatches > 0L }
            .ifEmpty { players }
        when (selectedCategory) {
            LeaderboardCategory.OVERALL_SCORE -> officialPool.sortedWith(
                compareByDescending<PlayerProfile> { it.verifiedPlayer }
                    .thenByDescending { it.performanceScore }
                    .thenByDescending { it.kdRatio }
            )
            LeaderboardCategory.HIGHEST_KD -> officialPool.sortedWith(
                compareByDescending<PlayerProfile> { it.kdRatio }
                    .thenByDescending { it.totalEliminations }
            )
            LeaderboardCategory.HIGHEST_ELIMS -> officialPool.sortedWith(
                compareByDescending<PlayerProfile> { it.totalEliminations }
                    .thenByDescending { it.kdRatio }
            )
            LeaderboardCategory.SINGLE_MATCH -> officialPool.sortedWith(
                compareByDescending<PlayerProfile> { it.highestSingleMatchElims }
                    .thenByDescending { it.performanceScore }
            )
            LeaderboardCategory.MOST_IMPROVED -> officialPool.sortedWith(
                compareByDescending<PlayerProfile> { it.monthlyImprovement + it.weeklyImprovement }
                    .thenByDescending { it.performanceScore }
            )
            LeaderboardCategory.JOURNEY_30 -> officialPool.sortedWith(
                compareByDescending<PlayerProfile> { it.verifiedDaysCount }
                    .thenByDescending { it.totalXp }
            )
        }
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
                            text = "LIVE VERIFIED LEADERBOARD",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite
                        )
                        Text(
                            text = "Official rankings computed exclusively from admin-verified Free Fire MAX gameplay.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChromeSilver
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = EliteGold,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }

        // Category Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LeaderboardCategory.entries) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category.label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepCrimsonContainer,
                            selectedLabelColor = NeonCrimson,
                            containerColor = CarbonCard,
                            labelColor = ChromeSilver
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedCategory == category,
                            borderColor = SteelBorder,
                            selectedBorderColor = NeonCrimson
                        ),
                        modifier = Modifier.testTag("leaderboard_cat_${category.name.lowercase()}")
                    )
                }
            }
        }

        when (publicPlayersState) {
            is UiState.Loading -> {
                item { LoadingPanel("Loading live rankings...") }
            }
            is UiState.Error -> {
                item { ErrorRetryPanel(publicPlayersState.message) }
            }
            is UiState.Success -> {
                if (rankedPlayers.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Filled.Leaderboard,
                            title = "No Public Competitors Listed Yet",
                            subtitle = "Set your profile to Public and submit match evidence or 30-day mission proofs to appear on the official leaderboard."
                        )
                    }
                } else {
                    itemsIndexed(rankedPlayers, key = { _, p -> p.userId }) { index, player ->
                        val rankPos = index + 1
                        LeaderboardPlayerRow(
                            rankPosition = rankPos,
                            player = player,
                            category = selectedCategory,
                            isCurrentUser = player.userId == currentUserId,
                            onClick = { inspectedPlayer = player }
                        )
                    }
                }
            }
        }
    }

    val viewing = inspectedPlayer
    if (viewing != null) {
        PublicPlayerDetailDialog(
            player = viewing,
            onDismiss = { inspectedPlayer = null }
        )
    }
}

private fun formatCategoryMetric(player: PlayerProfile, category: LeaderboardCategory): Pair<String, String> =
    when (category) {
        LeaderboardCategory.OVERALL_SCORE -> "${player.performanceScore}" to "DNA SCORE"
        LeaderboardCategory.HIGHEST_KD -> String.format("%.2f", player.kdRatio) to "K/D RATIO"
        LeaderboardCategory.HIGHEST_ELIMS -> "${player.totalEliminations}" to "ELIMS"
        LeaderboardCategory.SINGLE_MATCH -> "${player.highestSingleMatchElims}" to "PEAK MATCH"
        LeaderboardCategory.MOST_IMPROVED -> {
            val totalDelta = player.weeklyImprovement + player.monthlyImprovement
            "${if (totalDelta >= 0) "+" else ""}${totalDelta.toInt()}%" to "GAIN"
        }
        LeaderboardCategory.JOURNEY_30 -> "${player.verifiedDaysCount}/30" to "DAYS"
    }

@Composable
private fun LeaderboardPlayerRow(
    rankPosition: Int,
    player: PlayerProfile,
    category: LeaderboardCategory,
    isCurrentUser: Boolean,
    onClick: () -> Unit
) {
    val (metricVal, metricLabel) = formatCategoryMetric(player, category)
    val rankColor = when (rankPosition) {
        1 -> EliteGold
        2 -> ChromeSilver
        3 -> NeonCrimson
        else -> AshGrey
    }

    GlassCard(
        accentBorder = isCurrentUser || rankPosition == 1,
        contentPadding = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("leaderboard_row_$rankPosition")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (rankPosition <= 3) DeepCrimsonContainer else ObsidianSurface),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#$rankPosition",
                    style = MaterialTheme.typography.titleSmall,
                    color = rankColor
                )
            }
            PlayerAvatar(
                playerName = player.playerName,
                avatarData = player.avatarData,
                size = 46.dp,
                verified = player.verifiedPlayer
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = player.playerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isCurrentUser) {
                        StatusPill(
                            label = "YOU",
                            containerColor = DeepCrimsonContainer,
                            contentColor = NeonCrimson
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (player.uidVisible && player.freeFireUid.isNotBlank()) {
                        Text(
                            text = "UID ${player.freeFireUid}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChromeSilver
                        )
                    }
                    Text(
                        text = JourneyCurriculum.formatRankDisplay(player.performanceRank),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (player.verifiedPlayer) VerifiedEmerald else AshGrey
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = metricVal,
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (rankPosition == 1) EliteGold else NeonCrimson
                )
                Text(
                    text = metricLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = AshGrey
                )
            }
        }
    }
}

@Composable
private fun PublicPlayerDetailDialog(
    player: PlayerProfile,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ProofImagePreview(
                    imageData = player.bannerData,
                    fallbackDrawable = R.drawable.img_profile_banner_1797390039645,
                    contentDescription = "${player.playerName} banner",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PlayerAvatar(
                        playerName = player.playerName,
                        avatarData = player.avatarData,
                        size = 50.dp,
                        verified = player.verifiedPlayer
                    )
                    Column {
                        Text(player.playerName, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                        if (player.uidVisible && player.freeFireUid.isNotBlank()) {
                            Text("UID: ${player.freeFireUid}", style = MaterialTheme.typography.bodySmall, color = NeonCrimson)
                        } else {
                            Text("UID Hidden", style = MaterialTheme.typography.bodySmall, color = AshGrey)
                        }
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(
                        label = JourneyCurriculum.formatRankDisplay(player.performanceRank),
                        containerColor = DeepCrimsonContainer,
                        contentColor = NeonCrimson
                    )
                    if (player.verifiedPlayer) {
                        StatusPill(
                            label = "VERIFIED",
                            containerColor = VerifiedEmeraldContainer,
                            contentColor = VerifiedEmerald,
                            icon = Icons.Filled.Verified
                        )
                    }
                    if (player.eliteBadgeAwarded) {
                        VerificationStatusPill(status = "ELITE")
                    }
                }
                if (player.bio.isNotBlank()) {
                    Text(player.bio, style = MaterialTheme.typography.bodyMedium, color = ChromeSilver)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatMetricTile("K/D", String.format("%.2f", player.kdRatio), NeonCrimson, modifier = Modifier.weight(1f))
                    StatMetricTile("Elims", "${player.totalEliminations}", PureWhite, modifier = Modifier.weight(1f))
                    StatMetricTile("Peak", "${player.highestSingleMatchElims}", EliteGold, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatMetricTile("Wins", "${player.totalWins}/${player.totalMatches}", modifier = Modifier.weight(1f))
                    StatMetricTile("30-Day", "${player.verifiedDaysCount}/30", VerifiedEmerald, modifier = Modifier.weight(1f))
                    StatMetricTile("Level", "Lv.${player.level}", modifier = Modifier.weight(1f))
                }
                if (player.badges.isNotEmpty()) {
                    Text("VERIFIED ACHIEVEMENTS", style = MaterialTheme.typography.labelMedium, color = AshGrey)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(player.badges) { badge ->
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
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = NeonCrimson)
            }
        }
    )
}
