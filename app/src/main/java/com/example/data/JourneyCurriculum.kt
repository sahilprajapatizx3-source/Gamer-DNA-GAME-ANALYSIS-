package com.example.data

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.roundToLong

object JourneyCurriculum {

    val defaultMissions: List<JourneyMission> = listOf(
        // Days 1-5: Aim control, movement and basic gameplay practice
        JourneyMission("day_01", 1, "Phase 1 • Aim & Movement", "Sensitivity Calibration & Drag Headshot Lab", "Spend 20 minutes in Training Grounds calibrating Red Dot & General sensitivity. Execute 50 clean drag headshots on moving bots and capture your results.", 150),
        JourneyMission("day_02", 2, "Phase 1 • Aim & Movement", "One-Tap Precision & Weapon Switch Rhythm", "Practice Desert Eagle & Woodpecker one-tap drills with instant melee quick-switch after every shot. Record a short clip or scoreboard screenshot.", 150),
        JourneyMission("day_03", 3, "Phase 1 • Aim & Movement", "Crouch Gloo Wall Speed Drill", "Master fast sit-up Gloo Wall deployment under fire in Training Grounds & Clash Squad. Complete 30 consecutive clean crouch walls.", 150),
        JourneyMission("day_04", 4, "Phase 1 • Aim & Movement", "360° Movement & Cover Peeking", "Practice right-hand peek advantage, jump-shot timing, and sprint-canceling around hard cover in 3 Clash Squad matches.", 150),
        JourneyMission("day_05", 5, "Phase 1 • Aim & Movement", "Close-Range SMG & Shotgun Control", "Run MP40 and M1887 close-quarters duels. Focus on crosshair placement at chest-to-head level before firing.", 200),

        // Days 6-10: Accuracy, positioning and gameplay improvement
        JourneyMission("day_06", 6, "Phase 2 • Accuracy & Positioning", "Mid-Range AR Recoil Control", "Track moving targets at 40-80m with SCAR/Groza/M4A1 using burst-reset discipline. Log accuracy & damage in 2 ranked matches.", 175),
        JourneyMission("day_07", 7, "Phase 2 • Accuracy & Positioning", "High-Ground & Power Position Control", "Play 2 BR Ranked matches prioritizing ridge lines, compound roofs, and early zone elevation over chasing risky early kills.", 175),
        JourneyMission("day_08", 8, "Phase 2 • Accuracy & Positioning", "Sniper Quick-Scope & Double AWM Drill", "Practice quick-scope switching and peek-shoot timing with AWM/M82B to punish exposed rotations.", 175),
        JourneyMission("day_09", 9, "Phase 2 • Accuracy & Positioning", "Utility Mastery: Grenade Cooking & Flash Timing", "Score at least 3 utility knocks or force enemy relocations using cooked grenades and smoke/flash setups in CS Ranked.", 175),
        JourneyMission("day_10", 10, "Phase 2 • Accuracy & Positioning", "Phase 2 Accuracy Checkpoint", "Submit evidence from a high-damage ranked session demonstrating improved headshot percentage and minimal open-field deaths.", 250),

        // Days 11-15: Match strategy, survival and decision-making
        JourneyMission("day_11", 11, "Phase 3 • Strategy & Survival", "Early Drop Route & Fast Loot Efficiency", "Choose a consistent tournament drop spot on Bermuda or Purgatory. Secure Level 2+ vest, primary AR/SMG, and 3+ Gloo Walls within 90 seconds.", 200),
        JourneyMission("day_12", 12, "Phase 3 • Strategy & Survival", "Safe Zone Prediction & Rotation Timing", "Rotate before Zone 2 closes in 3 consecutive BR Ranked matches without taking edge-gatekeeping damage.", 200),
        JourneyMission("day_13", 13, "Phase 3 • Strategy & Survival", "Third-Party Discipline & Fight Selection", "Identify when to disengage vs third-party. Log 2 matches where you reach Top 5 by taking only advantageous fights.", 200),
        JourneyMission("day_14", 14, "Phase 3 • Strategy & Survival", "1v2 & 1v3 Clutch Decision-Making", "Isolate 1v1 angles using Gloo Walls and terrain in Clash Squad Ranked. Document your clutch breakdown and scoreboard.", 200),
        JourneyMission("day_15", 15, "Phase 3 • Strategy & Survival", "Mid-Journey Survival Milestone", "Achieve Top 3 placement in BR Ranked with balanced eliminations and survival time. Submit scoreboard screenshot and strategy notes.", 300),

        // Days 16-20: Ranked gameplay, consistency and match reviews
        JourneyMission("day_16", 16, "Phase 4 • Ranked Consistency", "3-Match Ranked Consistency Block", "Play 3 back-to-back BR or CS Ranked matches maintaining steady eliminations and zero early-drop eliminations.", 225),
        JourneyMission("day_17", 17, "Phase 4 • Ranked Consistency", "VOD Self-Review: Mistake Identification", "Review a recent match loss, list 3 positioning or aim errors, and demonstrate fixing one in your next ranked game.", 225),
        JourneyMission("day_18", 18, "Phase 4 • Ranked Consistency", "End-Zone Micro-Rotations (Zone 4-6)", "Practice late-circle Gloo Wall pathing, heal-timing, and cover trading during high-pressure final circles.", 225),
        JourneyMission("day_19", 19, "Phase 4 • Ranked Consistency", "High-Damage Pressure Session", "Focus on sustained damage output and entry knocks in ranked play. Submit scoreboard proof of damage and eliminations.", 225),
        JourneyMission("day_20", 20, "Phase 4 • Ranked Consistency", "Phase 4 Consistency Benchmark", "Complete a 4-match verified ranked block targeting positive K/D and consistent Top 5 finishes.", 325),

        // Days 21-25: Gameplay recording, highlights and performance analysis
        JourneyMission("day_21", 21, "Phase 5 • Recording & Analysis", "Capture Clean High-FPS Match Footage", "Record a full ranked match or custom scrim with clear HUD visibility and zero distractions. Attach video link or frame screenshot.", 250),
        JourneyMission("day_22", 22, "Phase 5 • Recording & Analysis", "Curate Signature Clutch Highlight", "Clip your sharpest 30-60 second gunfight or multi-kill sequence and upload it to your GAMER DNA Clips gallery.", 250),
        JourneyMission("day_23", 23, "Phase 5 • Recording & Analysis", "Damage-to-Elimination Efficiency Audit", "Analyze your last 5 matches for wasted engagements vs confirmed knocks. Submit your match log and tactical notes.", 250),
        JourneyMission("day_24", 24, "Phase 5 • Recording & Analysis", "Custom Scrim Lobby Simulation", "Compete in a high-intensity custom room or competitive lobby emphasizing disciplined rotations and comms.", 250),
        JourneyMission("day_25", 25, "Phase 5 • Recording & Analysis", "Highlight Reel Assembly", "Publish at least 2 verified highlight clips showcasing both close-range mechanics and mid-range spray/tracking.", 350),

        // Days 26-30: Advanced practice, final performance review and esports portfolio preparation
        JourneyMission("day_26", 26, "Phase 6 • Pro Readiness & Portfolio", "Role Specialization Drill (Rusher / IGL / Sniper)", "Lock in your primary competitive role and execute 3 matches strictly fulfilling that tactical responsibility.", 275),
        JourneyMission("day_27", 27, "Phase 6 • Pro Readiness & Portfolio", "High-Pressure Mental Reset Protocol", "Play a 3-match ranked series practicing calm decision-making under low-HP/final-zone stress. Log performance takeaways.", 275),
        JourneyMission("day_28", 28, "Phase 6 • Pro Readiness & Portfolio", "Full Competitive Scrim Showcase", "Deliver a complete competitive match performance with screenshot and clip proof demonstrating all trained fundamentals.", 300),
        JourneyMission("day_29", 29, "Phase 6 • Pro Readiness & Portfolio", "Final Performance & Profile Audit", "Polish your GAMER DNA bio, Free Fire MAX UID, profile banner, and public highlight portfolio for pro review.", 300),
        JourneyMission("day_30", 30, "Phase 6 • Pro Readiness & Portfolio", "30-Day Esports Graduation Assessment", "Submit your capstone match evidence and 30-day self-evaluation for final Admin verification and Esports Journey Certificate review.", 500)
    )

