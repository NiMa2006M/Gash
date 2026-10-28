package com.example.gash.feature.herd

import com.example.gash.domain.model.Animal
import com.example.gash.domain.model.Herd
import com.example.gash.domain.model.TagConfig
import com.example.gash.ui.helper.UiText

data class HerdDetailUiState(
    val herd: Herd? = null,
    val animals: List<Animal> = emptyList(),
    val searchQuery: String = "",
    val filteredAnimals: List<Animal> = emptyList(),
    val addSheetMode: AddAnimalMode? = null,
    val unassignedAnimals: List<Animal> = emptyList(),
    val selectedUnassignedIds: Set<Long> = emptySet(),
    val isSubmitting: Boolean = false,
    val enabledTags: List<TagConfig> = emptyList(),
    val registeredCount: Int = 0,
    val registerFeedback: RegisterNewFeedback? = null)

sealed interface AddAnimalMode {
    data object ChooseMethod : AddAnimalMode
    data object PickExisting : AddAnimalMode
    data object RegisterNew : AddAnimalMode
}
sealed interface RegisterNewFeedback {
    val id: Long

    data class Success(override val id: Long, val rfidCode: String?) : RegisterNewFeedback

    data class Failure(
        override val id: Long,
        val rfidCode: String?,
        val message: UiText
    ) : RegisterNewFeedback
}