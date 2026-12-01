package cz.utb.meteodenik.ui.mesta

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

val ukazkovaMesta = listOf(
    Mesto(id = 1, nazev = "Zlín", teplotaC = 21.4),
    Mesto(id = 2, nazev = "Brno", teplotaC = 23.1),
    Mesto(id = 3, nazev = "Ostrava", teplotaC = null)
)

// Stavová obrazovka propojená s ViewModelem
@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit = {},
    viewModel: MestaViewModel = viewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()

    SeznamMestObsah(
        stav = stav,
        onPridatMesto = { nazev ->
            viewModel.pridejMesto(nazev)
        },
        onSmazatMesto = { id ->
            viewModel.smazMesto(id)
        },
        onVybratMesto = { id ->
            viewModel.vyberMesto(id)
            onMestoKliknuto(id)
        },
        onZrusitChybu = {
            viewModel.zrusChybu()
        }
    )
}

// Soukromý bezstavový (vůči ViewModelu) obsah obrazovky
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeznamMestObsah(
    stav: MestaUiState,
    onPridatMesto: (String) -> Boolean,
    onSmazatMesto: (Int) -> Unit,
    onVybratMesto: (Int) -> Unit,
    onZrusitChybu: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Rozepsaný text je čistě přechodný stav vstupního pole UI (nikoli doménová data aplikace), a díky rememberSaveable přežije otočení displeje i smrt procesu bez zatěžování ViewModelu každým stiskem klávesy.
    var novyNazev by rememberSaveable { mutableStateOf("") }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.mesta_titulek)) }
            )
        }
    ) { vnitrniOkraje ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vnitrniOkraje)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PridatMestoRadek(
                nazev = novyNazev,
                jeChyba = stav.chyba != null,
                onNazevChange = { novyText ->
                    novyNazev = novyText
                    if (stav.chyba != null) {
                        onZrusitChybu()
                    }
                },
                onPridat = {
                    val uspesnePridano = onPridatMesto(novyNazev)
                    if (uspesnePridano) {
                        novyNazev = ""
                    }
                }
            )

            HorizontalDivider()

            Text(
                text = pluralStringResource(
                    id = R.plurals.mesta_pocet,
                    count = stav.mesta.size,
                    stav.mesta.size
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            MestaSeznam(
                mesta = stav.mesta,
                vybraneMestoId = stav.vybraneMestoId,
                onSmazatMesto = onSmazatMesto,
                onKlikMesto = onVybratMesto,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun MestoKarta(
    mesto: Mesto,
    jeVybrane: Boolean,
    onSmazat: () -> Unit,
    onKlik: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onKlik() },
        border = if (jeVybrane) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = mesto.nazev,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )

            val textTeploty = if (mesto.teplotaC != null) {
                stringResource(R.string.mesto_teplota, mesto.teplotaC)
            } else {
                stringResource(R.string.teplota_chybi)
            }

            Text(
                text = textTeploty,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            TextButton(onClick = onSmazat) {
                Text(text = stringResource(R.string.mesto_smazat))
            }
        }
    }
}

@Composable
fun PridatMestoRadek(
    nazev: String,
    jeChyba: Boolean,
    onNazevChange: (String) -> Unit,
    onPridat: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = nazev,
            onValueChange = onNazevChange,
            label = { Text(stringResource(R.string.mesto_pole_label)) },
            isError = jeChyba,
            supportingText = if (jeChyba) {
                { Text(stringResource(R.string.mesto_duplikat)) }
            } else {
                null
            },
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        Button(
            onClick = onPridat,
            enabled = nazev.isNotBlank(),
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text(stringResource(R.string.mesto_pridat))
        }
    }
}

@Composable
fun MestaSeznam(
    mesta: List<Mesto>,
    vybraneMestoId: Int?,
    onSmazatMesto: (Int) -> Unit,
    onKlikMesto: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (mesta.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.mesto_prazdny_seznam),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = mesta,
                key = { mesto -> mesto.id }
            ) { mesto ->
                MestoKarta(
                    mesto = mesto,
                    jeVybrane = mesto.id == vybraneMestoId,
                    onSmazat = { onSmazatMesto(mesto.id) },
                    onKlik = { onKlikMesto(mesto.id) }
                )
            }
        }
    }
}

// Čtyři náhledy

@Preview(
    name = "1. Světlý režim (vybrané Brno)",
    showBackground = true
)
@Composable
private fun SeznamMestObsahSvetlyPreview() {
    MeteoDenikTheme(darkTheme = false) {
        SeznamMestObsah(
            stav = MestaUiState(
                mesta = ukazkovaMesta,
                vybraneMestoId = 2
            ),
            onPridatMesto = { true },
            onSmazatMesto = {},
            onVybratMesto = {},
            onZrusitChybu = {}
        )
    }
}

@Preview(
    name = "2. Tmavý režim",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SeznamMestObsahTmavyPreview() {
    MeteoDenikTheme(darkTheme = true) {
        SeznamMestObsah(
            stav = MestaUiState(mesta = ukazkovaMesta),
            onPridatMesto = { true },
            onSmazatMesto = {},
            onVybratMesto = {},
            onZrusitChybu = {}
        )
    }
}

@Preview(
    name = "3. Prázdný seznam",
    showBackground = true
)
@Composable
private fun SeznamMestObsahPrazdnyPreview() {
    MeteoDenikTheme(darkTheme = false) {
        SeznamMestObsah(
            stav = MestaUiState(mesta = emptyList()),
            onPridatMesto = { true },
            onSmazatMesto = {},
            onVybratMesto = {},
            onZrusitChybu = {}
        )
    }
}

@Preview(
    name = "4. Chybový stav (Duplikát)",
    showBackground = true
)
@Composable
private fun SeznamMestObsahChybaPreview() {
    MeteoDenikTheme(darkTheme = false) {
        SeznamMestObsah(
            stav = MestaUiState(
                mesta = ukazkovaMesta,
                chyba = "Duplicitní město"
            ),
            onPridatMesto = { false },
            onSmazatMesto = {},
            onVybratMesto = {},
            onZrusitChybu = {}
        )
    }
}
