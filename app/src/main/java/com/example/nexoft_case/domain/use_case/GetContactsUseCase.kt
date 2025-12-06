package com.example.nexoft_case.domain.use_case

import com.example.nexoft_case.domain.model.Contact
import com.example.nexoft_case.domain.repo.ContactRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class GetContactsUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    // Burada try-catch KULLANMIYORUZ. Hata olursa ViewModel yakalasın.
    operator fun invoke(): Flow<Map<Char, List<Contact>>> = flow {
        val contacts = repository.getContacts()

        // Veriyi işle: Sırala ve Grupla
        val sortedAndGrouped = contacts
            .sortedBy { it.firstName }
            .groupBy { it.firstName.first().uppercaseChar() }

        emit(sortedAndGrouped)
    }
}