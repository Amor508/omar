package com.example.data

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.Keep
import com.example.BuildConfig
import com.example.R
import com.example.util.BackupRestoreManager
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

enum class FirestoreOpType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

fun handleCloudFirestoreError(exception: Throwable, operationType: FirestoreOpType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = FirebaseAuth.getInstance().currentUser
    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

@Keep
@IgnoreExtraProperties
data class CloudBackupSnapshot(
    @DocumentId val id: String = "",
    val userId: String = "",
    val backupJson: String = "",
    val summary: String = "",
    val deviceName: String = "",
    val appVersion: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GroupKhatmahRoom(
    @DocumentId val id: String = "",
    val title: String = "",
    val joinCode: String = "",
    val creatorUid: String = "",
    val creatorName: String = "",
    val memberUids: List<String> = emptyList(),
    val juzAssignments: Map<String, String> = emptyMap(),
    val completedCount: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class ParsedJuzAssignment(
    val uid: String,
    val displayName: String,
    val isDone: Boolean
) {
    companion object {
        fun parse(raw: String?): ParsedJuzAssignment? {
            if (raw.isNullOrBlank()) return null
            val parts = raw.split("|")
            if (parts.size < 3) return null
            return ParsedJuzAssignment(
                uid = parts[0],
                displayName = parts[1],
                isDone = parts[2] == "DONE"
            )
        }

        fun encode(uid: String, displayName: String, done: Boolean): String {
            val safeName = displayName.replace("|", " ").trim().take(40).ifBlank { "مشارك" }
            return "$uid|$safeName|${if (done) "DONE" else "CLAIMED"}"
        }
    }
}

/**
 * Authenticated Firestore Repository for Personal Cloud Sync and Collaborative 30-Juz Group Khatmahs.
 * Always targets the named database from R.string.firestore_database_id.
 */
class CloudSyncAndKhatmahRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Google Sign-In required before accessing Cloud Sync.")
        }
        return uid
    }

    // ==================== PERSONAL CLOUD BACKUP ====================

    suspend fun getLatestCloudBackup(): Result<CloudBackupSnapshot?> {
        var docPath = "users/unauthenticated/cloudBackups/latest"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("cloudBackups").document("latest")
            docPath = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                Result.success(null)
            } else {
                val model = snap.toObject(CloudBackupSnapshot::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                Result.success(model)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleCloudFirestoreError(e, FirestoreOpType.GET, docPath)
            Result.failure(e)
        }
    }

    suspend fun uploadFullBackup(context: Context, isArabic: Boolean): Result<CloudBackupSnapshot> {
        var docPath = "users/unauthenticated/cloudBackups/latest"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("cloudBackups").document("latest")
            docPath = ref.path

            val backupJson = BackupRestoreManager.exportAppDataAsJson(context)
            require(backupJson.length in 2..890_000) { "Backup payload exceeds cloud limit" }
            val summary = BackupRestoreManager.getBackupSummary(context, isArabic).take(340)
            val deviceName = "${Build.MANUFACTURER} ${Build.MODEL}".trim().take(110).ifBlank { "Android Device" }
            val appVersion = BuildConfig.VERSION_NAME.take(36)

            val existingSnap = ref.get().await()
            if (existingSnap.exists()) {
                ref.update(
                    mapOf(
                        "backupJson" to backupJson,
                        "summary" to summary,
                        "deviceName" to deviceName,
                        "appVersion" to appVersion,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "backupJson" to backupJson,
                        "summary" to summary,
                        "deviceName" to deviceName,
                        "appVersion" to appVersion,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val saved = ref.get().await().toObject(
                CloudBackupSnapshot::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: CloudBackupSnapshot(
                id = "latest",
                userId = uid,
                backupJson = backupJson,
                summary = summary,
                deviceName = deviceName,
                appVersion = appVersion
            )
            Result.success(saved)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleCloudFirestoreError(e, FirestoreOpType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun restoreLatestBackup(context: Context): Result<Boolean> {
        val fetched = getLatestCloudBackup()
        return fetched.fold(
            onSuccess = { snap ->
                if (snap == null || snap.backupJson.isBlank()) {
                    Result.success(false)
                } else {
                    val applied = BackupRestoreManager.importAppDataFromJson(context, snap.backupJson)
                    Result.success(applied)
                }
            },
            onFailure = { Result.failure(it) }
        )
    }

    // ==================== COLLABORATIVE 30-JUZ GROUP KHATMAH ====================

    fun observeMyGroupKhatmahs(userId: String): Flow<List<GroupKhatmahRoom>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "groupKhatmahs"
        emitAll(
            db.collection(path)
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        try {
                            doc.toObject(GroupKhatmahRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        } catch (_: Exception) {
                            null
                        }
                    }.sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleCloudFirestoreError(ex, FirestoreOpType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createGroupKhatmah(title: String, creatorDisplayName: String): Result<GroupKhatmahRoom> {
        var docPath = "groupKhatmahs"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(115)
            require(cleanTitle.isNotEmpty()) { "Title cannot be empty" }
            val safeName = creatorDisplayName.trim().take(90).ifBlank { "مؤسس الختمة" }

            val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
            val joinCode = (1..6).map { chars.random() }.joinToString("")
            val docId = "KHATMAH_$joinCode"
            val ref = db.collection("groupKhatmahs").document(docId)
            docPath = ref.path

            val payload = mapOf(
                "title" to cleanTitle,
                "joinCode" to joinCode,
                "creatorUid" to uid,
                "creatorName" to safeName,
                "memberUids" to listOf(uid),
                "juzAssignments" to emptyMap<String, String>(),
                "completedCount" to 0,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(
                GroupKhatmahRoom(
                    id = docId,
                    title = cleanTitle,
                    joinCode = joinCode,
                    creatorUid = uid,
                    creatorName = safeName,
                    memberUids = listOf(uid),
                    juzAssignments = emptyMap(),
                    completedCount = 0
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleCloudFirestoreError(e, FirestoreOpType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinGroupKhatmahByCode(rawCode: String): Result<GroupKhatmahRoom?> {
        val code = rawCode.trim().uppercase().replace("KHATMAH_", "").replace(Regex("[^A-Z0-9]"), "")
        if (code.length !in 4..12) {
            return Result.failure(IllegalArgumentException("كود الختمة غير صالح"))
        }
        val docId = "KHATMAH_$code"
        val docPath = "groupKhatmahs/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("groupKhatmahs").document(docId)
            val snap = ref.get().await()
            if (!snap.exists()) {
                return Result.success(null)
            }
            val room = snap.toObject(GroupKhatmahRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.success(null)

            if (!room.memberUids.contains(uid)) {
                val updatedMembers = (room.memberUids + uid).distinct().take(50)
                ref.update(
                    mapOf(
                        "memberUids" to updatedMembers,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(room)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleCloudFirestoreError(e, FirestoreOpType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleJuzStatus(
        room: GroupKhatmahRoom,
        juzNumber: Int,
        displayName: String
    ): Result<Unit> {
        val docPath = "groupKhatmahs/${room.id}"
        return try {
            val uid = requireUserId()
            require(juzNumber in 1..30) { "Juz must be between 1 and 30" }
            val key = juzNumber.toString()
            val updatedMap = room.juzAssignments.toMutableMap()
            val current = ParsedJuzAssignment.parse(updatedMap[key])

            when {
                current == null -> {
                    updatedMap[key] = ParsedJuzAssignment.encode(uid, displayName, done = false)
                }
                current.uid == uid && !current.isDone -> {
                    updatedMap[key] = ParsedJuzAssignment.encode(uid, displayName, done = true)
                }
                current.uid == uid && current.isDone -> {
                    updatedMap.remove(key)
                }
                else -> {
                    return Result.failure(IllegalStateException("هذا الجزء محجوز لمشارك آخر (${current.displayName})"))
                }
            }

            val completedCount = updatedMap.values.count { ParsedJuzAssignment.parse(it)?.isDone == true }.coerceIn(0, 30)
            val updatedMembers = if (room.memberUids.contains(uid)) room.memberUids else (room.memberUids + uid).take(50)

            db.collection("groupKhatmahs").document(room.id).update(
                mapOf(
                    "memberUids" to updatedMembers,
                    "juzAssignments" to updatedMap,
                    "completedCount" to completedCount,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleCloudFirestoreError(e, FirestoreOpType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteGroupKhatmah(khatmahId: String): Result<Unit> {
        val docPath = "groupKhatmahs/$khatmahId"
        return try {
            requireUserId()
            db.collection("groupKhatmahs").document(khatmahId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleCloudFirestoreError(e, FirestoreOpType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
