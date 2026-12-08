package cz.utb.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.MestaZdroj
import cz.utb.meteodenik.data.Repozitare
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.navigace.Detail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import androidx.navigation.toRoute
data class DetailUiState(
    val mesto: Mesto? = null,
    val teplotaC: Double? = null
)

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: MeteoRepository = Repozitare.meteo
) : ViewModel() {

    private val trasa: Detail = savedStateHandle.toRoute()
    private val vychoziMesto: Mesto? = MestaZdroj.podleId(trasa.mestoId)

    private val _uiState = MutableStateFlow(
        DetailUiState(mesto = vychoziMesto)
    )
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        if (vychoziMesto != null) {
            nactiTeplotu(vychoziMesto)
        }
    }

    private fun nactiTeplotu(mesto: Mesto) {
        viewModelScope.launch {
            when (val vysledek = repository.aktualniPocasi(mesto)) {
                is VysledekSite.Uspech -> {
                    _uiState.update { it.copy(teplotaC = vysledek.data.teplotaC) }
                }
                is VysledekSite.Chyba -> {
                    _uiState.update { it.copy(teplotaC = null) }
                }
            }
        }
    }
}
