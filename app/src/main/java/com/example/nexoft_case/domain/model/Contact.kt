package com.example.nexoft_case.domain.model

data class Contact(
    val id: String,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val imageUrl: String?
)