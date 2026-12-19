package com.example.gash.domain.error

sealed class DomainError(cause: Throwable? = null) : Exception(cause) {

    data object InvalidActivationCode : DomainError()

    data object EmptyRfidCode : DomainError()
    class RfidAssignmentFailed(cause: Throwable? = null) : DomainError(cause)
    data object AnimalNotFound : DomainError()
    data object AnimalExpired : DomainError()
    data object RfidCodeActiveOnAnotherAnimal : DomainError()
    data object EmptyHerdName : DomainError()
    data object InvalidWeight : DomainError()

    class InvalidFarmInfo(
        val farmNameEmpty: Boolean,
        val phoneNumberEmpty: Boolean
    ) : DomainError()

    class ProfileImageFailed(cause: Throwable? = null) : DomainError(cause)

    data object EmptyVaccineName : DomainError()
    data object DuplicateVaccineName : DomainError()
    data object InvalidDose : DomainError()
    data object RfidTagNotFound : DomainError()
    class AnimalNotInSelectedHerd(val animalId: Long) : DomainError()
    data object AnimalAlreadyVaccinatedInOperation : DomainError()
    data object VaccinationOperationClosed : DomainError()
    data object VaccinationRecordNotFound : DomainError()
    data object CensusOperationClosed : DomainError()
    data object CensusHerdNotFound : DomainError()
    data object WeighingSessionClosed : DomainError()
    data object WeighingHerdNotFound : DomainError()
    data object NoValidImportRows : DomainError()
    data object InvalidImportDate : DomainError()
    class ImportFileUnreadable(cause: Throwable? = null) : DomainError(cause)
    data object NothingToExport : DomainError()
    data object ExportSourceNotFound : DomainError()
    class ExportFailed(cause: Throwable? = null) : DomainError(cause)
    data object InvalidPhoneNumber : DomainError()
    data object SmsPermissionDenied : DomainError()
    data object SmsUnavailable : DomainError()
    data object TooManyActivationAttempts : DomainError()
    data object NoActivationRequest : DomainError()
    class SmsSendFailed(cause: Throwable? = null) : DomainError(cause)
    data object PlaqueNotFound : DomainError()
    data object AmbiguousPlaque : DomainError()
    data object EmptyDiseaseName : DomainError()
    data object DuplicateDiseaseName : DomainError()
    data object DiseaseNotFound : DomainError()
    data object EmptyTreatmentName : DomainError()
    data object DuplicateTreatmentName : DomainError()
    data object TreatmentNotFound : DomainError()
    data object TreatmentTargetMissing : DomainError()
    data object HerdHasNoAnimals : DomainError()
    class Unknown(cause: Throwable? = null) : DomainError(cause)
}