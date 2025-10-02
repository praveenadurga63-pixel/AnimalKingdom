package com.animal.kingdom.data

import com.animal.kingdom.model.AnimalResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface APIService {
    @GET("animals")
    suspend fun getAnimalsByName(@Query("name") name: String): List<AnimalResponse>
}