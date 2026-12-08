package cz.utb.meteodenik.data

import cz.utb.meteodenik.data.remote.Sit
import cz.utb.meteodenik.data.remote.naModel
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.NalezeneMesto

class MeteoRepositoryImpl(
    override val vychoziMesta: List<Mesto> = MestaZdroj.mesta.value
) : MeteoRepository {

    override suspend fun aktualniPocasi(mesto: Mesto): VysledekSite<MeteoZaznam> =
        bezpecneVolani {
            Sit.meteoApi.aktualniPocasi(
                sirka = mesto.sirka,
                delka = mesto.delka
            ).naModel()
        }

    override suspend fun hledejMesta(dotaz: String): VysledekSite<List<NalezeneMesto>> =
        bezpecneVolani {
            Sit.geoApi.hledejMesto(nazev = dotaz).naModel()
        }
}

/** Dočasný poskytovatel repozitáře do lekce 12. */
object Repozitare {
    val meteo: MeteoRepository by lazy { MeteoRepositoryImpl() }
}
