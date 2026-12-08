package cz.utb.meteodenik.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.data.repository.MestoSPocasim
import cz.utb.meteodenik.data.repository.MeteoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PocasiUiState {
    data object Nacitani : PocasiUiState
    data class Uspech(val polozky: List<MestoSPocasim>) : PocasiUiState
    data class Chyba(val zprava: String) : PocasiUiState
}

class PocasiViewModel(
    private val repository: MeteoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<PocasiUiState>(PocasiUiState.Nacitani)
    val uiState: StateFlow<PocasiUiState> = _uiState.asStateFlow()

    init {
        nactiData()
    }

    fun nactiData() {
        viewModelScope.launch {
            _uiState.value = PocasiUiState.Nacitani
            when (val vysledek = repository.nactiTriMesta()) {
                is VysledekSite.Uspech -> {
                    _uiState.value = PocasiUiState.Uspech(vysledek.data)
                }
                is VysledekSite.Chyba -> {
                    _uiState.value = PocasiUiState.Chyba(
                        zprava = popisChyby(vysledek.duvod, vysledek.kodHttp)
                    )
                }
            }
        }
    }

    private fun popisChyby(duvod: DuvodSelhani, kodHttp: Int?): String = when (duvod) {
        DuvodSelhani.BEZ_SITE -> "Chybí připojení k internetu. Zkontrolujte síť."
        DuvodSelhani.SERVER -> if (kodHttp != null) {
            "Chyba serveru (HTTP $kodHttp)."
        } else {
            "Server momentálně neodpovídá."
        }
        DuvodSelhani.NEPLATNA_DATA -> "Nepodařilo se zpracovat data ze serveru."
        DuvodSelhani.NEZNAMY -> "Nastala neočekávaná chyba při načítání počasí."
    }
}
