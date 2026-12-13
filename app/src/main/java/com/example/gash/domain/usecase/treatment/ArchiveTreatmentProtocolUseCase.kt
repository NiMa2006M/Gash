package com.example.gash.domain.usecase.treatment

import com.example.gash.domain.repository.TreatmentCatalogRepository
import javax.inject.Inject

class ArchiveTreatmentProtocolUseCase @Inject constructor(
    private val repository: TreatmentCatalogRepository
) {
    suspend operator fun invoke(protocolId: Long) = repository.archiveProtocol(protocolId)
}
