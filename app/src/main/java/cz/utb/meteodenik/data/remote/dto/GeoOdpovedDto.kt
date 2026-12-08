package cz.utb.meteodenik.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeoOdpovedDto(
    val results: List<GeoPolozkaDto> = emptyList()
)

@Serializable
data class GeoPolozkaDto(
    val name: String,
    val country: String? = null,
    @SerialName("admin1") val kraj: String? = null,
    val latitude: Double,
    val longitude: Double
)
