package com.example.nexoft_case.data.model

data class CreateContactDto(
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    // API dökümanına göre resim bazen ayrı multipart olarak, bazen base64 string olarak istenir.
    // Şimdilik string olarak tanımlıyoruz, Swagger'a göre güncelleyebiliriz.
    val image: String? = null
)