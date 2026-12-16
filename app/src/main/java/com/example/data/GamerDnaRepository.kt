package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

class GamerDnaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        const val BOOTSTRAPPED_ADMIN_EMAIL = "sahilespofficial91@gmail.com"
    }

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    private fun sanitizeName(raw: String?): String {
        val cleaned = (raw ?: "").trim().take(30)
        return if (cleaned.length >= 2) cleaned else "FF Player"
    }

    private fun <T> Flow<T>.logAndRethrow(op: OperationType, path: String, expectedUid: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(exceptionToLog, op, path)
            }
            throw error
        }

    // --- Admin Role Check ---
    suspend fun checkIsAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (user.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified) {
            return true
        }
        val path = "admins/${user.uid}"
        return try {
            db.collection("admins").document(user.uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            false
        }
    }

    // --- Profile Bootstrap & Observation ---
    suspend fun ensurePlayerProfileExists(): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not authenticated"))
        val uid = user.uid
        val playerPath = "players/$uid"
        val privatePath = "users/$uid/private/account"
        return try {
            val playerRef = db.collection("players").document(uid)
            val existingSnap = playerRef.get().await()
            if (!existingSnap.exists()) {
                val defaultName = sanitizeName(user.displayName ?: user.email?.substringBefore("@"))
                val payload = mapOf(
                    "userId" to uid,
                    "playerName" to defaultName,
                    "freeFireUid" to "",
                    "bio" to "Free Fire MAX competitor training on GAMER DNA.",
                    "avatarData" to (user.photoUrl?.toString()?.take(500) ?: ""),
                    "bannerData" to "preset_crimson",
                    "profilePublic" to true,
                    "uidVisible" to true,
                    "totalEliminations" to 0L,
                    "totalMatches" to 0L,
                    "totalWins" to 0L,
                    "highestSingleMatchElims" to 0L,
                    "kdRatio" to 0.0,
                    "winRate" to 0.0,
                    "consistencyScore" to 0.0,
                    "weeklyImprovement" to 0.0,
                    "monthlyImprovement" to 0.0,
                    "performanceScore" to 0L,
                    "performanceRank" to "UNRANKED",
                    "level" to 1L,
                    "totalXp" to 0L,
                    "verifiedDaysCount" to 0L,
                    "verifiedPlayer" to false,
                    "eliteBadgeAwarded" to false,
                    "journeyStatus" to "NOT_STARTED",
                    "accountStatus" to "ACTIVE",
                    "badges" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                playerRef.set(payload).await()
            }

            // Isolated PII record under users/{uid}/private/account
            val privateRef = db.collection("users").document(uid).collection("private").document("account")
            val privateSnap = privateRef.get().await()
            if (!privateSnap.exists()) {
                privateRef.set(
                    mapOf(
                        "userId" to uid,
                        "email" to (user.email ?: "").take(120),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "$playerPath|$privatePath")
            Result.failure(e)
        }
    }

    fun observePlayerProfile(userId: String): Flow<PlayerProfile?> = flow {
        val currentUid = requireUserId()
        val path = "players/$userId"
        emitAll(
            db.collection("players").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(PlayerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logAndRethrow(OperationType.GET, path, currentUid)
        )
    }

    fun observePublicPlayers(): Flow<List<PlayerProfile>> = flow {
        val uid = requireUserId()
        val path = "players"
        emitAll(
            db.collection("players")
                .whereEqualTo("profilePublic", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PlayerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.accountStatus == "ACTIVE" }
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    suspend fun updateOwnProfile(
        playerName: String,
        freeFireUid: String,
        bio: String,
        avatarData: String,
        bannerData: String,
        profilePublic: Boolean,
        uidVisible: Boolean
    ): Result<Unit> {
        var docPath = "players/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val trimmedName = playerName.trim()
            require(trimmedName.length in 2..30) { "Player name must be 2 to 30 characters." }
            val trimmedUid = freeFireUid.trim()
            require(trimmedUid.length <= 20) { "Free Fire MAX UID must be 20 characters or fewer." }
            if (trimmedUid.isNotEmpty()) {
                require(trimmedUid.all { it.isDigit() }) { "Free Fire MAX UID should contain digits only." }
            }
            val trimmedBio = bio.trim()
            require(trimmedBio.length <= 240) { "Player bio must be 240 characters or fewer." }

            val docRef = db.collection("players").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "playerName" to trimmedName,
                    "freeFireUid" to trimmedUid,
                    "bio" to trimmedBio,
                    "avatarData" to avatarData.take(135_000),
                    "bannerData" to bannerData.take(135_000),
                    "profilePublic" to profilePublic,
                    "uidVisible" to uidVisible,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- 30-Day Journey Missions & Submissions ---
    fun observeActiveMissions(): Flow<List<JourneyMission>> = flow {
        val uid = requireUserId()
        val path = "missions"
        emitAll(
            db.collection("missions")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    val remote = snap.toObjects(JourneyMission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .associateBy { it.dayNumber }
                    JourneyCurriculum.defaultMissions.map { defaultMission ->
                        remote[defaultMission.dayNumber] ?: defaultMission
                    }.sortedBy { it.dayNumber }
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    fun observeMyMissionSubmissions(): Flow<List<MissionSubmission>> = flow {
        val uid = requireUserId()
        val path = "missionSubmissions"
        emitAll(
            db.collection("missionSubmissions")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MissionSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.dayNumber }
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    suspend fun submitMissionProof(
        playerName: String,
        mission: JourneyMission,
        proofSummary: String,
        screenshotData: String,
        videoLink: String,
        reportedKills: Long,
        reportedMatches: Long,
        reportedWins: Long,
        existingSubmission: MissionSubmission?
    ): Result<Unit> {
        var docPath = "missionSubmissions"
        return try {
            val uid = requireUserId()
            val trimmedSummary = proofSummary.trim()
            require(trimmedSummary.length in 5..500) { "Proof notes must be between 5 and 500 characters." }
            require(screenshotData.isNotBlank() || videoLink.trim().isNotBlank()) {
                "Attach a screenshot or enter a gameplay video link as evidence."
            }
            require(reportedKills in 0L..200L) { "Kills must be between 0 and 200." }
            require(reportedMatches in 0L..50L) { "Matches must be between 0 and 50." }
            require(reportedWins in 0L..reportedMatches) { "Wins cannot exceed matches played." }

            val docId = "${uid}_day_${mission.dayNumber}"
            val docRef = db.collection("missionSubmissions").document(docId)
            docPath = docRef.path

            if (existingSubmission != null && existingSubmission.status == "REJECTED") {
                docRef.update(
                    mapOf(
                        "proofSummary" to trimmedSummary,
                        "screenshotData" to screenshotData.take(135_000),
                        "videoLink" to videoLink.trim().take(500),
                        "reportedKills" to reportedKills,
                        "reportedMatches" to reportedMatches,
                        "reportedWins" to reportedWins,
                        "status" to "PENDING",
                        "reviewerNote" to "",
                        "reviewedBy" to "",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                require(existingSubmission == null) { "Mission day ${mission.dayNumber} is already submitted." }
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "playerName" to sanitizeName(playerName),
                        "dayNumber" to mission.dayNumber,
                        "missionTitle" to mission.title.take(120),
                        "xpReward" to mission.xpReward,
                        "proofSummary" to trimmedSummary,
                        "screenshotData" to screenshotData.take(135_000),
                        "videoLink" to videoLink.trim().take(500),
                        "reportedKills" to reportedKills,
                        "reportedMatches" to reportedMatches,
                        "reportedWins" to reportedWins,
                        "status" to "PENDING",
                        "reviewerNote" to "",
                        "reviewedBy" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- Performance Evidence Logs ---
    fun observeMyPerformanceLogs(): Flow<List<PerformanceLog>> = flow {
        val uid = requireUserId()
        val path = "performanceLogs"
        emitAll(
            db.collection("performanceLogs")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PerformanceLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    suspend fun submitPerformanceEvidence(
        playerName: String,
        matchMode: MatchModeOption,
        eliminations: Long,
        deaths: Long,
        wonMatch: Boolean,
        damageDealt: Long,
        placement: Long,
        screenshotData: String,
        notes: String
    ): Result<Unit> {
        var docPath = "performanceLogs"
        return try {
            val uid = requireUserId()
            require(eliminations in 0L..100L) { "Eliminations must be between 0 and 100." }
            require(deaths in 0L..50L) { "Deaths must be between 0 and 50." }
            require(damageDealt in 0L..50000L) { "Damage must be between 0 and 50,000." }
            require(placement in 1L..52L) { "Placement must be between 1 and 52." }
            require(screenshotData.isNotBlank() || notes.trim().length >= 5) {
                "Attach a scoreboard screenshot or provide match verification notes."
            }

            val docRef = db.collection("performanceLogs").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "playerName" to sanitizeName(playerName),
                    "matchMode" to matchMode.code,
                    "eliminations" to eliminations,
                    "deaths" to deaths,
                    "wonMatch" to wonMatch,
                    "damageDealt" to damageDealt,
                    "placement" to placement,
                    "screenshotData" to screenshotData.take(135_000),
                    "notes" to notes.trim().take(300),
                    "status" to "PENDING",
                    "reviewerNote" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // --- Gameplay Clips Gallery ---
    fun observePublicClips(): Flow<List<GameplayClip>> = flow {
        val uid = requireUserId()
        val path = "clips"
        emitAll(
            db.collection("clips")
                .whereEqualTo("clipPublic", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(GameplayClip::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    fun observeMyClips(): Flow<List<GameplayClip>> = flow {
        val uid = requireUserId()
        val path = "clips"
        emitAll(
            db.collection("clips")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(GameplayClip::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    suspend fun uploadClip(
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
        profileIsPublic: Boolean
    ): Result<Unit> {
        var docPath = "clips"
        return try {
            val uid = requireUserId()
            val trimmedTitle = title.trim()
            require(trimmedTitle.length in 2..80) { "Clip title must be 2 to 80 characters." }
            require(eliminations in 0L..100L) { "Eliminations must be between 0 and 100." }
            require(damageDealt in 0L..50000L) { "Damage must be between 0 and 50,000." }
            require(videoUrl.trim().isNotBlank() || thumbnailData.isNotBlank()) {
                "Attach a clip video/thumbnail or provide a highlight video link."
            }

            // Private profiles keep clips private automatically
            val effectivePublic = if (profileIsPublic) clipPublic else false
            val docRef = db.collection("clips").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "playerName" to sanitizeName(playerName),
                    "title" to trimmedTitle,
                    "description" to description.trim().take(400),
                    "clipType" to clipType.code,
                    "videoUrl" to videoUrl.trim().take(500),
                    "thumbnailData" to thumbnailData.take(135_000),
                    "eliminations" to eliminations,
                    "matchMode" to matchMode.trim().ifBlank { "BR Ranked" }.take(40),
                    "damageDealt" to damageDealt,
                    "clipPublic" to effectivePublic,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteClip(clipId: String): Result<Unit> {
        val path = "clips/$clipId"
        return try {
            requireUserId()
            require(clipId.isNotBlank()) { "Invalid clip ID." }
            db.collection("clips").document(clipId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Certificates ---
    fun observeCertificate(userId: String): Flow<EsportsCertificate?> = flow {
        val currentUid = requireUserId()
        val path = "certificates/$userId"
        emitAll(
            db.collection("certificates").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(EsportsCertificate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logAndRethrow(OperationType.GET, path, currentUid)
        )
    }

    // --- Admin Streams (subscribed ONLY when isAdmin == true) ---
    fun observeAllPlayersAdmin(): Flow<List<PlayerProfile>> = flow {
        val uid = requireUserId()
        val path = "players"
        emitAll(
            db.collection("players")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PlayerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.performanceScore }
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    fun observeAllMissionSubmissionsAdmin(): Flow<List<MissionSubmission>> = flow {
        val uid = requireUserId()
        val path = "missionSubmissions"
        emitAll(
            db.collection("missionSubmissions")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MissionSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    fun observeAllPerformanceLogsAdmin(): Flow<List<PerformanceLog>> = flow {
        val uid = requireUserId()
        val path = "performanceLogs"
        emitAll(
            db.collection("performanceLogs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PerformanceLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    fun observeAllClipsAdmin(): Flow<List<GameplayClip>> = flow {
        val uid = requireUserId()
        val path = "clips"
        emitAll(
            db.collection("clips")
                .snapshots()
                .map { snap ->
                    snap.toObjects(GameplayClip::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    fun observeAllCertificatesAdmin(): Flow<List<EsportsCertificate>> = flow {
        val uid = requireUserId()
        val path = "certificates"
        emitAll(
            db.collection("certificates")
                .snapshots()
                .map { snap ->
                    snap.toObjects(EsportsCertificate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    // --- Admin Actions ---
    suspend fun reviewMissionSubmission(
        submission: MissionSubmission,
        approve: Boolean,
        reviewerNote: String
    ): Result<Unit> {
        val path = "missionSubmissions/${submission.id}"
        return try {
            val adminUid = requireUserId()
            val newStatus = if (approve) "APPROVED" else "REJECTED"
            db.collection("missionSubmissions").document(submission.id)
                .update(
                    mapOf(
                        "status" to newStatus,
                        "reviewerNote" to reviewerNote.trim().take(300),
                        "reviewedBy" to adminUid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

            recalculateAndPersistVerifiedPlayerStats(submission.userId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun reviewPerformanceLog(
        log: PerformanceLog,
        verify: Boolean,
        reviewerNote: String
    ): Result<Unit> {
        val path = "performanceLogs/${log.id}"
        return try {
            requireUserId()
            val newStatus = if (verify) "VERIFIED" else "REJECTED"
            db.collection("performanceLogs").document(log.id)
                .update(
                    mapOf(
                        "status" to newStatus,
                        "reviewerNote" to reviewerNote.trim().take(300),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

            recalculateAndPersistVerifiedPlayerStats(log.userId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun recalculateAndPersistVerifiedPlayerStats(targetUserId: String) {
        val playerDoc = db.collection("players").document(targetUserId).get().await()
        if (!playerDoc.exists()) return
        val existingPlayer = playerDoc.toObject(PlayerProfile::class.java) ?: return

        val approvedMissions = db.collection("missionSubmissions")
            .whereEqualTo("userId", targetUserId)
            .get().await()
            .toObjects(MissionSubmission::class.java)
            .filter { it.status == "APPROVED" }

        val verifiedLogs = db.collection("performanceLogs")
            .whereEqualTo("userId", targetUserId)
            .get().await()
            .toObjects(PerformanceLog::class.java)
            .filter { it.status == "VERIFIED" }
            .sortedBy { it.createdAt ?: Timestamp(0, 0) }

        val verifiedDays = min(30L, approvedMissions.map { it.dayNumber }.distinct().size.toLong())
        val missionXp = approvedMissions.sumOf { it.xpReward }
        val matchXp = verifiedLogs.size * 50L
        val totalXp = missionXp + matchXp
        val level = JourneyCurriculum.computeLevel(totalXp)

        val totalElims = verifiedLogs.sumOf { it.eliminations }
        val totalDeaths = verifiedLogs.sumOf { it.deaths }
        val totalMatches = verifiedLogs.size.toLong()
        val totalWins = verifiedLogs.count { it.wonMatch }.toLong()
        val highestSingleMatch = verifiedLogs.maxOfOrNull { it.eliminations } ?: 0L
        val kdRatio = if (totalMatches == 0L) 0.0 else JourneyCurriculum.roundTwoDecimals(
            totalElims.toDouble() / max(1L, totalDeaths).toDouble()
        )
        val winRate = if (totalMatches == 0L) 0.0 else JourneyCurriculum.roundTwoDecimals(
            (totalWins.toDouble() / totalMatches.toDouble()) * 100.0
        )

        // Consistency score based on top-5 / win consistency and elimination floor across verified matches
        val consistencyScore = if (verifiedLogs.isEmpty()) 0.0 else {
            val stableCount = verifiedLogs.count { it.placement <= 5L || it.wonMatch || it.eliminations >= 3L }
            JourneyCurriculum.roundTwoDecimals((stableCount.toDouble() / verifiedLogs.size.toDouble()) * 100.0)
        }

        // Weekly & monthly improvement comparing recent half vs earlier half of verified logs
        val weeklyImprovement = computeImprovementDelta(verifiedLogs.takeLast(8))
        val monthlyImprovement = computeImprovementDelta(verifiedLogs)

        val score = JourneyCurriculum.computePerformanceScore(
            kdRatio = kdRatio,
            totalEliminations = totalElims,
            highestSingleMatchElims = highestSingleMatch,
            winRate = winRate,
            consistencyScore = consistencyScore,
            verifiedDaysCount = verifiedDays
        )
        val rank = JourneyCurriculum.computePerformanceRank(score, totalMatches, verifiedDays)
        val journeyStatus = when {
            verifiedDays >= 30L -> "COMPLETED"
            verifiedDays > 0L -> "IN_PROGRESS"
            else -> "NOT_STARTED"
        }

        val updatedBadges = existingPlayer.badges.toMutableSet()
        if (verifiedLogs.isNotEmpty() || verifiedDays > 0L) updatedBadges.add("Verified Competitor")
        if (verifiedDays >= 5L) updatedBadges.add("Phase 1 Aim Specialist")
        if (verifiedDays >= 15L) updatedBadges.add("Halfway Tactician")
        if (verifiedDays >= 30L) updatedBadges.add("30-Day Esports Elite")
        if (highestSingleMatch >= 10L) updatedBadges.add("10+ Elim Dominator")
        if (kdRatio >= 4.0 && totalMatches >= 3L) updatedBadges.add("Lethal 4.0+ K/D")

        db.collection("players").document(targetUserId).update(
            mapOf(
                "totalEliminations" to totalElims,
                "totalMatches" to totalMatches,
                "totalWins" to totalWins,
                "highestSingleMatchElims" to highestSingleMatch,
                "kdRatio" to kdRatio,
                "winRate" to winRate,
                "consistencyScore" to consistencyScore,
                "weeklyImprovement" to weeklyImprovement,
                "monthlyImprovement" to monthlyImprovement,
                "performanceScore" to score,
                "performanceRank" to rank,
                "level" to level,
                "totalXp" to totalXp,
                "verifiedDaysCount" to verifiedDays,
                "verifiedPlayer" to (verifiedLogs.isNotEmpty() || verifiedDays > 0L),
                "eliteBadgeAwarded" to (verifiedDays >= 30L || existingPlayer.eliteBadgeAwarded),
                "journeyStatus" to journeyStatus,
                "badges" to updatedBadges.take(20),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    private fun computeImprovementDelta(logs: List<PerformanceLog>): Double {
        if (logs.size < 2) return 0.0
        val mid = logs.size / 2
        val earlierAvg = logs.subList(0, mid).map { it.eliminations.toDouble() }.average()
        val recentAvg = logs.subList(mid, logs.size).map { it.eliminations.toDouble() }.average()
        val baseline = max(1.0, earlierAvg)
        val delta = ((recentAvg - earlierAvg) / baseline) * 100.0
        return JourneyCurriculum.roundTwoDecimals(delta.coerceIn(-100.0, 500.0))
    }

    suspend fun adminToggleSuspendPlayer(player: PlayerProfile): Result<Unit> {
        val path = "players/${player.userId}"
        return try {
            requireUserId()
            val nextStatus = if (player.accountStatus == "SUSPENDED") "ACTIVE" else "SUSPENDED"
            db.collection("players").document(player.userId).update(
                mapOf(
                    "accountStatus" to nextStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAwardAchievementBadge(player: PlayerProfile, badgeName: String): Result<Unit> {
        val path = "players/${player.userId}"
        return try {
            requireUserId()
            val cleaned = badgeName.trim()
            require(cleaned.length in 2..60) { "Badge title must be 2 to 60 characters." }
            val updated = (player.badges + cleaned).distinct().take(20)
            db.collection("players").document(player.userId).update(
                mapOf(
                    "badges" to updated,
                    "verifiedPlayer" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminVerifyPlayerStatsDirectly(
        player: PlayerProfile,
        totalElims: Long,
        totalMatches: Long,
        totalWins: Long,
        highestElims: Long,
        kdRatio: Double,
        consistencyScore: Double,
        verifiedDays: Long
    ): Result<Unit> {
        val path = "players/${player.userId}"
        return try {
            requireUserId()
            require(totalWins <= totalMatches) { "Total wins cannot exceed total matches." }
            val winRate = if (totalMatches == 0L) 0.0 else JourneyCurriculum.roundTwoDecimals(
                (totalWins.toDouble() / totalMatches.toDouble()) * 100.0
            )
            val clampedDays = verifiedDays.coerceIn(0L, 30L)
            val clampedConsistency = consistencyScore.coerceIn(0.0, 100.0)
            val clampedKd = kdRatio.coerceIn(0.0, 200.0)
            val score = JourneyCurriculum.computePerformanceScore(
                kdRatio = clampedKd,
                totalEliminations = totalElims,
                highestSingleMatchElims = highestElims,
                winRate = winRate,
                consistencyScore = clampedConsistency,
                verifiedDaysCount = clampedDays
            )
            val rank = JourneyCurriculum.computePerformanceRank(score, totalMatches, clampedDays)
            val journeyStatus = when {
                clampedDays >= 30L -> "COMPLETED"
                clampedDays > 0L -> "IN_PROGRESS"
                else -> "NOT_STARTED"
            }
            val updatedBadges = player.badges.toMutableSet().apply {
                add("Verified Competitor")
                if (clampedDays >= 30L) add("30-Day Esports Elite")
            }

            db.collection("players").document(player.userId).update(
                mapOf(
                    "totalEliminations" to totalElims.coerceIn(0L, 1_000_000L),
                    "totalMatches" to totalMatches.coerceIn(0L, 1_000_000L),
                    "totalWins" to totalWins.coerceIn(0L, totalMatches),
                    "highestSingleMatchElims" to highestElims.coerceIn(0L, 100L),
                    "kdRatio" to JourneyCurriculum.roundTwoDecimals(clampedKd),
                    "winRate" to winRate,
                    "consistencyScore" to JourneyCurriculum.roundTwoDecimals(clampedConsistency),
                    "performanceScore" to score,
                    "performanceRank" to rank,
                    "verifiedDaysCount" to clampedDays,
                    "verifiedPlayer" to true,
                    "eliteBadgeAwarded" to (clampedDays >= 30L || player.eliteBadgeAwarded),
                    "journeyStatus" to journeyStatus,
                    "badges" to updatedBadges.take(20),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminIssueCertificate(player: PlayerProfile): Result<Unit> {
        val path = "certificates/${player.userId}"
        return try {
            val adminUid = requireUserId()
            require(player.verifiedDaysCount >= 30L) {
                "Certificates can only be issued after all 30 journey days are verified."
            }
            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)
            val dateLabel = dateFormat.format(Date())
            val code = "GDNA-${SimpleDateFormat("yyyy", Locale.US).format(Date())}-${player.userId.take(6).uppercase(Locale.US)}"

            db.collection("certificates").document(player.userId).set(
                mapOf(
                    "userId" to player.userId,
                    "playerName" to sanitizeName(player.playerName),
                    "freeFireUid" to player.freeFireUid.take(20),
                    "certificateCode" to code,
                    "completionDateLabel" to dateLabel,
                    "finalPerformanceScore" to player.performanceScore,
                    "finalKdRatio" to player.kdRatio,
                    "verifiedDays" to 30L,
                    "issuedBy" to adminUid,
                    "revoked" to false,
                    "certificatePublic" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val updatedBadges = (player.badges + "30-Day Esports Elite" + "Certified Athlete").distinct().take(20)
            db.collection("players").document(player.userId).update(
                mapOf(
                    "eliteBadgeAwarded" to true,
                    "journeyStatus" to "COMPLETED",
                    "badges" to updatedBadges,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminToggleRevokeCertificate(cert: EsportsCertificate): Result<Unit> {
        val path = "certificates/${cert.userId}"
        return try {
            requireUserId()
            db.collection("certificates").document(cert.userId).update(
                mapOf(
                    "revoked" to !cert.revoked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveMission(
        dayNumber: Long,
        phase: String,
        title: String,
        description: String,
        xpReward: Long
    ): Result<Unit> {
        val missionId = "day_${dayNumber.toString().padStart(2, '0')}"
        val path = "missions/$missionId"
        return try {
            requireUserId()
            require(dayNumber in 1L..30L) { "Day number must be 1 to 30." }
            require(title.trim().length in 2..120) { "Mission title must be 2 to 120 characters." }
            require(description.trim().length in 5..600) { "Mission description must be 5 to 600 characters." }
            require(xpReward in 10L..5000L) { "XP reward must be between 10 and 5000." }

            db.collection("missions").document(missionId).set(
                mapOf(
                    "dayNumber" to dayNumber,
                    "phase" to phase.trim().take(80),
                    "title" to title.trim().take(120),
                    "description" to description.trim().take(600),
                    "xpReward" to xpReward,
                    "active" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
