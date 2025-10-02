package com.animal.kingdom.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.animal.kingdom.data.APIResponse
import com.animal.kingdom.data.AnimalsRepository
import com.animal.kingdom.data.RetrofitClient
import com.animal.kingdom.model.AnimalItem
import kotlinx.coroutines.launch

class AnimalsViewModel (private val repo: AnimalsRepository) : ViewModel() {

    private val _animalsState = MutableLiveData<APIResponse<List<AnimalItem>>>()
    val animalsState: LiveData<APIResponse<List<AnimalItem>>> = _animalsState

    constructor() : this(
        AnimalsRepository(RetrofitClient.service())
    )

    init {
        fetchAnimals()
    }

    fun fetchAnimals() {
        viewModelScope.launch {
            _animalsState.postValue(APIResponse.Progress)
            try {
                val animals = repo.fetchAnimals()
                _animalsState.postValue(APIResponse.Success(animals))
            } catch (e: Exception) {
                _animalsState.postValue(APIResponse.Error(e.message ?: "Unknown error"))
            }
        }
    }
}