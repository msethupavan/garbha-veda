package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.CalmSoundCue
import com.example.data.model.CareReminder
import com.example.data.model.DailyHealthLog
import com.example.data.model.DoctorAppointment
import com.example.data.model.KickSession
import com.example.data.model.KickStrength
import com.example.data.model.MaternalMood
import com.example.data.model.MilestoneCategory
import com.example.data.model.MilestoneNote
import com.example.data.model.ParentRole
import com.example.data.model.PartnerCareTask
import com.example.data.model.PartnerInvite
import com.example.data.model.PartnerTaskCategory
import com.example.data.model.PregnancyJourney
import com.example.data.model.PrenatalTablet
import com.example.data.model.ReminderCategory
import com.example.data.model.TabletMealTiming
import com.example.data.model.TaskAssignee
import com.example.data.model.UserProfile
import com.example.data.model.todayDateKey
import com.example.i18n.MAX_PARENT_NAME
import com.google.firebase.Firebase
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
import java.security.SecureRandom

class GarbhaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    private fun generateInviteCode(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val random = SecureRandom()
        return buildString(6) {
            repeat(6) { append(alphabet[random.nextInt(alphabet.length)]) }
        }
    }

    // --- REALTIME STREAMS ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    fun observeJourney(journeyId: String, currentUserId: String): Flow<PregnancyJourney?> = flow {
        val path = "journeys/$journeyId"
        emitAll(
            db.collection("journeys").document(journeyId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(PregnancyJourney::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, path, currentUserId)
                    throw error
                }
        )
    }

    fun observeHealthLogs(journeyId: String, currentUserId: String): Flow<List<DailyHealthLog>> = flow {
        val path = "journeys/$journeyId/health_logs"
        emitAll(
            db.collection("journeys").document(journeyId).collection("health_logs")
                .whereArrayContains("memberUids", currentUserId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DailyHealthLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.dateKey }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    fun observeReminders(journeyId: String, currentUserId: String): Flow<List<CareReminder>> = flow {
        val path = "journeys/$journeyId/reminders"
        emitAll(
            db.collection("journeys").document(journeyId).collection("reminders")
                .whereArrayContains("memberUids", currentUserId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CareReminder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<CareReminder> { it.hourOfDay }.thenBy { it.minuteOfHour })
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    fun observeAppointments(journeyId: String, currentUserId: String): Flow<List<DoctorAppointment>> = flow {
        val path = "journeys/$journeyId/appointments"
        emitAll(
            db.collection("journeys").document(journeyId).collection("appointments")
                .whereArrayContains("memberUids", currentUserId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DoctorAppointment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<DoctorAppointment> { it.completed }.thenBy { it.epochMillis })
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    fun observeMilestones(journeyId: String, currentUserId: String): Flow<List<MilestoneNote>> = flow {
        val path = "journeys/$journeyId/milestones"
        emitAll(
            db.collection("journeys").document(journeyId).collection("milestones")
                .whereArrayContains("memberUids", currentUserId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MilestoneNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    fun observeTablets(journeyId: String, currentUserId: String): Flow<List<PrenatalTablet>> = flow {
        val path = "journeys/$journeyId/tablets"
        emitAll(
            db.collection("journeys").document(journeyId).collection("tablets")
                .whereArrayContains("memberUids", currentUserId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PrenatalTablet::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<PrenatalTablet> { it.hourOfDay }.thenBy { it.minuteOfHour }.thenBy { it.name })
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    fun observePartnerTasks(journeyId: String, currentUserId: String): Flow<List<PartnerCareTask>> = flow {
        val path = "journeys/$journeyId/partner_tasks"
        emitAll(
            db.collection("journeys").document(journeyId).collection("partner_tasks")
                .whereArrayContains("memberUids", currentUserId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PartnerCareTask::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<PartnerCareTask> { it.completed }.thenBy { it.category }.thenBy { it.title })
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    fun observeKickSessions(journeyId: String, currentUserId: String): Flow<List<KickSession>> = flow {
        val path = "journeys/$journeyId/kick_sessions"
        emitAll(
            db.collection("journeys").document(journeyId).collection("kick_sessions")
                .whereArrayContains("memberUids", currentUserId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(KickSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.startedAtMillis }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    // --- ONBOARDING: CREATE OR JOIN SHARED JOURNEY ---

    suspend fun createJourneyAndProfile(
        displayName: String,
        role: ParentRole,
        babyNickname: String,
        dueDateEpochDay: Long
    ): Result<String> {
        var currentPath = "journeys"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(50).ifBlank { role.sanskritTitle }
            val cleanNick = babyNickname.trim().take(40).ifBlank { "Little Lotus" }
            val clampedDueDay = dueDateEpochDay.coerceIn(18000L, 32000L)

            val journeyRef = db.collection("journeys").document()
            val journeyId = journeyRef.id
            val inviteCode = generateInviteCode()

            currentPath = journeyRef.path
            val journeyPayload = mapOf(
                "creatorUid" to uid,
                "memberUids" to listOf(uid),
                "motherName" to if (role == ParentRole.MOTHER) cleanName else "",
                "fatherName" to if (role == ParentRole.FATHER) cleanName else "",
                "babyNickname" to cleanNick,
                "dueDateEpochDay" to clampedDueDay,
                "inviteCode" to inviteCode,
                "latestBlessing" to "Welcome to your peaceful Garbha Sanskar sanctuary together.",
                "latestBlessingFrom" to cleanName,
                "triviaScore" to 0L,
                "completedStoriesCount" to 0L,
                "screenFreeMinutesTotal" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            journeyRef.set(journeyPayload).await()

            currentPath = "invites/$inviteCode"
            val invitePayload = mapOf(
                "journeyId" to journeyId,
                "creatorUid" to uid,
                "creatorName" to cleanName,
                "creatorRole" to role.name,
                "claimed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("invites").document(inviteCode).set(invitePayload).await()

            currentPath = "users/$uid"
            val userRef = db.collection("users").document(uid)
            val existingUser = userRef.get().await()
            if (existingUser.exists()) {
                userRef.update(
                    mapOf(
                        "displayName" to cleanName,
                        "role" to role.name,
                        "journeyId" to journeyId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                userRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to cleanName,
                        "role" to role.name,
                        "journeyId" to journeyId,
                        "calmSoundEnabled" to true,
                        "warmHapticsEnabled" to true,
                        "dailyScreenFreeGoalMins" to 45L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Seed starter daily care reminders, prenatal tablets, joint tasks & shared milestones
            seedStarterReminders(journeyId, listOf(uid), uid)
            seedStarterTablets(journeyId, listOf(uid), uid)
            seedStarterPartnerTasks(journeyId, listOf(uid), uid)
            seedStarterMilestones(journeyId, listOf(uid), uid, cleanName, role)

            Result.success(journeyId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, currentPath)
            Result.failure(e)
        }
    }

    private suspend fun seedStarterReminders(
        journeyId: String,
        memberUids: List<String>,
        creatorUid: String
    ) {
        val starters = listOf(
            Triple("Morning warm water & soaked almonds", "07:30 AM", Pair(7L, 30L) to Pair(ReminderCategory.NUTRITION, CalmSoundCue.BREEZE)),
            Triple("Prenatal vitamins & folic acid", "09:00 AM", Pair(9L, 0L) to Pair(ReminderCategory.VITAMIN, CalmSoundCue.CHIMES)),
            Triple("15-min gentle walk & deep breath", "05:30 PM", Pair(17L, 30L) to Pair(ReminderCategory.MOVEMENT, CalmSoundCue.RIVER)),
            Triple("Evening Sanatana Dharma story & eyes rest", "08:30 PM", Pair(20L, 30L) to Pair(ReminderCategory.REST, CalmSoundCue.RAIN))
        )
        val batch = db.batch()
        val colRef = db.collection("journeys").document(journeyId).collection("reminders")
        for ((title, timeLabel, meta) in starters) {
            val (timePair, catSound) = meta
            val docRef = colRef.document()
            batch.set(
                docRef,
                mapOf(
                    "journeyId" to journeyId,
                    "memberUids" to memberUids,
                    "title" to title,
                    "timeLabel" to timeLabel,
                    "hourOfDay" to timePair.first,
                    "minuteOfHour" to timePair.second,
                    "category" to catSound.first.name,
                    "lastCompletedDate" to "",
                    "soundCue" to catSound.second.name,
                    "enabled" to true,
                    "createdByUid" to creatorUid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
    }

    private suspend fun seedStarterTablets(
        journeyId: String,
        memberUids: List<String>,
        creatorUid: String
    ) {
        data class StarterTab(
            val name: String,
            val dosage: String,
            val timing: TabletMealTiming,
            val timeLabel: String,
            val hour: Long,
            val minute: Long,
            val notes: String,
            val cue: CalmSoundCue
        )
        val starters = listOf(
            StarterTab("Folic Acid 5mg", "1 tablet", TabletMealTiming.AFTER_MEAL, "08:30 AM", 8L, 30L, "", CalmSoundCue.CHIMES),
            StarterTab("Calcium + Vitamin D3", "1 tablet", TabletMealTiming.AFTER_MEAL, "02:00 PM", 14L, 0L, "", CalmSoundCue.BREEZE),
            StarterTab("Iron + Vitamin C", "1 tablet", TabletMealTiming.AFTER_MEAL, "09:00 PM", 21L, 0L, "", CalmSoundCue.RAIN)
        )
        val batch = db.batch()
        val colRef = db.collection("journeys").document(journeyId).collection("tablets")
        for (tab in starters) {
            val docRef = colRef.document()
            batch.set(
                docRef,
                mapOf(
                    "journeyId" to journeyId,
                    "memberUids" to memberUids,
                    "name" to tab.name,
                    "dosage" to tab.dosage,
                    "mealTiming" to tab.timing.name,
                    "timeLabel" to tab.timeLabel,
                    "hourOfDay" to tab.hour,
                    "minuteOfHour" to tab.minute,
                    "notes" to tab.notes,
                    "soundCue" to tab.cue.name,
                    "reminderEnabled" to true,
                    "lastTakenDate" to "",
                    "createdByUid" to creatorUid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
    }

    private suspend fun seedStarterPartnerTasks(
        journeyId: String,
        memberUids: List<String>,
        creatorUid: String
    ) {
        val starters = listOf(
            Triple("Bring warm saffron milk or soaked almonds", PartnerTaskCategory.DAILY_CARE, Pair("A gentle daily nourishment gesture", TaskAssignee.FATHER)),
            Triple("10-min gentle foot & lower-back massage", PartnerTaskCategory.DAILY_CARE, Pair("Helps relieve swelling and invite deep sleep", TaskAssignee.FATHER)),
            Triple("Unplugged 15-min evening walk together", PartnerTaskCategory.DAILY_CARE, Pair("Leave phones aside and talk to baby", TaskAssignee.BOTH)),
            Triple("Keep scan file, reports & ID ready for OB visit", PartnerTaskCategory.DOCTOR_PREP, Pair("One calm folder for every checkup", TaskAssignee.BOTH)),
            Triple("Pack soft cotton gowns & slip-on slippers", PartnerTaskCategory.HOSPITAL_BAG, Pair("Ready in advance for stress-free arrival", TaskAssignee.BOTH)),
            Triple("Pack baby swaddles, caps & soft mittens", PartnerTaskCategory.HOSPITAL_BAG, Pair("Pre-washed in gentle baby detergent", TaskAssignee.BOTH)),
            Triple("Whisper a loving blessing to baby tonight", PartnerTaskCategory.SURPRISE, Pair("Baby recognizes your soothing voice", TaskAssignee.FATHER))
        )
        val batch = db.batch()
        val colRef = db.collection("journeys").document(journeyId).collection("partner_tasks")
        for ((title, category, detail) in starters) {
            val (note, assignee) = detail
            val docRef = colRef.document()
            batch.set(
                docRef,
                mapOf(
                    "journeyId" to journeyId,
                    "memberUids" to memberUids,
                    "title" to title,
                    "category" to category.name,
                    "note" to note,
                    "completed" to false,
                    "assignee" to assignee.name,
                    "completedByName" to "",
                    "completedByRole" to "",
                    "createdByUid" to creatorUid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
    }

    private suspend fun seedStarterMilestones(
        journeyId: String,
        memberUids: List<String>,
        creatorUid: String,
        creatorName: String,
        creatorRole: ParentRole
    ) {
        data class StarterMilestone(val title: String, val content: String, val week: Long, val category: MilestoneCategory)
        val starters = listOf(
            StarterMilestone("First Heartbeat & Early Ultrasound", "Listening to baby's first steady heartbeat together.", 8L, MilestoneCategory.SCAN),
            StarterMilestone("First Baby Kick Felt Together", "Sharing that magical moment when you both feel baby move.", 20L, MilestoneCategory.FIRST_KICK),
            StarterMilestone("20-Week Anomaly Scan & Growth Check", "Reviewing baby's growth and thanking our care team together.", 20L, MilestoneCategory.SCAN),
            StarterMilestone("Hospital Bag & Birth Plan Ready", "Both parents aligned on birth wishes, hospital route, and packed essentials.", 34L, MilestoneCategory.PARTNER)
        )
        val batch = db.batch()
        val colRef = db.collection("journeys").document(journeyId).collection("milestones")
        for (m in starters) {
            val docRef = colRef.document()
            batch.set(
                docRef,
                mapOf(
                    "journeyId" to journeyId,
                    "memberUids" to memberUids,
                    "title" to m.title,
                    "content" to m.content,
                    "pregnancyWeek" to m.week,
                    "category" to m.category.name,
                    "authorUid" to creatorUid,
                    "authorName" to creatorName,
                    "authorRole" to creatorRole.name,
                    "completed" to false,
                    "completedByName" to "",
                    "completedByRole" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
    }

    suspend fun joinJourneyByInviteCode(
        rawCode: String,
        displayName: String,
        role: ParentRole
    ): Result<String> {
        var currentPath = "invites"
        return try {
            val uid = requireUserId()
            val code = rawCode.trim().uppercase().filter { it.isLetterOrDigit() }
            require(code.length in 6..10) { "Please enter a valid 6-character partner code." }
            val cleanName = displayName.trim().take(50).ifBlank { role.sanskritTitle }

            currentPath = "invites/$code"
            val inviteSnap = db.collection("invites").document(code).get().await()
            if (!inviteSnap.exists()) {
                return Result.failure(IllegalArgumentException("No journey found for code $code."))
            }
            val invite = inviteSnap.toObject(PartnerInvite::class.java)
                ?: return Result.failure(IllegalArgumentException("Invalid invite record."))
            if (invite.claimed) {
                return Result.failure(IllegalStateException("This partner code has already been connected."))
            }
            if (invite.creatorUid == uid) {
                return Result.failure(IllegalStateException("You created this code — share it with your partner."))
            }

            val journeyId = invite.journeyId
            currentPath = "journeys/$journeyId"
            val journeyRef = db.collection("journeys").document(journeyId)
            val newMembers = listOf(invite.creatorUid, uid)
            val nameUpdateField = if (role == ParentRole.MOTHER) "motherName" else "fatherName"
            journeyRef.update(
                mapOf(
                    "memberUids" to newMembers,
                    nameUpdateField to cleanName,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            currentPath = "invites/$code"
            db.collection("invites").document(code).update(
                mapOf(
                    "claimed" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            currentPath = "users/$uid"
            val userRef = db.collection("users").document(uid)
            val existingUser = userRef.get().await()
            if (existingUser.exists()) {
                userRef.update(
                    mapOf(
                        "displayName" to cleanName,
                        "role" to role.name,
                        "journeyId" to journeyId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                userRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to cleanName,
                        "role" to role.name,
                        "journeyId" to journeyId,
                        "calmSoundEnabled" to true,
                        "warmHapticsEnabled" to true,
                        "dailyScreenFreeGoalMins" to 45L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(journeyId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, currentPath)
            Result.failure(e)
        }
    }

    /**
     * When the partner joins a journey, the creator's device propagates the 2-member UID list
     * to any existing subcollection docs that still only list the creator.
     */
    suspend fun syncSubcollectionMembers(journeyId: String, currentMembers: List<String>): Result<Unit> {
        var currentPath = "journeys/$journeyId"
        return try {
            val uid = requireUserId()
            if (currentMembers.size < 2 || uid !in currentMembers) return Result.success(Unit)
            val subcollections = listOf("health_logs", "reminders", "appointments", "milestones", "tablets", "partner_tasks", "kick_sessions")
            val batch = db.batch()
            var hasChanges = false
            for (sub in subcollections) {
                currentPath = "journeys/$journeyId/$sub"
                val docs = db.collection("journeys").document(journeyId).collection(sub)
                    .whereArrayContains("memberUids", uid)
                    .get()
                    .await()
                for (doc in docs.documents) {
                    val existingMembers = (doc.get("memberUids") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
                    if (existingMembers != currentMembers) {
                        batch.update(
                            doc.reference,
                            mapOf(
                                "memberUids" to currentMembers,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                        hasChanges = true
                    }
                }
            }
            if (hasChanges) {
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, currentPath)
            Result.failure(e)
        }
    }

    // --- USER SETTINGS & JOURNEY UPDATES ---

    suspend fun updateUserCalmPreferences(
        calmSoundEnabled: Boolean,
        warmHapticsEnabled: Boolean,
        dailyScreenFreeGoalMins: Long
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "calmSoundEnabled" to calmSoundEnabled,
                    "warmHapticsEnabled" to warmHapticsEnabled,
                    "dailyScreenFreeGoalMins" to dailyScreenFreeGoalMins.coerceIn(5L, 480L),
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

    suspend fun sendPartnerBlessing(journeyId: String, blessing: String, senderName: String): Result<Unit> {
        val path = "journeys/$journeyId"
        return try {
            requireUserId()
            val cleanBlessing = blessing.trim().take(200)
            require(cleanBlessing.isNotEmpty()) { "Blessing message cannot be empty." }
            db.collection("journeys").document(journeyId).update(
                mapOf(
                    "latestBlessing" to cleanBlessing,
                    "latestBlessingFrom" to senderName.trim().take(50),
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

    suspend fun incrementJourneyStats(
        journeyId: String,
        triviaPointsDelta: Long = 0L,
        storiesDelta: Long = 0L,
        screenFreeMinsDelta: Long = 0L
    ): Result<Unit> {
        val path = "journeys/$journeyId"
        return try {
            requireUserId()
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (triviaPointsDelta > 0L) updates["triviaScore"] = FieldValue.increment(triviaPointsDelta)
            if (storiesDelta > 0L) updates["completedStoriesCount"] = FieldValue.increment(storiesDelta)
            if (screenFreeMinsDelta > 0L) updates["screenFreeMinutesTotal"] = FieldValue.increment(screenFreeMinsDelta)
            db.collection("journeys").document(journeyId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateJourneyDetails(
        journeyId: String,
        babyNickname: String,
        dueDateEpochDay: Long
    ): Result<Unit> {
        val path = "journeys/$journeyId"
        return try {
            requireUserId()
            db.collection("journeys").document(journeyId).update(
                mapOf(
                    "babyNickname" to babyNickname.trim().take(40).ifBlank { "Little Lotus" },
                    "dueDateEpochDay" to dueDateEpochDay.coerceIn(18000L, 32000L),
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

    /** Blank brings back the usual name. */
    suspend fun updateParentNames(journeyId: String, motherCalled: String, fatherCalled: String): Result<Unit> {
        val path = "journeys/$journeyId"
        return try {
            requireUserId()
            db.collection("journeys").document(journeyId).update(
                mapOf(
                    "motherCalled" to motherCalled.trim().take(MAX_PARENT_NAME),
                    "fatherCalled" to fatherCalled.trim().take(MAX_PARENT_NAME),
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

    suspend fun markReadToBaby(journeyId: String, role: ParentRole, epochDay: Long): Result<Unit> {
        val path = "journeys/$journeyId"
        return try {
            requireUserId()
            val field = if (role == ParentRole.MOTHER) "motherReadEpochDay" else "fatherReadEpochDay"
            db.collection("journeys").document(journeyId).update(
                mapOf(field to epochDay, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- DAILY HEALTH LOG ---

    /** Leave [sleepHours] or [mood] null when she has not entered them; nothing is saved for them. */
    suspend fun upsertHealthLog(
        journeyId: String,
        memberUids: List<String>,
        existingLog: DailyHealthLog?,
        waterGlasses: Long,
        kickCount: Long,
        sleepHours: Double?,
        mood: MaternalMood?,
        vitaminsTaken: Boolean,
        screenFreeMinutes: Long,
        weightKg: Double? = existingLog?.weightKg,
        bloodPressure: String? = existingLog?.bloodPressure,
        takenTabletNames: List<String> = existingLog?.takenTabletNames ?: emptyList(),
        completedRoutineTitles: List<String> = existingLog?.completedRoutineTitles ?: emptyList(),
        dateKey: String = existingLog?.dateKey ?: todayDateKey()
    ): Result<Unit> {
        val path = "journeys/$journeyId/health_logs/$dateKey"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("journeys").document(journeyId)
                .collection("health_logs").document(dateKey)
            val safeWater = waterGlasses.coerceIn(0L, 25L)
            val safeKicks = kickCount.coerceIn(0L, 300L)
            val moodIsPlaceholder = mood == null && existingLog?.hasPlaceholderMood() == true
            val safeSleep = sleepHours?.let { DailyHealthLog.sleepToStore(it, moodIsPlaceholder) }
            val safeScreenFree = screenFreeMinutes.coerceIn(0L, 1440L)
            val safeWeight = weightKg?.coerceIn(25.0, 250.0)
            val safeBp = bloodPressure?.trim()?.take(20)?.takeIf { it.isNotEmpty() }
            val safeTablets = takenTabletNames.map { it.trim().take(80) }.filter { it.isNotEmpty() }.distinct().take(30)
            val safeRoutines = completedRoutineTitles.map { it.trim().take(80) }.filter { it.isNotEmpty() }.distinct().take(30)

            if (existingLog != null && existingLog.id.isNotBlank()) {
                val updates = mutableMapOf<String, Any?>(
                    "waterGlasses" to safeWater,
                    "kickCount" to safeKicks,
                    "sleepHours" to safeSleep,
                    "mood" to mood?.name,
                    "vitaminsTaken" to vitaminsTaken,
                    "screenFreeMinutes" to safeScreenFree,
                    "weightKg" to safeWeight,
                    "bloodPressure" to safeBp,
                    "takenTabletNames" to safeTablets,
                    "completedRoutineTitles" to safeRoutines,
                    "updatedByUid" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updates as Map<String, Any>).await()
            } else {
                val payload = mutableMapOf<String, Any?>(
                    "journeyId" to journeyId,
                    "memberUids" to memberUids,
                    "dateKey" to dateKey,
                    "waterGlasses" to safeWater,
                    "kickCount" to safeKicks,
                    "sleepHours" to safeSleep,
                    "mood" to mood?.name,
                    "vitaminsTaken" to vitaminsTaken,
                    "screenFreeMinutes" to safeScreenFree,
                    "weightKg" to safeWeight,
                    "bloodPressure" to safeBp,
                    "takenTabletNames" to safeTablets,
                    "completedRoutineTitles" to safeRoutines,
                    "updatedByUid" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                try {
                    docRef.set(payload as Map<String, Any>).await()
                } catch (e: FirebaseFirestoreException) {
                    val complete = safeSleep != null && mood != null
                    if (complete || e.code != FirebaseFirestoreException.Code.PERMISSION_DENIED) throw e
                    // Rules from before December 2026 refuse a day without sleep and mood. Without
                    // this, water, kicks and tablets could not be saved until new rules are live.
                    val placeholders = mapOf(
                        "sleepHours" to DailyHealthLog.sleepToStore(safeSleep ?: 0.0, moodIsPlaceholder = mood == null),
                        "mood" to (mood ?: MaternalMood.SERENE).name
                    )
                    docRef.set(payload + placeholders).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- DAILY CARE REMINDERS ---

    suspend fun addCareReminder(
        journeyId: String,
        memberUids: List<String>,
        title: String,
        timeLabel: String,
        hourOfDay: Int,
        minuteOfHour: Int,
        category: ReminderCategory,
        soundCue: CalmSoundCue
    ): Result<String> {
        var path = "journeys/$journeyId/reminders"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(80)
            require(cleanTitle.isNotEmpty()) { "Reminder title cannot be empty." }
            val docRef = db.collection("journeys").document(journeyId).collection("reminders").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "journeyId" to journeyId,
                    "memberUids" to memberUids,
                    "title" to cleanTitle,
                    "timeLabel" to timeLabel.trim().take(20),
                    "hourOfDay" to hourOfDay.coerceIn(0, 23).toLong(),
                    "minuteOfHour" to minuteOfHour.coerceIn(0, 59).toLong(),
                    "category" to category.name,
                    "lastCompletedDate" to "",
                    "soundCue" to soundCue.name,
                    "enabled" to true,
                    "createdByUid" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleReminderCompletedToday(
        journeyId: String,
        reminderId: String,
        currentlyCompleted: Boolean,
        completedByName: String = "",
        completedByRole: String = ""
    ): Result<Unit> {
        val path = "journeys/$journeyId/reminders/$reminderId"
        return try {
            requireUserId()
            require(reminderId.isNotBlank())
            val newDate = if (currentlyCompleted) "" else todayDateKey()
            val safeName = if (currentlyCompleted) "" else completedByName.trim().take(50)
            val safeRole = if (currentlyCompleted) "" else completedByRole.takeIf { it == "MOTHER" || it == "FATHER" }.orEmpty()
            db.collection("journeys").document(journeyId)
                .collection("reminders").document(reminderId)
                .update(
                    mapOf(
                        "lastCompletedDate" to newDate,
                        "completedByName" to safeName,
                        "completedByRole" to safeRole,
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

    suspend fun toggleReminderEnabled(
        journeyId: String,
        reminderId: String,
        enabled: Boolean
    ): Result<Unit> {
        val path = "journeys/$journeyId/reminders/$reminderId"
        return try {
            requireUserId()
            require(reminderId.isNotBlank())
            db.collection("journeys").document(journeyId)
                .collection("reminders").document(reminderId)
                .update(
                    mapOf(
                        "enabled" to enabled,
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

    suspend fun deleteCareReminder(journeyId: String, reminderId: String): Result<Unit> {
        val path = "journeys/$journeyId/reminders/$reminderId"
        return try {
            requireUserId()
            db.collection("journeys").document(journeyId)
                .collection("reminders").document(reminderId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- DOCTOR APPOINTMENTS ---

    suspend fun addDoctorAppointment(
        journeyId: String,
        memberUids: List<String>,
        title: String,
        doctorName: String,
        clinicLocation: String,
        dateText: String,
        timeText: String,
        epochMillis: Long,
        notes: String
    ): Result<String> {
        var path = "journeys/$journeyId/appointments"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(100)
            require(cleanTitle.isNotEmpty()) { "Appointment title cannot be empty." }
            val docRef = db.collection("journeys").document(journeyId).collection("appointments").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "journeyId" to journeyId,
                    "memberUids" to memberUids,
                    "title" to cleanTitle,
                    "doctorName" to doctorName.trim().take(80),
                    "clinicLocation" to clinicLocation.trim().take(120),
                    "dateText" to dateText.trim().take(30).ifBlank { "Upcoming" },
                    "timeText" to timeText.trim().take(20).ifBlank { "10:00 AM" },
                    "epochMillis" to epochMillis.coerceAtLeast(0L),
                    "notes" to notes.trim().take(500),
                    "completed" to false,
                    "createdByUid" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleAppointmentCompleted(
        journeyId: String,
        appointmentId: String,
        completed: Boolean
    ): Result<Unit> {
        val path = "journeys/$journeyId/appointments/$appointmentId"
        return try {
            requireUserId()
            db.collection("journeys").document(journeyId)
                .collection("appointments").document(appointmentId)
                .update(
                    mapOf(
                        "completed" to completed,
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

    suspend fun deleteDoctorAppointment(journeyId: String, appointmentId: String): Result<Unit> {
        val path = "journeys/$journeyId/appointments/$appointmentId"
        return try {
            requireUserId()
            db.collection("journeys").document(journeyId)
                .collection("appointments").document(appointmentId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- MILESTONE NOTES ---

    suspend fun addMilestoneNote(
        journeyId: String,
        memberUids: List<String>,
        title: String,
        content: String,
        pregnancyWeek: Int,
        category: MilestoneCategory,
        authorName: String,
        authorRole: ParentRole
    ): Result<String> {
        var path = "journeys/$journeyId/milestones"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(100)
            val cleanContent = content.trim().take(1500)
            require(cleanTitle.isNotEmpty() && cleanContent.isNotEmpty()) { "Title and memory note are required." }
            val docRef = db.collection("journeys").document(journeyId).collection("milestones").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "journeyId" to journeyId,
                    "memberUids" to memberUids,
                    "title" to cleanTitle,
                    "content" to cleanContent,
                    "pregnancyWeek" to pregnancyWeek.coerceIn(1, 42).toLong(),
                    "category" to category.name,
                    "authorUid" to uid,
                    "authorName" to authorName.trim().take(50).ifBlank { authorRole.sanskritTitle },
                    "authorRole" to authorRole.name,
                    "completed" to false,
                    "completedByName" to "",
                    "completedByRole" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMilestoneNote(
        journeyId: String,
        milestoneId: String,
        title: String,
        content: String,
        pregnancyWeek: Int,
        category: MilestoneCategory
    ): Result<Unit> {
        val path = "journeys/$journeyId/milestones/$milestoneId"
        return try {
            requireUserId()
            require(milestoneId.isNotBlank())
            val cleanTitle = title.trim().take(100)
            val cleanContent = content.trim().take(1500)
            require(cleanTitle.isNotEmpty() && cleanContent.isNotEmpty()) { "Title and memory note are required." }
            db.collection("journeys").document(journeyId)
                .collection("milestones").document(milestoneId)
                .update(
                    mapOf(
                        "title" to cleanTitle,
                        "content" to cleanContent,
                        "pregnancyWeek" to pregnancyWeek.coerceIn(1, 42).toLong(),
                        "category" to category.name,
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

    suspend fun toggleMilestoneCompleted(
        journeyId: String,
        milestoneId: String,
        completed: Boolean,
        completedByName: String,
        completedByRole: String
    ): Result<Unit> {
        val path = "journeys/$journeyId/milestones/$milestoneId"
        return try {
            requireUserId()
            require(milestoneId.isNotBlank())
            val safeName = if (completed) completedByName.trim().take(50) else ""
            val safeRole = if (completed) completedByRole.takeIf { it == "MOTHER" || it == "FATHER" }.orEmpty() else ""
            db.collection("journeys").document(journeyId)
                .collection("milestones").document(milestoneId)
                .update(
                    mapOf(
                        "completed" to completed,
                        "completedByName" to safeName,
                        "completedByRole" to safeRole,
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

    suspend fun deleteMilestoneNote(journeyId: String, milestoneId: String): Result<Unit> {
        val path = "journeys/$journeyId/milestones/$milestoneId"
        return try {
            requireUserId()
            db.collection("journeys").document(journeyId)
                .collection("milestones").document(milestoneId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- PRENATAL TABLETS & SUPPLEMENTS ---

    suspend fun addTablet(
        journeyId: String,
        memberUids: List<String>,
        name: String,
        dosage: String,
        mealTiming: TabletMealTiming,
        timeLabel: String,
        hourOfDay: Int,
        minuteOfHour: Int,
        notes: String,
        soundCue: CalmSoundCue
    ): Result<String> {
        var path = "journeys/$journeyId/tablets"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(80)
            require(cleanName.isNotEmpty()) { "Tablet name cannot be empty." }
            val cleanDosage = dosage.trim().take(40).ifBlank { "1 tablet" }
            val docRef = db.collection("journeys").document(journeyId).collection("tablets").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "journeyId" to journeyId,
                    "memberUids" to memberUids,
                    "name" to cleanName,
                    "dosage" to cleanDosage,
                    "mealTiming" to mealTiming.name,
                    "timeLabel" to timeLabel.trim().take(20),
                    "hourOfDay" to hourOfDay.coerceIn(0, 23).toLong(),
                    "minuteOfHour" to minuteOfHour.coerceIn(0, 59).toLong(),
                    "notes" to notes.trim().take(200),
                    "soundCue" to soundCue.name,
                    "reminderEnabled" to true,
                    "lastTakenDate" to "",
                    "createdByUid" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTablet(
        journeyId: String,
        tabletId: String,
        name: String,
        dosage: String,
        mealTiming: TabletMealTiming,
        timeLabel: String,
        hourOfDay: Int,
        minuteOfHour: Int,
        notes: String,
        soundCue: CalmSoundCue
    ): Result<Unit> {
        val path = "journeys/$journeyId/tablets/$tabletId"
        return try {
            requireUserId()
            val cleanName = name.trim().take(80)
            require(cleanName.isNotEmpty()) { "Tablet name cannot be empty." }
            val cleanDosage = dosage.trim().take(40).ifBlank { "1 tablet" }
            db.collection("journeys").document(journeyId)
                .collection("tablets").document(tabletId)
                .update(
                    mapOf(
                        "name" to cleanName,
                        "dosage" to cleanDosage,
                        "mealTiming" to mealTiming.name,
                        "timeLabel" to timeLabel.trim().take(20),
                        "hourOfDay" to hourOfDay.coerceIn(0, 23).toLong(),
                        "minuteOfHour" to minuteOfHour.coerceIn(0, 59).toLong(),
                        "notes" to notes.trim().take(200),
                        "soundCue" to soundCue.name,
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

    suspend fun toggleTabletTakenToday(
        journeyId: String,
        tabletId: String,
        currentlyTaken: Boolean
    ): Result<Unit> {
        val path = "journeys/$journeyId/tablets/$tabletId"
        return try {
            requireUserId()
            require(tabletId.isNotBlank())
            val nextDate = if (currentlyTaken) "" else todayDateKey()
            db.collection("journeys").document(journeyId)
                .collection("tablets").document(tabletId)
                .update(
                    mapOf(
                        "lastTakenDate" to nextDate,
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

    suspend fun toggleTabletReminderEnabled(
        journeyId: String,
        tabletId: String,
        enabled: Boolean
    ): Result<Unit> {
        val path = "journeys/$journeyId/tablets/$tabletId"
        return try {
            requireUserId()
            require(tabletId.isNotBlank())
            db.collection("journeys").document(journeyId)
                .collection("tablets").document(tabletId)
                .update(
                    mapOf(
                        "reminderEnabled" to enabled,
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

    suspend fun deleteTablet(journeyId: String, tabletId: String): Result<Unit> {
        val path = "journeys/$journeyId/tablets/$tabletId"
        return try {
            requireUserId()
            db.collection("journeys").document(journeyId)
                .collection("tablets").document(tabletId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- HUSBAND CARE & PREPARATION CHECKLIST ---

    suspend fun addPartnerTask(
        journeyId: String,
        memberUids: List<String>,
        title: String,
        category: PartnerTaskCategory,
        note: String,
        assignee: TaskAssignee = TaskAssignee.BOTH
    ): Result<String> {
        var path = "journeys/$journeyId/partner_tasks"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(100)
            require(cleanTitle.isNotEmpty()) { "Task title cannot be empty." }
            val docRef = db.collection("journeys").document(journeyId).collection("partner_tasks").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "journeyId" to journeyId,
                    "memberUids" to memberUids,
                    "title" to cleanTitle,
                    "category" to category.name,
                    "note" to note.trim().take(200),
                    "completed" to false,
                    "assignee" to assignee.name,
                    "completedByName" to "",
                    "completedByRole" to "",
                    "createdByUid" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun togglePartnerTaskCompleted(
        journeyId: String,
        taskId: String,
        completed: Boolean,
        completedByName: String = "",
        completedByRole: String = ""
    ): Result<Unit> {
        val path = "journeys/$journeyId/partner_tasks/$taskId"
        return try {
            requireUserId()
            val safeName = if (completed) completedByName.trim().take(50) else ""
            val safeRole = if (completed) completedByRole.takeIf { it == "MOTHER" || it == "FATHER" }.orEmpty() else ""
            db.collection("journeys").document(journeyId)
                .collection("partner_tasks").document(taskId)
                .update(
                    mapOf(
                        "completed" to completed,
                        "completedByName" to safeName,
                        "completedByRole" to safeRole,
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

    suspend fun deletePartnerTask(journeyId: String, taskId: String): Result<Unit> {
        val path = "journeys/$journeyId/partner_tasks/$taskId"
        return try {
            requireUserId()
            db.collection("journeys").document(journeyId)
                .collection("partner_tasks").document(taskId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- FETAL KICK COUNTER SESSIONS ---

    suspend fun saveKickSession(
        journeyId: String,
        memberUids: List<String>,
        dateKey: String,
        startedAtMillis: Long,
        endedAtMillis: Long,
        durationSeconds: Long,
        kickCount: Int,
        kickTimestampsMillis: List<Long>,
        strength: KickStrength,
        note: String,
        recordedByName: String
    ): Result<String> {
        var path = "journeys/$journeyId/kick_sessions"
        return try {
            val uid = requireUserId()
            val safeKickCount = kickCount.coerceIn(1, 200)
            val safeStart = startedAtMillis.coerceAtLeast(0L)
            val safeEnd = endedAtMillis.coerceAtLeast(safeStart)
            val safeDuration = durationSeconds.coerceIn(0L, 14400L)
            val safeTimestamps = kickTimestampsMillis.take(200)
            val docRef = db.collection("journeys").document(journeyId).collection("kick_sessions").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "journeyId" to journeyId,
                    "memberUids" to memberUids,
                    "dateKey" to dateKey.trim().take(10),
                    "startedAtMillis" to safeStart,
                    "endedAtMillis" to safeEnd,
                    "durationSeconds" to safeDuration,
                    "kickCount" to safeKickCount.toLong(),
                    "kickTimestampsMillis" to safeTimestamps,
                    "targetReached" to (safeKickCount >= 10),
                    "strength" to strength.name,
                    "note" to note.trim().take(200),
                    "recordedByUid" to uid,
                    "recordedByName" to recordedByName.trim().take(50),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteKickSession(journeyId: String, sessionId: String): Result<Unit> {
        val path = "journeys/$journeyId/kick_sessions/$sessionId"
        return try {
            requireUserId()
            db.collection("journeys").document(journeyId)
                .collection("kick_sessions").document(sessionId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
