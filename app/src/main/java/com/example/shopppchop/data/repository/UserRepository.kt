package com.example.shopppchop.data.repository

import com.example.shopppchop.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface UserRepository {
    val currentUser: StateFlow<User>
    fun updateProfile(name: String, email: String, phone: String)
    fun toggleAdminStatus()
    fun setAdminStatus(isAdmin: Boolean)
    fun setCurrentUser(user: User)
}

class UserRepositoryImpl : UserRepository {

    private val _currentUser = MutableStateFlow(
        User(
            id = "usr_1",
            name = "Rahul Sharma",
            email = "rahul.sharma@example.com",
            phone = "+91 9876543210",
            isAdmin = false
        )
    )
    override val currentUser: StateFlow<User> = _currentUser.asStateFlow()

    override fun updateProfile(name: String, email: String, phone: String) {
        _currentUser.value = _currentUser.value.copy(
            name = name,
            email = email,
            phone = phone
        )
    }

    override fun toggleAdminStatus() {
        val current = _currentUser.value
        _currentUser.value = current.copy(isAdmin = !current.isAdmin)
    }

    override fun setAdminStatus(isAdmin: Boolean) {
        _currentUser.value = _currentUser.value.copy(isAdmin = isAdmin)
    }

    override fun setCurrentUser(user: User) {
        _currentUser.value = user
    }
}
