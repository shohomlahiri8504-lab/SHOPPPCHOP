package com.example.shopppchop.data.model

data class Address(
    val id: String = "addr_1",
    val title: String = "Home", // "Home", "Office", "Parents"
    val name: String = "",
    val phone: String = "",
    val pincode: String = "",
    val addressLine: String = "",
    val city: String = "",
    val state: String = "",
    val isDefault: Boolean = false
)
