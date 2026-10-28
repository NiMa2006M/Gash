package com.example.gash.domain.usecase.activation

import com.example.gash.domain.error.DomainError
import com.example.gash.domain.repository.ActivationRepository
import javax.inject.Inject

class UpdateFarmInfoUseCase @Inject constructor(
    private val repository: ActivationRepository
) {
    suspend operator fun invoke(farmName: String, phoneNumber: String): Result<Unit> {
        val farmNameEmpty = farmName.isBlank()
        val phoneNumberEmpty = phoneNumber.isBlank()

        if (farmNameEmpty || phoneNumberEmpty) {
            return Result.failure(DomainError.InvalidFarmInfo(farmNameEmpty, phoneNumberEmpty))
        }

        repository.saveActivation(farmName.trim(), phoneNumber.trim())
        return Result.success(Unit)
    }
}