    fun computePerformanceScore(
        kdRatio: Double,
        totalEliminations: Long,
        highestSingleMatchElims: Long,
        winRate: Double,
        consistencyScore: Double,
        verifiedDaysCount: Long
    ): Long {
        val kdComponent = min(kdRatio, 15.0) * 140.0
        val elimComponent = min(totalEliminations.toDouble(), 2000.0) * 0.45
        val peakComponent = min(highestSingleMatchElims.toDouble(), 30.0) * 22.0
        val winComponent = min(winRate, 100.0) * 9.0
        val consistencyComponent = min(consistencyScore, 100.0) * 11.0
        val journeyComponent = min(verifiedDaysCount.toDouble(), 30.0) * 35.0
        return max(0L, (kdComponent + elimComponent + peakComponent + winComponent + consistencyComponent + journeyComponent).roundToLong())
    }

    fun computePerformanceRank(performanceScore: Long, verifiedMatches: Long, verifiedDays: Long): String {
        if (verifiedMatches == 0L && verifiedDays == 0L && performanceScore == 0L) return "UNRANKED"
        return when {
            performanceScore >= 4200L -> "APEX_DNA"
            performanceScore >= 3400L -> "GRANDMASTER"
            performanceScore >= 2700L -> "HEROIC"
            performanceScore >= 2100L -> "DIAMOND"
            performanceScore >= 1500L -> "PLATINUM"
            performanceScore >= 1000L -> "GOLD"
            performanceScore >= 550L -> "SILVER"
            else -> "BRONZE"
        }
    }

    fun computeLevel(totalXp: Long): Long {
        return max(1L, (totalXp / 350L) + 1L)
    }

    fun xpProgressInCurrentLevel(totalXp: Long): Float {
        val remainder = totalXp % 350L
        return (remainder / 350f).coerceIn(0f, 1f)
    }

    fun formatRankDisplay(rank: String): String = when (rank) {
        "APEX_DNA" -> "APEX DNA"
        else -> rank.replace("_", " ")
    }

    fun roundTwoDecimals(value: Double): Double = (value * 100.0).roundToInt() / 100.0
}
