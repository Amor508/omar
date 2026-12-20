package com.example.model

/**
 * Broadcast notification / announcement created by admin via the Secret Admin Panel.
 */
data class AdminBroadcastMessage(
    val id: String = "",
    val titleAr: String = "",
    val titleEn: String = "",
    val messageAr: String = "",
    val messageEn: String = "",
    val type: String = "announcement", // announcement, alert, blessing, update
    val isActive: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val actionUrl: String = "",
    val targetMaxVersionCode: Int = 0 // 0 means no restriction
)
