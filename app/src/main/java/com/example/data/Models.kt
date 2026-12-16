package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class PlayerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerName: String = "",
    val freeFireUid: String = "",
    val bio: String = "",
    val avatarData: String = "",
    val bannerData: String = "preset_crimson",
    val profilePublic: Boolean = true,
    val uidVisible: Boolean = true,
    val totalEliminations: Long = 0L,
    val totalMatches: Long = 0L,
    val totalWins: Long = 0L,
    val highestSingleMatchElims: Long = 0L,
    val kdRatio: Double = 0.0,
    val winRate: Double = 0.0,
    val consistencyScore: Double = 0.0,
    val weeklyImprovement: Double = 0.0,
    val monthlyImprovement: Double = 0.0,
    val performanceScore: Long = 0L,
    val performanceRank: String = "UNRANKED",
    val level: Long = 1L,
    val totalXp: Long = 0L,
    val verifiedDaysCount: Long = 0L,
    val verifiedPlayer: Boolean = false,
    val eliteBadgeAwarded: Boolean = false,
    val journeyStatus: String = "NOT_STARTED",
    val accountStatus: String = "ACTIVE",
    val badges: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class JourneyMission(
    @DocumentId val id: String = "",
    val dayNumber: Long = 1L,
    val phase: String = "",
    val title: String = "",
    val description: String = "",
    val xpReward: Long = 150L,
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MissionSubmission(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerName: String = "",
    val dayNumber: Long = 1L,
    val missionTitle: String = "",
    val xpReward: Long = 150L,
    val proofSummary: String = "",
    val screenshotData: String = "",
    val videoLink: String = "",
    val reportedKills: Long = 0L,
    val reportedMatches: Long = 0L,
    val reportedWins: Long = 0L,
    val status: String = "PENDING",
    val reviewerNote: String = "",
    val reviewedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PerformanceLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerName: String = "",
    val matchMode: String = "BR_RANKED",
    val eliminations: Long = 0L,
    val deaths: Long = 1L,
    val wonMatch: Boolean = false,
    val damageDealt: Long = 0L,
    val placement: Long = 1L,
    val screenshotData: String = "",
    val notes: String = "",
    val status: String = "PENDING",
    val reviewerNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GameplayClip(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerName: String = "",
    val title: String = "",
    val description: String = "",
    val clipType: String = "HIGHLIGHT",
    val videoUrl: String = "",
    val thumbnailData: String = "",
    val eliminations: Long = 0L,
    val matchMode: String = "BR_RANKED",
    val damageDealt: Long = 0L,
    val clipPublic: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EsportsCertificate(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerName: String = "",
    val freeFireUid: String = "",
    val certificateCode: String = "",
    val completionDateLabel: String = "",
    val finalPerformanceScore: Long = 0L,
    val finalKdRatio: Double = 0.0,
    val verifiedDays: Long = 30L,
    val issuedBy: String = "",
    val revoked: Boolean = false,
    val certificatePublic: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class MatchModeOption(val code: String, val label: String) {
    BR_RANKED("BR_RANKED", "BR Ranked"),
    CS_RANKED("CS_RANKED", "CS Ranked"),
    CUSTOM_SCRIM("CUSTOM_SCRIM", "Custom Scrim"),
    TOURNAMENT("TOURNAMENT", "Tournament Practice");

    companion object {
        fun fromCode(raw: String): MatchModeOption =
            entries.firstOrNull { it.code == raw } ?: BR_RANKED
    }
}

enum class ClipTypeOption(val code: String, val label: String) {
    HIGHLIGHT("HIGHLIGHT", "Highlight"),
    CLUTCH("CLUTCH", "1v4 Clutch"),
    FULL_MATCH("FULL_MATCH", "Full Match"),
    TRAINING("TRAINING", "Training Drill");

    companion object {
        fun fromCode(raw: String): ClipTypeOption =
            entries.firstOrNull { it.code == raw } ?: HIGHLIGHT
    }
}

enum class LeaderboardCategory(val label: String) {
    OVERALL_SCORE("Overall DNA"),
    HIGHEST_KD("Highest K/D"),
    HIGHEST_ELIMS("Top Elims"),
    SINGLE_MATCH("Single Match"),
    MOST_IMPROVED("Most Improved"),
    JOURNEY_30("30-Day Elite")
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
