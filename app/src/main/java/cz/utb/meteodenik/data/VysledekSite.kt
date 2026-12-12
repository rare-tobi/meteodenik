package cz.utb.meteodenik.data

enum class DuvodSelhani {
    BEZ_PRIPOJENI,
    SERVER_NEODPOVIDA,
    PRILIS_MNOHO_DOTAZU,
    CHYBA_POZADAVKU,
    CHYBA_SERVERU,
    NEPLATNA_ODPOVED,
    JINA_CHYBA_SITE
}

sealed interface VysledekSite<out T> {
    data class Uspech<T>(val data: T) : VysledekSite<T>
    data class Chyba(val duvod: DuvodSelhani, val kodHttp: Int? = null) : VysledekSite<Nothing>
}