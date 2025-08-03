package com.example.myfinalproject.data.model

data class Contact(
    val contactId: String = "",
    val userId: String = "",
    val name: String = "",
    val phone: String = "",
    val photoUri: String? = null,
    val lastMessage: String = "",
    val unreadCount: Int = 0
)