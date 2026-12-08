package cz.utb.meteodenik.data.repository

import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.data.bezpecneVolani
import cz.utb.meteodenik.data.remote.OpenMeteoApi
import cz.utb.meteodenik.data.remote.naModel
import cz.utb.meteodenik.model.MeteoZaznam

data class MestoParametry(
    val nazev: String,
    val sirka: Double,
    val delka: Double
)

data class MestoSPocasim(
    val nazevMesta: String,
    val sirka: Double,
    val delka: Double,
    val zaznam: MeteoZaznam
)

interface MeteoRepository {
    suspend fun nactiTriMesta(): VysledekSite<List<MestoSPocasim>>
}

class MeteoRepositoryImpl(
    private val api: OpenMeteoApi,
    private val mesta: List<MestoParametry> = vychoziMesta
) : MeteoRepository {

    override suspend fun nactiTriMesta(): VysledekSite<List<MestoSPocasim>> {
        return bezpecneVolani {
            mesta.map { mesto ->
                val dto = api.getAktualniPocasi(
                    latitude = mesto.sirka,
                    longitude = mesto.delka
                )
                MestoSPocasim(
                    nazevMesta = mesto.nazev,
                    sirka = mesto.sirka,
                    delka = mesto.delka,
                    zaznam = dto.naModel()
                )
            }
        }
    }

    companion object {
        val vychoziMesta = listOf(
            MestoParametry("Zlín", 49.2265, 17.6679),
            MestoParametry("Brno", 49.1951, 16.6068),
            MestoParametry("Praha", 50.0755, 14.4378)
        )
    }
}
