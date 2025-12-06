package com.example.nexoft_case.domain.use_case

import com.example.nexoft_case.domain.repo.ContactRepository
import javax.inject.Inject

class DeleteContactUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    suspend operator fun invoke(id: String) {
        repository.deleteContact(id)
    }
}