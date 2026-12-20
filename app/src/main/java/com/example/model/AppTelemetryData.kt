package com.example.model

/**
 * Aggregated telemetry statistics tracked in Firestore for the Admin Dashboard.
 */
data class AppTelemetryStats(
    val totalInstalls: Long = 0,
    val totalAppLaunches: Long = 0,
    val activeUsersToday: Long = 0,
    val lastUpdatedMillis: Long = System.currentTimeMillis()
)

/**
 * Record of an individual device installation.
 */
data class DeviceInstallRecord(
    val deviceId: String = "",
    val deviceModel: String = "",
    val androidVersion: String = "",
    val appVersion: String = "",
    val cityName: String = "",
    val installTimestamp: Long = 0,
    val lastActiveTimestamp: Long = 0
)
