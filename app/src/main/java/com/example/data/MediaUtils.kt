package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream
import kotlin.math.max

object MediaUtils {

    private const val DATA_URI_PREFIX = "data:image/jpeg;base64,"
    private const val MAX_BASE64_LENGTH = 110_000

    fun encodeUriToBase64Thumbnail(context: Context, uri: Uri, maxDimension: Int = 420): String? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            val srcWidth = bounds.outWidth
            val srcHeight = bounds.outHeight
            if (srcWidth <= 0 || srcHeight <= 0) return null

            var sampleSize = 1
            val largest = max(srcWidth, srcHeight)
            while (largest / sampleSize > maxDimension * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val scale = maxDimension.toFloat() / max(decoded.width, decoded.height).toFloat()
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    decoded,
                    max(1, (decoded.width * scale).toInt()),
                    max(1, (decoded.height * scale).toInt()),
                    true
                )
            } else {
                decoded
            }

            var quality = 78
            var encoded: String
            do {
                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                encoded = DATA_URI_PREFIX + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                quality -= 12
            } while (encoded.length > MAX_BASE64_LENGTH && quality >= 24)

            if (scaled != decoded) decoded.recycle()
            if (encoded.length <= 135_000) encoded else null
        } catch (_: Exception) {
            null
        }
    }

    fun decodeBase64Bitmap(data: String): ImageBitmap? {
        if (!data.startsWith("data:image/")) return null
        val commaIndex = data.indexOf(',')
        if (commaIndex == -1 || commaIndex >= data.lastIndex) return null
        return try {
            val bytes = Base64.decode(data.substring(commaIndex + 1), Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    fun buildShareablePortfolioText(
        profile: PlayerProfile,
        certificate: EsportsCertificate?,
        publicClipsCount: Int
    ): String {
        val uidLine = if (profile.uidVisible && profile.freeFireUid.isNotBlank()) {
            "Free Fire MAX UID: ${profile.freeFireUid}\n"
        } else {
            ""
        }
        val certLine = if (certificate != null && !certificate.revoked) {
            "Esports Journey Certificate: ${certificate.certificateCode} (Completed ${certificate.completionDateLabel})\n"
        } else {
            "30-Day Esports Journey: ${profile.verifiedDaysCount}/30 Verified Days (${profile.journeyStatus.replace("_", " ")})\n"
        }
        return buildString {
            appendLine("=== GAMER DNA — ESPORTS PLAYER PORTFOLIO ===")
            appendLine("Player: ${profile.playerName}${if (profile.verifiedPlayer) " [VERIFIED]" else ""}")
            if (uidLine.isNotEmpty()) append(uidLine)
            appendLine("Rank Tier: ${JourneyCurriculum.formatRankDisplay(profile.performanceRank)} | DNA Score: ${profile.performanceScore}")
            appendLine("Level ${profile.level} (${profile.totalXp} Verified XP)")
            appendLine("Verified Stats: K/D ${String.format("%.2f", profile.kdRatio)} | Elims ${profile.totalEliminations} | Best Match ${profile.highestSingleMatchElims} | Matches ${profile.totalMatches} | Wins ${profile.totalWins} (${String.format("%.1f", profile.winRate)}%)")
            append(certLine)
            appendLine("Public Highlight Clips: $publicClipsCount")
            if (profile.badges.isNotEmpty()) {
                appendLine("Verified Badges: ${profile.badges.joinToString(", ")}")
            }
            if (profile.bio.isNotBlank()) {
                appendLine("Intro: ${profile.bio}")
            }
            append("Note: Verified by GAMER DNA administrators based on player-submitted evidence.")
        }
    }

    fun shareText(context: Context, subject: String, body: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        context.startActivity(Intent.createChooser(intent, subject))
    }
}

@Composable
fun rememberDecodedBase64Bitmap(data: String): ImageBitmap? {
    return remember(data) { MediaUtils.decodeBase64Bitmap(data) }
}
