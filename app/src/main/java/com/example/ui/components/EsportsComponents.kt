package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.rememberDecodedBase64Bitmap
import com.example.ui.theme.AshGrey
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.ChromeSilver
import com.example.ui.theme.CrimsonStroke
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.DeepCrimsonContainer
import com.example.ui.theme.EliteGold
import com.example.ui.theme.EliteGoldContainer
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingAmberContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VerifiedEmeraldContainer

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    accentBorder: Boolean = false,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderBrush = if (accentBorder) {
        Brush.linearGradient(listOf(NeonCrimson.copy(alpha = 0.85f), CrimsonStroke.copy(alpha = 0.45f), SteelBorder))
    } else {
        Brush.linearGradient(listOf(SteelBorder.copy(alpha = 0.9f), SteelBorder.copy(alpha = 0.35f)))
    }
    val bgBrush = Brush.verticalGradient(
        listOf(
            CarbonElevated.copy(alpha = 0.88f),
            CarbonCard.copy(alpha = 0.94f)
        )
    )
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bgBrush)
            .border(BorderStroke(1.dp, borderBrush), RoundedCornerShape(18.dp)),
        color = Color.Transparent,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun GamerDnaBrandMark(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_gamer_dna_icon_1797390037326),
            contentDescription = "GAMER DNA emblem",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(if (compact) 34.dp else 44.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, NeonCrimson.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
        )
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "GAMER ",
                    style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                    color = PureWhite
                )
                Text(
                    text = "DNA",
                    style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                    color = NeonCrimson
                )
            }
            if (!compact) {
                Text(
                    text = "FREE FIRE MAX ESPORTS",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChromeSilver
                )
            }
        }
    }
}

@Composable
fun PlayerAvatar(
    playerName: String,
    avatarData: String,
    size: Dp = 52.dp,
    verified: Boolean = false,
    modifier: Modifier = Modifier
) {
    val decoded = rememberDecodedBase64Bitmap(avatarData)
    val initials = playerName.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "FF" }

    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(listOf(DeepCrimsonContainer, CarbonElevated))
                )
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        if (verified) listOf(NeonCrimson, VerifiedEmerald)
                        else listOf(NeonCrimson.copy(alpha = 0.8f), SteelBorder)
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            when {
                decoded != null -> {
                    Image(
                        bitmap = decoded,
                        contentDescription = "$playerName avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                avatarData.startsWith("http") -> {
                    AsyncImage(
                        model = avatarData,
                        contentDescription = "$playerName avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite
                    )
                }
            }
        }
        if (verified) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(ObsidianSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Verified,
                    contentDescription = "Verified player",
                    tint = VerifiedEmerald,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    containerColor: Color,
    contentColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun VerificationStatusPill(status: String, modifier: Modifier = Modifier) {
    when (status.uppercase()) {
        "APPROVED", "VERIFIED", "COMPLETED" -> StatusPill(
            label = status.uppercase(),
            containerColor = VerifiedEmeraldContainer,
            contentColor = VerifiedEmerald,
            icon = Icons.Filled.CheckCircle,
            modifier = modifier
        )
        "PENDING", "IN_PROGRESS" -> StatusPill(
            label = status.replace("_", " "),
            containerColor = PendingAmberContainer,
            contentColor = PendingAmber,
            icon = Icons.Filled.HourglassTop,
            modifier = modifier
        )
        "REJECTED", "SUSPENDED" -> StatusPill(
            label = status.uppercase(),
            containerColor = DangerRedContainer,
            contentColor = DangerRed,
            icon = Icons.Filled.ErrorOutline,
            modifier = modifier
        )
        "ELITE" -> StatusPill(
            label = "ELITE",
            containerColor = EliteGoldContainer,
            contentColor = EliteGold,
            icon = Icons.Filled.WorkspacePremium,
            modifier = modifier
        )
        "PUBLIC" -> StatusPill(
            label = "PUBLIC",
            containerColor = CarbonElevated,
            contentColor = ChromeSilver,
            icon = Icons.Filled.Public,
            modifier = modifier
        )
        "PRIVATE" -> StatusPill(
            label = "PRIVATE",
            containerColor = DeepCrimsonContainer,
            contentColor = NeonCrimson,
            icon = Icons.Filled.Lock,
            modifier = modifier
        )
        else -> StatusPill(
            label = status.replace("_", " "),
            containerColor = CarbonElevated,
            contentColor = ChromeSilver,
            icon = Icons.Filled.Shield,
            modifier = modifier
        )
    }
}

@Composable
fun StatMetricTile(
    label: String,
    value: String,
    accent: Color = PureWhite,
    sublabel: String? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = ObsidianSurface.copy(alpha = 0.85f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SteelBorder.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = AshGrey,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall,
                color = accent,
                maxLines = 1
            )
            if (sublabel != null) {
                Text(
                    text = sublabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = ChromeSilver,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(NeonCrimson)
            )
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite
            )
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonCrimson
                )
            }
        }
    }
}

@Composable
fun ProofImagePreview(
    imageData: String,
    fallbackDrawable: Int = R.drawable.img_clip_cover_1797390039945,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val decoded = rememberDecodedBase64Bitmap(imageData)
    when {
        decoded != null -> {
            Image(
                bitmap = decoded,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
        imageData.startsWith("http") -> {
            AsyncImage(
                model = imageData,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
        else -> {
            Image(
                painter = painterResource(id = fallbackDrawable),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
    }
}

@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(DeepCrimsonContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = NeonCrimson,
                    modifier = Modifier.size(26.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = ChromeSilver
            )
            if (actionText != null && onAction != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson)
                ) {
                    Text(actionText, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun LoadingPanel(label: String = "Syncing esports data...", modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(color = NeonCrimson, strokeWidth = 3.dp)
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = ChromeSilver
            )
        }
    }
}

@Composable
fun ErrorRetryPanel(message: String, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier.fillMaxWidth(), accentBorder = true) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.ErrorOutline,
                contentDescription = "Error",
                tint = DangerRed,
                modifier = Modifier.size(28.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "CONNECTION / SYNC NOTICE",
                    style = MaterialTheme.typography.labelLarge,
                    color = DangerRed
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ChromeSilver
                )
            }
        }
    }
}
