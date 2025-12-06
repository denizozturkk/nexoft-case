package com.example.nexoft_case.data.model

import com.example.nexoft_case.domain.model.Contact

data class ContactDto(
    val id: String,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val imageUrl: String?
) {
    // API modelini (DTO) Domain modeline çeviren fonksiyon
    fun toContact(): Contact {
        return Contact(
            id = id,
            firstName = firstName,
            lastName = lastName,
            phoneNumber = phoneNumber,
            imageUrl = imageUrl
        )
    }
}