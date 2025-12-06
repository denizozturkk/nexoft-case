package com.example.nexoft_case.data.repository

import com.example.nexoft_case.data.model.CreateContactDto
import com.example.nexoft_case.data.ContactApi
import com.example.nexoft_case.domain.model.Contact
import com.example.nexoft_case.domain.repo.ContactRepository
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject

class ContactRepositoryImpl @Inject constructor(
    private val api: ContactApi
) : ContactRepository {

    override suspend fun getContacts(): List<Contact> {
        return api.getContacts().data.users.map { it.toContact() }
    }

    override suspend fun getContact(id: String): Contact {
        // API'den gelen kutuyu (response) alıyoruz
        val response = api.getContact(id)

        // Kutunun içindeki 'data' kısmını alıp 'Contact' modeline çeviriyoruz
        return response.data.toContact()
    }
    override suspend fun deleteContact(id: String) {
        api.deleteContact(id)
    }

    override suspend fun createContact(contactDto: CreateContactDto) {
        api.createContact(contactDto)
    }
    override suspend fun updateContact(id: String, contactDto: CreateContactDto) {
        api.updateContact(id, contactDto)
    }
    override suspend fun uploadImage(imageFile: File): String {
        // Dosyayı hazırla
        val requestFile = imageFile.asRequestBody("image/*".toMediaTypeOrNull())
        val body = MultipartBody.Part.createFormData("image", imageFile.name, requestFile)

        // API'ye gönder
        val response = api.uploadImage(body)

        // Kutuyu aç ve URL'i dön: response -> data -> imageUrl
        return response.data.imageUrl
    }
}