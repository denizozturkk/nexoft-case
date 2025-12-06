package com.example.nexoft_case.data // Paket ismin

import com.example.nexoft_case.data.model.ContactDetailResponse
import com.example.nexoft_case.data.model.ContactDto
import com.example.nexoft_case.data.model.ContactsResponse
import com.example.nexoft_case.data.model.CreateContactDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import com.example.nexoft_case.data.model.ImageUploadResponse
import okhttp3.MultipartBody
import retrofit2.http.Multipart
import retrofit2.http.Part

interface ContactApi {
    @GET("api/User/GetAll")
    suspend fun getContacts(): ContactsResponse

    @GET("api/User/{id}")
    suspend fun getContact(@Path("id") id: String): ContactDetailResponse

    @PUT("api/User/{id}")
    suspend fun updateContact(@Path("id") id: String, @Body contact: CreateContactDto): ContactDto

    @POST("api/User")
    suspend fun createContact(@Body contact: CreateContactDto): Response<Void>

    @DELETE("api/User/{id}")
    suspend fun deleteContact(@Path("id") id: String): Response<Void>

    @Multipart
    @POST("api/User/UploadImage") // Endpoint doğrusu bu
    suspend fun uploadImage(@Part image: MultipartBody.Part): ImageUploadResponse
}