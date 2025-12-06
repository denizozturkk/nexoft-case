package com.example.nexoft_case.presentation.contacts

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexoft_case.data.local.SearchHistoryManager
import com.example.nexoft_case.domain.model.Contact
import com.example.nexoft_case.domain.use_case.DeleteContactUseCase
import com.example.nexoft_case.domain.use_case.GetContactsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

// State Sınıfı
data class ContactsState(
    val isLoading: Boolean = false,
    val contacts: Map<Char, List<Contact>> = emptyMap(),
    val error: String? = null
)

@HiltViewModel
class ContactsViewModel @Inject constructor(
    private val getContactsUseCase: GetContactsUseCase,
    private val deleteContactUseCase: DeleteContactUseCase,
    private val searchHistoryManager: SearchHistoryManager // Manager enjekte edildi
) : ViewModel() {

    // UI'ın dinlediği ana state
    private val _state = mutableStateOf(ContactsState())
    val state: State<ContactsState> = _state

    // Tüm kişilerin ham listesi (Arama yaparken buradan filtreleyip state'e atacağız)
    // Bunu UI görmez, sadece ViewModel içinde "yedek" olarak tutulur.
    private var allContactsCache: List<Contact> = emptyList()

    // Arama Geçmişi State'i
    private val _searchHistory = mutableStateOf<List<String>>(emptyList())
    val searchHistory: State<List<String>> = _searchHistory

    init {
        // ViewModel oluştuğunda hem kişileri hem geçmişi yükle
        onEvent(ContactsEvent.LoadContacts)
        loadSearchHistory()
    }

    fun onEvent(event: ContactsEvent) {
        when(event) {
            is ContactsEvent.LoadContacts -> loadContacts()
            is ContactsEvent.DeleteContact -> deleteContact(event.id)
            is ContactsEvent.SearchContact -> filterContacts(event.query)
            is ContactsEvent.SaveSearchHistory -> addToHistory(event.query)

            is ContactsEvent.ClearSearchHistory -> {
                _searchHistory.value = emptyList()
                searchHistoryManager.saveHistory(emptyList()) // Hafızadan sil
            }

            is ContactsEvent.RemoveFromHistory -> {
                val current = _searchHistory.value.toMutableList()
                current.remove(event.query)
                _searchHistory.value = current
                searchHistoryManager.saveHistory(current) // Güncel hali kaydet
            }
        }
    }

    private fun loadSearchHistory() {
        // Uygulama açılınca SharedPreferences'tan geçmişi çek
        _searchHistory.value = searchHistoryManager.getHistory()
    }

    private fun loadContacts() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            getContactsUseCase()
                .catch { e ->
                    Log.e("ContactsViewModel", "Veri çekme hatası: ${e.message}")
                    _state.value = _state.value.copy(isLoading = false, error = e.message)
                }
                .collect { groupedContacts ->
                    // 1. Gelen veriyi Cache'e at (Düz liste olarak, filtreleme kolay olsun diye)
                    allContactsCache = groupedContacts.values.flatten()

                    // 2. UI'a gruplanmış halini ver
                    _state.value = _state.value.copy(
                        contacts = groupedContacts,
                        isLoading = false
                    )
                }
        }
    }

    private fun filterContacts(query: String) {
        if (query.isBlank()) {
            val grouped = allContactsCache
                .sortedBy { it.firstName }
                .groupBy { it.firstName.first().uppercaseChar() }

            _state.value = _state.value.copy(contacts = grouped)
            return
        }

        val filteredList = allContactsCache.filter { contact ->
            val fullName = "${contact.firstName} ${contact.lastName}"
            fullName.contains(query, ignoreCase = true) ||
                    contact.phoneNumber.contains(query)
        }

        val groupedFiltered = filteredList
            .sortedBy { it.firstName }
            .groupBy { it.firstName.first().uppercaseChar() }

        _state.value = _state.value.copy(contacts = groupedFiltered)
    }

    private fun addToHistory(query: String) {
        if (query.isBlank()) return

        val currentHistory = _searchHistory.value.toMutableList()

        // Eğer aynı kelime varsa eskisini sil (yukarı taşıyacağız)
        if (currentHistory.contains(query)) {
            currentHistory.remove(query)
        }

        // En başa ekle
        currentHistory.add(0, query)

        // Sadece son 3 taneyi tut (Senin isteğine göre)
        val trimmedHistory = if (currentHistory.size > 3) currentHistory.take(3) else currentHistory

        _searchHistory.value = trimmedHistory
        searchHistoryManager.saveHistory(trimmedHistory) // Kalıcı hafızaya kaydet
    }

    private fun deleteContact(id: String) {
        viewModelScope.launch {
            try {
                deleteContactUseCase(id)
                // Silme işlemi bitince listeyi API'den tekrar çek
                loadContacts()
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = "Silinemedi: ${e.message}")
            }
        }
    }
}
sealed class ContactsEvent {
    object LoadContacts : ContactsEvent()
    data class DeleteContact(val id: String) : ContactsEvent()
    data class SearchContact(val query: String) : ContactsEvent()
    data class SaveSearchHistory(val query: String) : ContactsEvent()
    object ClearSearchHistory : ContactsEvent()
    data class RemoveFromHistory(val query: String) : ContactsEvent()
}