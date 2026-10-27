package com.example.gash.data.repository

import com.example.gash.core.datastore.ActivationPreferences
import com.example.gash.domain.model.PendingActivation
import com.example.gash.domain.repository.ActivationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject


class ActivationRepositoryImpl @Inject constructor(
    private val prefs: ActivationPreferences
) : ActivationRepository {
    override val isActivated: Flow<Boolean> = prefs.isActivated
    override val farmName: Flow<String?> = prefs.farmName
    override val farmId: Flow<String?> = prefs.farmId
    override val phoneNumber: Flow<String?> = prefs.phoneNumber

    override suspend fun saveActivation(farmName: String, farmId: String, phoneNumber: String) =
        prefs.saveActivation(farmName, farmId, phoneNumber)

    override suspend fun clearActivation() = prefs.clearActivation()

    override suspend fun getPendingActivation(): PendingActivation? =
        prefs.getPendingActivation()?.let {
            PendingActivation(it.nonce, it.phoneNumber, it.farmId, it.failedAttempts)
        }

    override suspend fun savePendingActivation(nonce: String, phoneNumber: String, farmId: String) =
        prefs.savePendingActivation(nonce, phoneNumber, farmId)

    override suspend fun incrementFailedAttempts(): Int = prefs.incrementFailedAttempts()

    override suspend fun clearPendingActivation() = prefs.clearPendingActivation()
}