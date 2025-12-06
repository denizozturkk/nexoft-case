package com.example.nexoft_case.data.model

import com.google.gson.annotations.SerializedName

data class ContactsResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("messages")
    val messages: List<String>?,

    @SerializedName("data")
    val data: ContactsData // 'data' bir obje
)

// data'nın içindeki yapıyı tanımlıyoruz
data class ContactsData(
    @SerializedName("users")
    val users: List<ContactDto>
)