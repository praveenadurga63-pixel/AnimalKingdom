package com.animal.kingdom.data

import com.animal.kingdom.model.AnimalCategory
import com.animal.kingdom.model.AnimalItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AnimalsRepository(private val api: APIService) {
    suspend fun fetchAnimals(): List<AnimalItem> = withContext(Dispatchers.IO) {
        val results = mutableListOf<AnimalItem>()

        val dogs = api.getAnimalsByName(AnimalCategory.DOG.value)
        val birds = api.getAnimalsByName(AnimalCategory.BIRD.value)
        val bugs = api.getAnimalsByName(AnimalCategory.BUG.value)

        dogs.take(6).forEach { results.add(AnimalItem(AnimalCategory.DOG, it)) }
        birds.take(6).forEach { results.add(AnimalItem(AnimalCategory.BIRD, it)) }
        bugs.take(6).forEach { results.add(AnimalItem(AnimalCategory.BUG, it)) }

        results
    }
}