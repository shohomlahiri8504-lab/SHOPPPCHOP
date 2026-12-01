package com.example.shopppchop.data.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val isAdmin: Boolean = false
)
