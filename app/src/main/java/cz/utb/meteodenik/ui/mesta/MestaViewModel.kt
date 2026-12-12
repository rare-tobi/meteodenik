package cz.utb.meteodenik.ui.mesta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.Repozitare
import cz.utb.meteodenik.data.VysledekSite
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MestaViewModel(
    private val repository: MeteoRepository = Repozitare.meteo
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MestaUiState(
            mesta = repository.vychoziMesta.map { MestoSPocasim(mesto = it, pocasi = null) },
            nacitaSe = true
        )
    )
    val uiState: StateFlow<MestaUiState> = _uiState.asStateFlow()

    init {
        obnov()
    }

    fun obnov() {
        val puvodniPocasi = _uiState.value.mesta.associate { it.mesto.id to it.pocasi }
        _uiState.value = _uiState.value.copy(nacitaSe = true, chyba = null)
        viewModelScope.launch {
            var prvniChyba: DuvodSelhani? = null
            val vysledky: List<MestoSPocasim> = repository.vychoziMesta.map { mesto ->
                when (val vysledek = repository.aktualniPocasi(mesto)) {
                    is VysledekSite.Uspech -> MestoSPocasim(
                        mesto = mesto,
                        pocasi = vysledek.data
                    )
                    is VysledekSite.Chyba -> {
                        if (prvniChyba == null) prvniChyba = vysledek.duvod
                        MestoSPocasim(
                            mesto = mesto,
                            pocasi = puvodniPocasi[mesto.id] // zachová načtenou teplotu
                        )
                    }
                }
            }
            _uiState.value = _uiState.value.copy(
                mesta = vysledky,
                nacitaSe = false,
                chyba = prvniChyba
            )
        }
    }
}