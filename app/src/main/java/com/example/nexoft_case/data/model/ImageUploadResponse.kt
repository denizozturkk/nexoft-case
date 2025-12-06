package com.example.nexoft_case.data.model

import com.google.gson.annotations.SerializedName

data class ImageUploadResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val data: ImageUrlData
)

data class ImageUrlData(
    @SerializedName("imageUrl")
    val imageUrl: String
)