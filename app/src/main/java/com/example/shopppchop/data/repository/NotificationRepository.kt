package com.example.shopppchop.data.repository

import com.example.shopppchop.data.model.NotificationItem
import com.example.shopppchop.data.model.NotificationType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface NotificationRepository {
    val notifications: StateFlow<List<NotificationItem>>
    val unreadCount: StateFlow<Int>
    fun markAsRead(id: String)
    fun markAllAsRead()
    fun addNotification(title: String, message: String, type: NotificationType)
    fun clearAll()
}

class NotificationRepositoryImpl : NotificationRepository {
    private val initialNotifications = listOf(
        NotificationItem(
            id = "notif_1",
            title = "⚡ Flash Sale Live!",
            message = "Get up to 60% OFF on Wireless Headphones & Smartwatches for the next 2 hours!",
            timestamp = System.currentTimeMillis() - 15 * 60 * 1000L,
            type = NotificationType.FLASH_SALE,
            isRead = false
        ),
        NotificationItem(
            id = "notif_2",
            title = "📦 Order Shipped",
            message = "Your order #SHOP-8842 has been shipped via Express Prime Delivery and is out for delivery.",
            timestamp = System.currentTimeMillis() - 2 * 3600 * 1000L,
            type = NotificationType.SHIPPING,
            isRead = false
        ),
        NotificationItem(
            id = "notif_3",
            title = "🎉 Welcome Reward Unlocked!",
            message = "Use coupon code WELCOME50 to get ₹50 off on your next purchase.",
            timestamp = System.currentTimeMillis() - 24 * 3600 * 1000L,
            type = NotificationType.ORDER,
            isRead = true
        )
    )

    private val _notifications = MutableStateFlow<List<NotificationItem>>(initialNotifications)
    override val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private val _unreadCount = MutableStateFlow(initialNotifications.count { !it.isRead })
    override val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

    private fun updateUnreadCount() {
        _unreadCount.value = _notifications.value.count { !it.isRead }
    }

    override fun markAsRead(id: String) {
        val list = _notifications.value.map {
            if (it.id == id) it.copy(isRead = true) else it
        }
        _notifications.value = list
        updateUnreadCount()
    }

    override fun markAllAsRead() {
        val list = _notifications.value.map { it.copy(isRead = true) }
        _notifications.value = list
        updateUnreadCount()
    }

    override fun addNotification(title: String, message: String, type: NotificationType) {
        val newItem = NotificationItem(
            id = "notif_${System.currentTimeMillis()}",
            title = title,
            message = message,
            timestamp = System.currentTimeMillis(),
            type = type,
            isRead = false
        )
        _notifications.value = listOf(newItem) + _notifications.value
        updateUnreadCount()
    }

    override fun clearAll() {
        _notifications.value = emptyList()
        updateUnreadCount()
    }
}
