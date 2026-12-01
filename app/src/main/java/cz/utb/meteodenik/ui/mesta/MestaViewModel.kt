package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.MestaZdroj
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MestaViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MestaUiState(
            mesta = MestaZdroj.mesta.value,
            vybraneMestoId = savedStateHandle["vybrane_mesto_id"]
        )
    )
    val uiState: StateFlow<MestaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            MestaZdroj.mesta.collect { aktualizovanySeznam ->
                _uiState.update { it.copy(mesta = aktualizovanySeznam) }
            }
        }
    }

    fun pridejMesto(nazev: String): Boolean {
        val ocisteny = nazev.trim()
        if (ocisteny.isEmpty()) return false

        val uspech = MestaZdroj.pridej(ocisteny)
        _uiState.update {
            it.copy(chyba = if (uspech) null else "Duplicitní nebo prázdný název města")
        }
        return uspech
    }

    fun smazMesto(id: Int) {
        MestaZdroj.smaz(id)
        if (_uiState.value.vybraneMestoId == id) {
            vyberMesto(null)
        }
    }

    fun vyberMesto(id: Int?) {
        savedStateHandle["vybrane_mesto_id"] = id
        _uiState.update { it.copy(vybraneMestoId = id) }
    }

    fun zrusChybu() {
        _uiState.update { it.copy(chyba = null) }
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("Stav", "onCleared")
    }
}
