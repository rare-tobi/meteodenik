package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.NalezeneMesto

interface MeteoRepository {
    val vychoziMesta: List<Mesto>
    suspend fun aktualniPocasi(mesto: Mesto): VysledekSite<MeteoZaznam>
    suspend fun hledejMesta(dotaz: String): VysledekSite<List<NalezeneMesto>>
}
