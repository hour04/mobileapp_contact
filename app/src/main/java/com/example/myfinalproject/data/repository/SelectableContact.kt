package com.example.myfinalproject.data.repository

data class SelectableContact(
    val contactId: String,
    val name: String,
    val phoneNumber: String,
    val photoUri: String?,
    var isSelected: Boolean = false
)