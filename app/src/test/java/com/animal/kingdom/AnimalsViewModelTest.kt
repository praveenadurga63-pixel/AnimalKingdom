package com.animal.kingdom

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.animal.kingdom.data.APIResponse
import com.animal.kingdom.data.AnimalsRepository
import com.animal.kingdom.model.AnimalCategory
import com.animal.kingdom.model.AnimalItem
import com.animal.kingdom.model.AnimalResponse
import com.animal.kingdom.model.Characteristics
import com.animal.kingdom.model.Taxonomy
import com.animal.kingdom.viewmodel.AnimalsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExperimentalCoroutinesApi
class AnimalsViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var viewModel: AnimalsViewModel
    private val repo: AnimalsRepository = mock()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = AnimalsViewModel(repo)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createFakeDog(): AnimalItem {
        return AnimalItem(
            category = AnimalCategory.DOG,
            raw = AnimalResponse(
                name = "Golden Retriever",
                taxonomy = Taxonomy(
                    kingdom = "Animalia",
                    phylum = "Chordata",
                    clazz = "Mammalia",
                    order = "Carnivora",
                    family = "Canidae",
                    genus = "Canis",
                    scientificName = "Canis lupus familiaris"
                ),
                locations = listOf("Worldwide"),
                characteristics = Characteristics(
                    commonName = "Golden Retriever",
                    slogan = "Friendly and loyal",
                    lifespan = "10-12 years",
                    diet = "Omnivore",
                    color = "Golden",
                    weight = "25-34 kg",
                    height = "55-61 cm",
                    gestationPeriod = "63 days",
                    averageLitterSize = "6",
                    groupBehavior = "Pack",
                    estimatedPopulationSize = "millions",
                    prey = null,
                    habitat = null,
                    wingspan = null,
                    predators = null,
                    topSpeed = null
                )
            )
        )
    }

    @Test
    fun testFetchAnimalsLiveData_Success() = runTest {
        val mockData = listOf(createFakeDog())
        whenever(repo.fetchAnimals()).thenReturn(mockData)

        val observer: Observer<APIResponse<List<AnimalItem>>> = mock()
        viewModel.animalsState.observeForever(observer)

        viewModel.fetchAnimals()
        testDispatcher.scheduler.advanceUntilIdle()

        verify(observer).onChanged(APIResponse.Progress)
        verify(observer).onChanged(APIResponse.Success(mockData))
    }

    @Test
    fun testFetchAnimalsLiveData_Error() = runTest {
        whenever(repo.fetchAnimals()).thenThrow(RuntimeException("Network error"))

        val observer: Observer<APIResponse<List<AnimalItem>>> = mock()
        viewModel.animalsState.observeForever(observer)

        viewModel.fetchAnimals()
        testDispatcher.scheduler.advanceUntilIdle()

        verify(observer).onChanged(APIResponse.Progress)
        verify(observer).onChanged(APIResponse.Error("Network error"))
    }
}