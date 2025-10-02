package com.animal.kingdom.model

import com.google.gson.annotations.SerializedName

data class AnimalResponse(
    val name: String?,
    val taxonomy: Taxonomy?,
    val locations: List<String>?,
    val characteristics: Characteristics?
)

data class Taxonomy(
    val kingdom: String?,
    val phylum: String?,
    @SerializedName("class") val clazz: String?,
    val order: String?,
    val family: String?,
    val genus: String?,
    @SerializedName("scientific_name") val scientificName: String?
)

data class Characteristics(
    val prey: String?,
    @SerializedName("common_name") val commonName: String?,
    val slogan: String?,
    val lifespan: String?,
    val habitat: String?,
    val wingspan: String?,
    val predators: String?,
    @SerializedName("top_speed") val topSpeed: String?,
    val diet: String?,
    val color: String?,
    val weight: String?,
    val height: String?,
    @SerializedName("gestation_period") val gestationPeriod: String?,
    @SerializedName("average_litter_size") val averageLitterSize: String?,
    @SerializedName("group_behavior") val groupBehavior: String?,
    @SerializedName("estimated_population_size") val estimatedPopulationSize: String?
)

enum class AnimalCategory(val value: String) {
    DOG("dog"),
    BIRD("bird"),
    BUG("bug")
}

data class AnimalItem(
    val category: AnimalCategory,
    val raw: AnimalResponse
)