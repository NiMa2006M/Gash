package com.example.gash.domain.usecase.weighing

import com.example.gash.domain.model.Animal
import com.example.gash.domain.repository.AnimalRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class FindAnimalsByManualTagUseCase @Inject constructor(
    private val animalRepository: AnimalRepository
) {
    suspend operator fun invoke(query: String, preferHerdId: Long?, limit: Int = MAX_RESULTS): List<Animal> {
        val text = query.trim()
        if (text.isEmpty()) return emptyList()

        val candidates = animalRepository.observeAnimals().first().filter { it.expiredAt == null }

        fun Animal.values(): List<String> =
            listOfNotNull(tags.tag1, tags.tag2, tags.tag3, activeRfidCode).map { it.trim() }

        val exact = candidates.filter { animal -> animal.values().any { it.equals(text, ignoreCase = true) } }
        val partial = candidates.filter { animal ->
            animal !in exact && animal.values().any { it.contains(text, ignoreCase = true) }
        }

        val ordered = compareByDescending<Animal> { it.herdId != null && it.herdId == preferHerdId }
        return (exact.sortedWith(ordered) + partial.sortedWith(ordered)).take(limit)
    }

    private companion object {
        const val MAX_RESULTS = 20
    }
}
