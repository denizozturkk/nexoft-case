package com.example.nexoft_case.domain.repo

import com.example.nexoft_case.data.model.CreateContactDto
import com.example.nexoft_case.domain.model.Contact
import java.io.File

interface ContactRepository {
    suspend fun getContacts(): List<Contact>
    suspend fun getContact(id: String): Contact
    suspend fun deleteContact(id: String)
    suspend fun createContact(contactDto: CreateContactDto)
    suspend fun updateContact(id: String, contactDto: CreateContactDto)
    suspend fun uploadImage(imageFile: File): String
}