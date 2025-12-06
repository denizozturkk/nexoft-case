package com.example.nexoft_case.domain.use_case

import com.example.nexoft_case.data.model.CreateContactDto
import com.example.nexoft_case.domain.repo.ContactRepository
import javax.inject.Inject

class CreateContactUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    // Invoke fonksiyonu UseCase'in doğrudan çağrılabilmesini sağlar: createContactUseCase(dto)
    suspend operator fun invoke(contactDto: CreateContactDto) {
        // Burada gerekirse telefon numarası validasyonu yapılabilir
        if(contactDto.phoneNumber.isEmpty()) {
            throw Exception("Telefon numarası boş olamaz")
        }
        repository.createContact(contactDto)
    }
}