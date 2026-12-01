package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.Mesto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object MestaZdroj {

    private var dalsiId = 4

    private val _mesta = MutableStateFlow(
        listOf(
            Mesto(id = 1, nazev = "Zlín", teplotaC = 21.4),
            Mesto(id = 2, nazev = "Brno", teplotaC = 23.1),
            Mesto(id = 3, nazev = "Ostrava", teplotaC = null)
        )
    )
    val mesta: StateFlow<List<Mesto>> = _mesta.asStateFlow()

    fun pridej(nazev: String): Boolean {
        val ocisteny = nazev.trim()
        if (ocisteny.isEmpty()) return false

        val uzExistuje = _mesta.value.any {
            it.nazev.trim().equals(ocisteny, ignoreCase = true)
        }
        if (uzExistuje) return false

        val noveMesto = Mesto(
            id = dalsiId++,
            nazev = ocisteny,
            teplotaC = null
        )
        _mesta.update { aktualniSeznam -> aktualniSeznam + noveMesto }
        return true
    }

    fun smaz(id: Int) {
        _mesta.update { aktualniSeznam -> aktualniSeznam.filterNot { it.id == id } }
    }

    fun podleId(id: Int): Mesto? {
        return _mesta.value.find { it.id == id }
    }
}
