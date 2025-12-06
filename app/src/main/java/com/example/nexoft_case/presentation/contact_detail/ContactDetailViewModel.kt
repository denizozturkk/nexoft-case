package com.example.nexoft_case.presentation.contact_detail

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexoft_case.data.model.CreateContactDto
import com.example.nexoft_case.domain.model.Contact
import com.example.nexoft_case.domain.repo.ContactRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@HiltViewModel
class ContactDetailViewModel @Inject constructor(
    private val repository: ContactRepository,
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = mutableStateOf(ContactDetailState())
    val state: State<ContactDetailState> = _state

    init {
        savedStateHandle.get<String>("contactId")?.let { contactId ->
            loadContact(contactId)
        }
    }

    fun onEvent(event: ContactDetailEvent) {
        when(event) {
            is ContactDetailEvent.UpdateContact -> {
                updateContact(event.firstName, event.lastName, event.phoneNumber)
            }
            is ContactDetailEvent.DeleteContact -> {
                deleteContact()
            }
            is ContactDetailEvent.EnteredImage -> {
                _state.value = _state.value.copy(newSelectedBitmap = event.value)
            }
        }
    }

    // --- EKSİK OLAN loadContact FONKSİYONU ---
    private fun loadContact(id: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                val contact = repository.getContact(id)
                _state.value = _state.value.copy(
                    contact = contact,
                    firstName = contact.firstName,
                    lastName = contact.lastName,
                    phoneNumber = contact.phoneNumber,
                    imageUrl = contact.imageUrl,
                    isLoading = false
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    private fun updateContact(firstName: String, lastName: String, phoneNumber: String) {
        val currentContact = _state.value.contact ?: return
        val newBitmap = _state.value.newSelectedBitmap

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                var finalImageUrl = currentContact.imageUrl ?: ""

                if (newBitmap != null) {
                    val file = bitmapToFile(newBitmap)
                    val uploadedUrl = repository.uploadImage(file)
                    finalImageUrl = uploadedUrl.replace("\"", "")
                }

                val updateDto = CreateContactDto(
                    firstName = firstName,
                    lastName = lastName,
                    phoneNumber = phoneNumber,
                    image = finalImageUrl
                )
                repository.updateContact(currentContact.id, updateDto)

                _state.value = _state.value.copy(
                    isLoading = false,
                    firstName = firstName,
                    lastName = lastName,
                    phoneNumber = phoneNumber,
                    imageUrl = finalImageUrl,
                    newSelectedBitmap = null,
                    contact = currentContact.copy(
                        firstName = firstName,
                        lastName = lastName,
                        phoneNumber = phoneNumber,
                        imageUrl = finalImageUrl
                    )
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    // --- EKSİK OLAN deleteContact FONKSİYONU ---
    private fun deleteContact() {
        val currentContactId = _state.value.contact?.id ?: return

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                repository.deleteContact(currentContactId)
                _state.value = _state.value.copy(
                    isLoading = false,
                    isDeleted = true
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, isDeleted = true)
            }
        }
    }

    private fun bitmapToFile(bitmap: Bitmap): File {
        val file = File(context.cacheDir, "update_image.jpg")
        file.createNewFile()
        val bos = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, bos)
        bos.flush()
        bos.close()
        return file
    }
}

// Data sınıfları (Bunları da dosyanın en altına ekleyebilirsin)
data class ContactDetailState(
    val isLoading: Boolean = false,
    val contact: Contact? = null,
    val firstName: String = "",
    val lastName: String = "",
    val phoneNumber: String = "",
    val imageUrl: String? = null,
    val newSelectedBitmap: android.graphics.Bitmap? = null,
    val isDeleted: Boolean = false
)

sealed class ContactDetailEvent {
    data class UpdateContact(
        val firstName: String,
        val lastName: String,
        val phoneNumber: String
    ) : ContactDetailEvent()

    object DeleteContact : ContactDetailEvent()
    data class EnteredImage(val value: android.graphics.Bitmap?) : ContactDetailEvent()
}