package com.example.nexoft_case.data.model

import com.google.gson.annotations.SerializedName

data class ContactDetailResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val data: ContactDto
)