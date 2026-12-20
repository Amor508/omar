package com.example.data

import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.BuildConfig
import com.example.MainActivity
import com.example.R
import com.example.model.AdminBroadcastMessage
import com.example.model.AppTelemetryStats
import com.example.model.AppUpdateInfo
import com.example.model.DeviceInstallRecord
import com.example.util.FirestoreProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class AdminFirebaseRepository private constructor(private val appContext: Context) {

    private val firestore: FirebaseFirestore by lazy { FirestoreProvider.get(appContext) }
    private val prefs = appContext.getSharedPreferences("admin_control_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val TAG = "AdminFirebaseRepo"
        private const val PREF_DEVICE_ID = "pref_device_id"
        private const val PREF_ADMIN_PIN = "pref_admin_pin"
        private const val DEFAULT_PIN = "1990"
        private const val PREF_DISMISSED_MESSAGES = "pref_dismissed_messages"
        private const val PREF_NOTIFIED_BROADCASTS = "pref_notified_broadcasts"

        @Volatile
        private var INSTANCE: AdminFirebaseRepository? = null

        fun getInstance(context: Context): AdminFirebaseRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AdminFirebaseRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    /**
     * Gets or generates a unique persistent installation ID for this device.
     */
    fun getOrCreateDeviceId(): String {
        var id = prefs.getString(PREF_DEVICE_ID, null)
        if (id.isNullOrBlank()) {
            id = UUID.randomUUID().toString()
            prefs.edit().putString(PREF_DEVICE_ID, id).apply()
        }
        return id
    }

    /**
     * Verifies if entered PIN matches the Admin Secret PIN.
     */
    fun verifyPin(enteredPin: String): Boolean {
        val currentPin = prefs.getString(PREF_ADMIN_PIN, DEFAULT_PIN) ?: DEFAULT_PIN
        return enteredPin.trim() == currentPin.trim()
    }

    /**
     * Updates the secret PIN.
     */
    fun updatePin(newPin: String) {
        prefs.edit().putString(PREF_ADMIN_PIN, newPin.trim()).apply()
    }

    fun getAdminPin(): String {
        return prefs.getString(PREF_ADMIN_PIN, DEFAULT_PIN) ?: DEFAULT_PIN
    }

    /**
     * Check if a broadcast message has been dismissed by the local user.
     */
    fun isMessageDismissed(messageId: String): Boolean {
        val set = prefs.getStringSet(PREF_DISMISSED_MESSAGES, emptySet()) ?: emptySet()
        return set.contains(messageId)
    }

    /**
     * Mark a broadcast message as dismissed by the local user.
     */
    fun dismissMessage(messageId: String) {
        val set = prefs.getStringSet(PREF_DISMISSED_MESSAGES, emptySet())?.toMutableSet() ?: mutableSetOf()
        set.add(messageId)
        prefs.edit().putStringSet(PREF_DISMISSED_MESSAGES, set).apply()
    }

    fun isBroadcastNotified(messageId: String): Boolean {
        val set = prefs.getStringSet(PREF_NOTIFIED_BROADCASTS, emptySet()) ?: emptySet()
        return set.contains(messageId)
    }

    fun markBroadcastNotified(messageId: String) {
        val set = prefs.getStringSet(PREF_NOTIFIED_BROADCASTS, emptySet())?.toMutableSet() ?: mutableSetOf()
        set.add(messageId)
        prefs.edit().putStringSet(PREF_NOTIFIED_BROADCASTS, set).apply()
    }

    fun isCurrentDeviceEmulator(): Boolean {
        val model = Build.MODEL.lowercase()
        val brand = Build.BRAND.lowercase()
        val product = Build.PRODUCT.lowercase()
        val hardware = Build.HARDWARE.lowercase()
        val fingerprint = Build.FINGERPRINT.lowercase()
        return fingerprint.startsWith("generic")
                || fingerprint.startsWith("unknown")
                || model.contains("google_sdk")
                || model.contains("emulator")
                || model.contains("sdk_gphone")
                || model.contains("android sdk built for")
                || hardware.contains("goldfish")
                || hardware.contains("ranchu")
                || brand.startsWith("generic")
                || product.contains("sdk")
    }

    /**
     * Registers an app launch, increments telemetry stats in Firestore,
     * and logs the device installation.
     */
    suspend fun registerAppLaunch(cityName: String = "") {
        try {
            // Do not record emulator/test instances into production install stats
            if (isCurrentDeviceEmulator()) {
                Log.d(TAG, "Current device is an emulator/test build. Skipping install registration.")
                return
            }

            val deviceId = getOrCreateDeviceId()
            val isFirstLaunch = !prefs.getBoolean("has_registered_install", false)

            val statsDocRef = firestore.collection("app_telemetry").document("stats")
            val deviceDocRef = firestore.collection("app_telemetry_installs").document(deviceId)

            val now = System.currentTimeMillis()
            Log.d(TAG, "Registering app launch: deviceId=$deviceId, isFirstLaunch=$isFirstLaunch, city=$cityName")

            if (isFirstLaunch) {
                statsDocRef.set(
                    mapOf(
                        "totalInstalls" to FieldValue.increment(1),
                        "totalAppLaunches" to FieldValue.increment(1),
                        "activeUsersToday" to FieldValue.increment(1),
                        "lastUpdatedMillis" to now
                    ),
                    com.google.firebase.firestore.SetOptions.merge()
                ).await()
                prefs.edit().putBoolean("has_registered_install", true).apply()
            } else {
                statsDocRef.set(
                    mapOf(
                        "totalAppLaunches" to FieldValue.increment(1),
                        "lastUpdatedMillis" to now
                    ),
                    com.google.firebase.firestore.SetOptions.merge()
                ).await()
            }

            val deviceRecord = hashMapOf(
                "deviceId" to deviceId,
                "deviceModel" to "${Build.MANUFACTURER} ${Build.MODEL}",
                "androidVersion" to "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})",
                "appVersion" to "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                "cityName" to cityName,
                "lastActiveTimestamp" to now
            )
            if (isFirstLaunch) {
                deviceRecord["installTimestamp"] = now
            }

            deviceDocRef.set(deviceRecord, com.google.firebase.firestore.SetOptions.merge()).await()
            Log.i(TAG, "Successfully registered app telemetry for deviceId=$deviceId")
        } catch (e: Exception) {
            Log.e(TAG, "Error registering app launch telemetry: ${e.message}", e)
        }
    }

    /**
     * Observes real-time telemetry statistics from Firestore.
     */
    fun observeTelemetryStats(): Flow<AppTelemetryStats> = callbackFlow {
        val docRef = firestore.collection("app_telemetry").document("stats")
        val listener = docRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Listen to stats failed: ${error.message}", error)
                return@addSnapshotListener
            }
            if (snapshot != null && snapshot.exists()) {
                val installs = snapshot.getLong("totalInstalls") ?: 1L
                val launches = snapshot.getLong("totalAppLaunches") ?: 1L
                val active = snapshot.getLong("activeUsersToday") ?: 1L
                val updated = snapshot.getLong("lastUpdatedMillis") ?: System.currentTimeMillis()
                trySend(AppTelemetryStats(installs, launches, active, updated))
            } else {
                trySend(AppTelemetryStats(1L, 1L, 1L, System.currentTimeMillis()))
            }
        }
        awaitClose { listener.remove() }
    }

    /**
     * Observes recent device installations for the admin view.
     */
    fun observeRecentDevices(limit: Long = 20): Flow<List<DeviceInstallRecord>> = callbackFlow {
        val query = firestore.collection("app_telemetry_installs")
            .orderBy("lastActiveTimestamp", Query.Direction.DESCENDING)
            .limit(limit)

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Listen to devices failed: ${error.message}", error)
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                DeviceInstallRecord(
                    deviceId = doc.getString("deviceId") ?: doc.id,
                    deviceModel = doc.getString("deviceModel") ?: "Android Device",
                    androidVersion = doc.getString("androidVersion") ?: "Android",
                    appVersion = doc.getString("appVersion") ?: "1.0",
                    cityName = doc.getString("cityName") ?: "",
                    installTimestamp = doc.getLong("installTimestamp") ?: 0L,
                    lastActiveTimestamp = doc.getLong("lastActiveTimestamp") ?: 0L
                )
            } ?: emptyList()
            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    /**
     * Checks if a device model or android version belongs to Google test/emulator instances.
     */
    fun isGoogleOrEmulatorDevice(deviceModel: String, androidVersion: String = ""): Boolean {
        val model = deviceModel.lowercase()
        val ver = androidVersion.lowercase()
        return model.contains("google") ||
               model.contains("pixel") ||
               model.contains("sdk_gphone") ||
               model.contains("android sdk built for") ||
               model.contains("emulator") ||
               model.contains("generic") ||
               model.contains("goldfish") ||
               model.contains("ranchu") ||
               ver.contains("sdk")
    }

    /**
     * Deletes a single device installation record from Firestore and decrements total installs.
     */
    suspend fun deleteDeviceInstallRecord(deviceId: String): Result<Unit> {
        return try {
            Log.i(TAG, "Deleting device install record: $deviceId")
            firestore.collection("app_telemetry_installs").document(deviceId).delete().await()

            // Update stats
            val statsDocRef = firestore.collection("app_telemetry").document("stats")
            try {
                val statsSnap = statsDocRef.get().await()
                val currentInstalls = statsSnap.getLong("totalInstalls") ?: 1L
                val newInstalls = maxOf(0L, currentInstalls - 1)
                statsDocRef.set(
                    mapOf(
                        "totalInstalls" to newInstalls,
                        "lastUpdatedMillis" to System.currentTimeMillis()
                    ),
                    com.google.firebase.firestore.SetOptions.merge()
                ).await()
            } catch (e: Exception) {
                Log.w(TAG, "Failed to update stats after deleting single device: ${e.message}")
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting device install record: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Deletes all Google, Pixel, SDK, and Emulator device records from Firestore and updates stats.
     */
    suspend fun deleteGoogleAndEmulatorDevices(): Result<Int> {
        return try {
            Log.i(TAG, "Deleting all Google and emulator devices from app_telemetry_installs...")
            val snapshot = firestore.collection("app_telemetry_installs").get().await()
            val targetDocs = snapshot.documents.filter { doc ->
                val model = doc.getString("deviceModel") ?: ""
                val ver = doc.getString("androidVersion") ?: ""
                isGoogleOrEmulatorDevice(model, ver)
            }

            if (targetDocs.isEmpty()) {
                return Result.success(0)
            }

            // Chunk deletions to conform to Firestore batch limit (up to 500 ops)
            targetDocs.chunked(400).forEach { chunk ->
                val batch = firestore.batch()
                chunk.forEach { doc ->
                    batch.delete(doc.reference)
                }
                batch.commit().await()
            }

            val deletedCount = targetDocs.size
            // Adjust stats totalInstalls
            val statsDocRef = firestore.collection("app_telemetry").document("stats")
            try {
                val statsSnap = statsDocRef.get().await()
                val currentInstalls = statsSnap.getLong("totalInstalls") ?: 0L
                val newInstalls = maxOf(0L, currentInstalls - deletedCount)
                statsDocRef.set(
                    mapOf(
                        "totalInstalls" to newInstalls,
                        "lastUpdatedMillis" to System.currentTimeMillis()
                    ),
                    com.google.firebase.firestore.SetOptions.merge()
                ).await()
            } catch (e: Exception) {
                Log.w(TAG, "Failed to update stats after deleting devices: ${e.message}")
            }

            Log.i(TAG, "Successfully deleted $deletedCount Google/emulator devices")
            Result.success(deletedCount)
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting Google and emulator devices: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Observes active broadcast messages for regular users.
     */
    fun observeActiveBroadcastMessages(): Flow<List<AdminBroadcastMessage>> = callbackFlow {
        val query = firestore.collection("broadcast_messages")
            .whereEqualTo("isActive", true)

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Listen to active messages failed: ${error.message}", error)
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                mapDocToMessage(doc)
            }?.sortedByDescending { it.createdAtMillis } ?: emptyList()
            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    /**
     * Observes all broadcast messages (active and inactive) for admin management.
     */
    fun observeAllBroadcastMessages(): Flow<List<AdminBroadcastMessage>> = callbackFlow {
        val query = firestore.collection("broadcast_messages")

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Listen to all messages failed: ${error.message}", error)
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                mapDocToMessage(doc)
            }?.sortedByDescending { it.createdAtMillis } ?: emptyList()
            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    private fun mapDocToMessage(doc: com.google.firebase.firestore.DocumentSnapshot): AdminBroadcastMessage {
        return AdminBroadcastMessage(
            id = doc.id,
            titleAr = doc.getString("titleAr") ?: "",
            titleEn = doc.getString("titleEn") ?: "",
            messageAr = doc.getString("messageAr") ?: "",
            messageEn = doc.getString("messageEn") ?: "",
            type = doc.getString("type") ?: "announcement",
            isActive = doc.getBoolean("isActive") ?: true,
            createdAtMillis = doc.getLong("createdAtMillis") ?: System.currentTimeMillis(),
            actionUrl = doc.getString("actionUrl") ?: ""
        )
    }

    /**
     * Adds or updates a broadcast message with complete error logging and Result return.
     */
    suspend fun saveBroadcastMessage(message: AdminBroadcastMessage): Result<Unit> {
        return try {
            val docId = if (message.id.isBlank()) UUID.randomUUID().toString() else message.id
            Log.i(TAG, "Attempting to save broadcast message [docId=$docId, titleAr=${message.titleAr}]")
            val map = hashMapOf(
                "titleAr" to message.titleAr,
                "titleEn" to message.titleEn,
                "messageAr" to message.messageAr,
                "messageEn" to message.messageEn,
                "type" to message.type,
                "isActive" to message.isActive,
                "createdAtMillis" to (if (message.createdAtMillis > 0) message.createdAtMillis else System.currentTimeMillis()),
                "actionUrl" to message.actionUrl
            )
            firestore.collection("broadcast_messages").document(docId).set(map).await()
            Log.i(TAG, "Successfully saved broadcast message [docId=$docId] to Firestore")

            if (message.isActive) {
                val title = message.titleAr.ifBlank { message.titleEn }
                val body = message.messageAr.ifBlank { message.messageEn }
                if (title.isNotBlank() && body.isNotBlank()) {
                    showSystemNotification(title, body)
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving broadcast message [id=${message.id}]: ${e.message}", e)
            Result.failure(e)
        }
    }

    private fun showSystemNotification(title: String, message: String) {
        try {
            val notificationManager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager ?: return
            val settings = SettingsDataStore(appContext).loadSettings()
            val channelId = com.example.service.PrayerNotificationHelper.getOrCreateCustomSoundChannel(
                context = appContext,
                baseChannelId = "admin_broadcast_channel",
                channelName = "إشعارات مؤذن عمر العامة",
                channelDescription = "الإشعارات والتنبيهات المرسلة من إدارة التطبيق",
                soundType = settings.generalNotificationSound,
                enableVibration = true,
                playSound = settings.generalNotificationSound != com.example.model.SoundType.MUTE
            )

            val intent = Intent(appContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("EXTRA_OPEN_DHIKR_DIALOG", true)
                putExtra("EXTRA_DHIKR_TITLE", title)
                putExtra("EXTRA_DHIKR_TEXT", message)
                putExtra("EXTRA_DHIKR_SOURCE", "مؤذن عمر للمواقيت والقرآن الكريم 🕌")
            }
            val pendingIntent = android.app.PendingIntent.getActivity(
                appContext,
                (System.currentTimeMillis() % 10000).toInt(),
                intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )

            val notification = androidx.core.app.NotificationCompat.Builder(appContext, channelId)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(androidx.core.app.NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
                .setSilent(com.example.service.PrayerNotificationHelper.isMainActivityVisible)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            notificationManager.notify(System.currentTimeMillis().toInt(), notification)
            com.example.service.PrayerNotificationHelper.playCustomNotificationOrDeferToChannel(
                context = appContext,
                soundType = settings.generalNotificationSound,
                volume = settings.notificationVolume,
                playSound = settings.generalNotificationSound != com.example.model.SoundType.MUTE
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error showing system notification", e)
        }
    }

    /**
     * Deletes a broadcast message.
     */
    suspend fun deleteBroadcastMessage(messageId: String): Result<Unit> {
        return try {
            Log.i(TAG, "Attempting to delete broadcast message [id=$messageId]")
            firestore.collection("broadcast_messages").document(messageId).delete().await()
            Log.i(TAG, "Successfully deleted broadcast message [id=$messageId]")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting broadcast message [id=$messageId]: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Toggles active state of a broadcast message.
     */
    suspend fun toggleBroadcastActive(messageId: String, isActive: Boolean): Result<Unit> {
        return try {
            Log.i(TAG, "Toggling broadcast message active status [id=$messageId, isActive=$isActive]")
            firestore.collection("broadcast_messages").document(messageId)
                .update("isActive", isActive).await()
            Log.i(TAG, "Successfully updated isActive for broadcast message [id=$messageId]")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error toggling broadcast [id=$messageId]: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Observes the latest app update configuration from Firestore.
     */
    fun observeAppUpdateConfig(): Flow<Pair<AppUpdateInfo?, Boolean>> = callbackFlow {
        val docRef = firestore.collection("app_config").document("latest_update")
        val listener = docRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Listen to update config failed: ${error.message}", error)
                trySend(Pair(null, false))
                return@addSnapshotListener
            }
            if (snapshot != null && snapshot.exists()) {
                val versionCode = snapshot.getLong("versionCode")?.toInt() ?: 1
                val versionName = snapshot.getString("versionName") ?: "1.0.0"
                val releaseDate = snapshot.getString("releaseDate") ?: ""
                val downloadUrl = snapshot.getString("downloadUrl") ?: ""
                val apkSizeBytes = snapshot.getLong("apkSizeBytes") ?: 25000000L
                val isMandatory = snapshot.getBoolean("isMandatory") ?: false
                val isPublished = snapshot.getBoolean("isPublished") ?: false

                @Suppress("UNCHECKED_CAST")
                val changelogAr = (snapshot.get("changelogAr") as? List<String>) ?: listOf("تحسينات عامة واستقرار")
                @Suppress("UNCHECKED_CAST")
                val changelogEn = (snapshot.get("changelogEn") as? List<String>) ?: listOf("General performance improvements")

                val info = AppUpdateInfo(
                    versionCode = versionCode,
                    versionName = versionName,
                    releaseDate = releaseDate,
                    downloadUrl = downloadUrl,
                    apkSizeBytes = apkSizeBytes,
                    changelogAr = changelogAr,
                    changelogEn = changelogEn,
                    isMandatory = isMandatory
                )
                trySend(Pair(info, isPublished))
            } else {
                trySend(Pair(null, false))
            }
        }
        awaitClose { listener.remove() }
    }

    /**
     * Publishes or updates the in-app update information in Firestore.
     */
    suspend fun publishAppUpdate(
        versionCode: Int,
        versionName: String,
        downloadUrl: String,
        apkSizeBytes: Long,
        changelogAr: List<String>,
        changelogEn: List<String>,
        isMandatory: Boolean,
        isPublished: Boolean
    ): Result<Unit> {
        return try {
            Log.i(TAG, "Publishing app update [versionCode=$versionCode, versionName=$versionName, isPublished=$isPublished]")
            val currentDateStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
            val map = hashMapOf(
                "versionCode" to versionCode,
                "versionName" to versionName,
                "downloadUrl" to downloadUrl,
                "apkSizeBytes" to apkSizeBytes,
                "releaseDate" to currentDateStr,
                "changelogAr" to changelogAr,
                "changelogEn" to changelogEn,
                "isMandatory" to isMandatory,
                "isPublished" to isPublished,
                "lastUpdatedMillis" to System.currentTimeMillis()
            )
            firestore.collection("app_config").document("latest_update").set(map).await()
            Log.i(TAG, "Successfully saved update config to Firestore collection app_config/latest_update")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error publishing update config: ${e.message}", e)
            Result.failure(e)
        }
    }

    data class CountryRecord(
        val id: String = "",
        val countryAr: String = "",
        val countryEn: String = "",
        val cityNameAr: String = "",
        val cityNameEn: String = "",
        val timezone: String = "",
        val isActive: Boolean = true
    )

    fun observeCountries(): Flow<List<CountryRecord>> = callbackFlow {
        val colRef = firestore.collection("app_countries")
        val listener = colRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Listen to countries failed: ${error.message}", error)
                trySend(emptyList())
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val list = snapshot.documents.map { doc ->
                    CountryRecord(
                        id = doc.id,
                        countryAr = doc.getString("countryAr") ?: "",
                        countryEn = doc.getString("countryEn") ?: "",
                        cityNameAr = doc.getString("cityNameAr") ?: "",
                        cityNameEn = doc.getString("cityNameEn") ?: "",
                        timezone = doc.getString("timezone") ?: "Asia/Riyadh",
                        isActive = doc.getBoolean("isActive") ?: true
                    )
                }
                trySend(list)
            } else {
                trySend(emptyList())
            }
        }
        awaitClose { listener.remove() }
    }

    suspend fun saveCountryRecord(record: CountryRecord): Result<Unit> {
        return try {
            val docId = if (record.id.isNotBlank()) record.id else firestore.collection("app_countries").document().id
            Log.i(TAG, "Saving country record [docId=$docId, countryAr=${record.countryAr}]")
            val map = hashMapOf(
                "countryAr" to record.countryAr,
                "countryEn" to record.countryEn,
                "cityNameAr" to record.cityNameAr,
                "cityNameEn" to record.cityNameEn,
                "timezone" to record.timezone,
                "isActive" to record.isActive,
                "updatedAt" to System.currentTimeMillis()
            )
            firestore.collection("app_countries").document(docId).set(map).await()
            Log.i(TAG, "Successfully saved country record [docId=$docId]")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving country record [id=${record.id}]: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun deleteCountryRecord(id: String): Result<Unit> {
        return try {
            Log.i(TAG, "Deleting country record [id=$id]")
            firestore.collection("app_countries").document(id).delete().await()
            Log.i(TAG, "Successfully deleted country record [id=$id]")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting country record [id=$id]: ${e.message}", e)
            Result.failure(e)
        }
    }
}
