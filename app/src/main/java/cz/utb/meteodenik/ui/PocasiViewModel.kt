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
        DuvodSelhani.BEZ_PRIPOJENI ->
            "Nejste připojeni k internetu. Zkontrolujte Wi-Fi nebo mobilní data."
        DuvodSelhani.SERVER_NEODPOVIDA ->
            "Server neodpovídá. Zkuste to prosím za chvíli."
        DuvodSelhani.PRILIS_MNOHO_DOTAZU ->
            "Dosáhli jste limitu dotazů. Zkuste to za minutu."
        DuvodSelhani.CHYBA_POZADAVKU -> if (kodHttp != null) {
            "Data se nepovedlo načíst (HTTP $kodHttp)."
        } else {
            "Data se nepovedlo načíst. Zkuste město odebrat a přidat znovu."
        }
        DuvodSelhani.CHYBA_SERVERU -> if (kodHttp != null) {
            "Na straně poskytovatele dat je porucha (HTTP $kodHttp)."
        } else {
            "Na straně poskytovatele dat je porucha. Zkuste to později."
        }
        DuvodSelhani.NEPLATNA_ODPOVED ->
            "Server poslal neočekávanou odpověď. Pokud jste na veřejné Wi-Fi, přihlaste se do ní."
        DuvodSelhani.JINA_CHYBA_SITE ->
            "Spojení se nepovedlo dokončit."
    }
}