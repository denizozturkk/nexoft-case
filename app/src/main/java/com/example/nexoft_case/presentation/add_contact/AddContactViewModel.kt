package com.example.nexoft_case.presentation.add_contact

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexoft_case.data.model.CreateContactDto
import com.example.nexoft_case.domain.use_case.CreateContactUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

// 1. STATE GÜNCELLEMESİ: imageUrl eklendi
data class AddContactState(
    val firstName: String = "",
    val lastName: String = "",
    val phoneNumber: String = "",
    val imageUrl: String? = null, // YENİ: Base64 string burada tutulacak
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AddContactViewModel @Inject constructor(
    private val createContactUseCase: CreateContactUseCase
) : ViewModel() {

    private val _state = mutableStateOf(AddContactState())
    val state: State<AddContactState> = _state

    fun onEvent(event: AddContactEvent) {
        when(event) {
            is AddContactEvent.EnteredFirstName -> {
                _state.value = _state.value.copy(firstName = event.value)
            }
            is AddContactEvent.EnteredLastName -> {
                _state.value = _state.value.copy(lastName = event.value)
            }
            is AddContactEvent.EnteredPhoneNumber -> {
                _state.value = _state.value.copy(phoneNumber = event.value)
            }
            is AddContactEvent.EnteredImage -> {
                // UI'dan gelen Base64 string'i state'e kaydet
                _state.value = _state.value.copy(imageUrl = event.value)
            }
            is AddContactEvent.SaveContact -> {
                saveContact()
            }
        }
    }

    private fun saveContact() {
        val firstName = _state.value.firstName
        val lastName = _state.value.lastName
        val phone = _state.value.phoneNumber
        val imageBase64 = _state.value.imageUrl // Resim verisi

        if(firstName.isBlank() || lastName.isBlank() || phone.isBlank()) {
            _state.value = _state.value.copy(error = "Lütfen tüm alanları doldurun.")
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                createContactUseCase(
                    CreateContactDto(
                        firstName = firstName,
                        lastName = lastName,
                        phoneNumber = phone,
                        // 2. DTO GÜNCELLEMESİ: Artık resmi gönderiyoruz!
                        image = imageBase64
                    )
                )
                _state.value = _state.value.copy(isLoading = false, isSaved = true)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Kayıt başarısız: ${e.message}"
                )
            }
        }
    }
}

// EVENT SINIFI
sealed class AddContactEvent {
    data class EnteredFirstName(val value: String) : AddContactEvent()
    data class EnteredLastName(val value: String) : AddContactEvent()
    data class EnteredPhoneNumber(val value: String) : AddContactEvent()
    data class EnteredImage(val value: String) : AddContactEvent() // Resim seçilince tetiklenir
    object SaveContact : AddContactEvent()
}