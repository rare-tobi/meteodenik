package cz.utb.meteodenik.data

enum class DuvodSelhani {
    BEZ_SITE,
    SERVER,
    NEPLATNA_DATA,
    NEZNAMY
}

sealed interface VysledekSite<out T> {
    data class Uspech<T>(val data: T) : VysledekSite<T>
    data class Chyba(val duvod: DuvodSelhani, val kodHttp: Int? = null) : VysledekSite<Nothing>
}
