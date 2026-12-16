package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EsportsCertificate
import com.example.data.GameplayClip
import com.example.data.JourneyCurriculum
import com.example.data.MediaUtils
import com.example.data.PlayerProfile
import com.example.ui.components.GlassCard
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
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VerifiedEmeraldContainer

@Composable
fun RewardsCertificateScreen(
    profile: PlayerProfile?,
    certificate: EsportsCertificate?,
    myClips: List<GameplayClip>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("rewards_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = PureWhite
                    )
                }
                Column {
                    Text(
                        text = "ESPORTS REWARDS & PORTFOLIO",
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite
                    )
                    Text(
                        text = "Official verified certificate, Elite Badge & shareable pro report",
                        style = MaterialTheme.typography.bodySmall,
                        color = ChromeSilver
                    )
                }
            }
        }

        if (profile != null) {
            // Certificate Visual Card
            item {
                val isIssued = certificate != null && !certificate.revoked
                if (isIssued && certificate != null) {
                    OfficialCertificateCard(
                        certificate = certificate,
                        showUid = profile.uidVisible
                    )
                } else {
                    LockedCertificateCard(
                        verifiedDays = profile.verifiedDaysCount,
                        journeyStatus = profile.journeyStatus
                    )
                }
            }

            // Elite Badge & Completion Status
            item {
                GlassCard(accentBorder = profile.eliteBadgeAwarded) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_elite_crest_1797390039444),
                                contentDescription = "Elite Crest Badge",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(
                                        1.5.dp,
                                        if (profile.eliteBadgeAwarded) EliteGold else SteelBorder,
                                        RoundedCornerShape(14.dp)
                                    )
                            )
                            Column {
                                Text(
                                    text = "GAMER DNA ELITE BADGE",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (profile.eliteBadgeAwarded) EliteGold else PureWhite
                                )
                                Text(
                                    text = if (profile.eliteBadgeAwarded) {
                                        "Awarded • Verified 30-Day Esports Finisher"
                                    } else {
                                        "Locked • Complete & verify all 30 journey days"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ChromeSilver
                                )
                            }
                        }
                        VerificationStatusPill(
                            status = if (profile.eliteBadgeAwarded) "ELITE" else profile.journeyStatus
                        )
                    }
                }
            }

            // Final Performance Report
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Verified Performance Report")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMetricTile(
                            label = "DNA Score",
                            value = profile.performanceScore.toString(),
                            accent = VerifiedEmerald,
                            sublabel = JourneyCurriculum.formatRankDisplay(profile.performanceRank),
                            modifier = Modifier.weight(1f)
                        )
                        StatMetricTile(
                            label = "Verified K/D",
                            value = String.format("%.2f", profile.kdRatio),
                            accent = NeonCrimson,
                            sublabel = "${profile.totalEliminations} total elims",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMetricTile(
                            label = "Peak Match",
                            value = "${profile.highestSingleMatchElims}",
                            accent = EliteGold,
                            sublabel = "Highest single match",
                            modifier = Modifier.weight(1f)
                        )
                        StatMetricTile(
                            label = "Consistency",
                            value = "${profile.consistencyScore.toInt()}%",
                            sublabel = "${profile.totalWins}/${profile.totalMatches} wins (${profile.winRate.toInt()}%)",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Shareable Player Portfolio Action
            item {
                val publicClipsCount = myClips.count { it.clipPublic }
                Button(
                    onClick = {
                        val portfolio = MediaUtils.buildShareablePortfolioText(
                            profile = profile,
                            certificate = certificate,
                            publicClipsCount = publicClipsCount
                        )
                        MediaUtils.shareText(
                            context = context,
                            subject = "GAMER DNA Esports Portfolio — ${profile.playerName}",
                            body = portfolio
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("share_portfolio_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "SHARE ESPORTS PORTFOLIO",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Explicit Transparency Disclaimer
            item {
                Surface(
                    color = ObsidianSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SteelBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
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

@Composable
private fun OfficialCertificateCard(
    certificate: EsportsCertificate,
    showUid: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    listOf(CarbonElevated, ObsidianSurface, DeepCrimsonContainer.copy(alpha = 0.7f))
                )
            )
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(listOf(EliteGold, NeonCrimson, ChromeSilver)),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_elite_crest_1797390039444),
                contentDescription = "GAMER DNA Certificate Seal",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.5.dp, EliteGold, RoundedCornerShape(18.dp))
            )
            StatusPill(
                label = "VERIFIED COMPLETION CERTIFICATE",
                containerColor = VerifiedEmeraldContainer,
                contentColor = VerifiedEmerald,
                icon = Icons.Filled.Verified
            )
            Text(
                text = "GAMER DNA ESPORTS ACADEMY",
                style = MaterialTheme.typography.labelLarge,
                color = ChromeSilver
            )
            Text(
                text = certificate.playerName.uppercase(),
                style = MaterialTheme.typography.displayMedium,
                color = PureWhite,
                textAlign = TextAlign.Center
            )
            if (showUid && certificate.freeFireUid.isNotBlank()) {
                Text(
                    text = "FREE FIRE MAX UID: ${certificate.freeFireUid}",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonCrimson
                )
            }
            Text(
                text = "Has successfully completed and verified all ${certificate.verifiedDays} days of the GAMER DNA Free Fire MAX Esports Development Journey.",
                style = MaterialTheme.typography.bodyMedium,
                color = ChromeSilver,
                textAlign = TextAlign.Center
            )
            HorizontalDivider(color = SteelBorder)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("COMPLETED", style = MaterialTheme.typography.labelSmall, color = AshGrey)
                    Text(certificate.completionDateLabel, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("DNA SCORE", style = MaterialTheme.typography.labelSmall, color = AshGrey)
                    Text("${certificate.finalPerformanceScore}", style = MaterialTheme.typography.titleSmall, color = EliteGold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("CERT CODE", style = MaterialTheme.typography.labelSmall, color = AshGrey)
                    Text(certificate.certificateCode, style = MaterialTheme.typography.titleSmall, color = NeonCrimson)
                }
            }
        }
    }
}

@Composable
private fun LockedCertificateCard(
    verifiedDays: Long,
    journeyStatus: String
) {
    GlassCard(accentBorder = true) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CarbonElevated)
                    .border(1.dp, SteelBorder, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Certificate locked",
                    tint = NeonCrimson,
                    modifier = Modifier.size(34.dp)
                )
            }
            Text(
                text = "ESPORTS JOURNEY CERTIFICATE",
                style = MaterialTheme.typography.headlineSmall,
                color = PureWhite,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Certificates are strictly awarded after all 30 training days are completed and verified by an authorized GAMER DNA administrator.",
                style = MaterialTheme.typography.bodyMedium,
                color = ChromeSilver,
                textAlign = TextAlign.Center
            )
            LinearProgressIndicator(
                progress = { (verifiedDays / 30f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = NeonCrimson,
                trackColor = ObsidianSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$verifiedDays / 30 Verified Days",
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite
                )
                VerificationStatusPill(status = journeyStatus)
            }
        }
    }
}
