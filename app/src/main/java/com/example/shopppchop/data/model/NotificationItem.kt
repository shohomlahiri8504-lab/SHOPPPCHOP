package com.example.shopppchop.data.model

enum class NotificationType {
    ORDER, SHIPPING, FLASH_SALE, GENERAL
}

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val type: NotificationType = NotificationType.GENERAL,
    val isRead: Boolean = false
)
