package cz.utb.meteodenik.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import androidx.lifecycle.AbstractSavedStateViewModelFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalSavedStateRegistryOwner
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cz.utb.meteodenik.data.Repozitare

@Composable
fun DetailObrazovka(
    onZpet: () -> Unit,
    viewModel: DetailViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                DetailViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    repository = Repozitare.meteo
                )
            }
        }
    )
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()

    DetailObsah(
        stav = stav,
        onZpet = onZpet
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailObsah(
    stav: DetailUiState,
    onZpet: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(stav.mesto?.nazev ?: stringResource(R.string.detail_titulek))
                },
                navigationIcon = {
                    TextButton(onClick = onZpet) {
                        Text(stringResource(R.string.detail_zpet))
                    }
                }
            )
        }
    ) { vnitrniOkraje ->
        val mesto = stav.mesto
        if (mesto == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vnitrniOkraje),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.detail_mesto_nenalezeno),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Button(onClick = onZpet) {
                        Text(stringResource(R.string.detail_zpet))
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vnitrniOkraje)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = mesto.nazev,
                    style = MaterialTheme.typography.headlineMedium
                )

                // Uvnitř DetailObsah (místo mesto.teplotaC):
                val teplotaC: Double? = stav.teplotaC
                val textTeploty = if (teplotaC != null) {
                    stringResource(R.string.teplota_format, teplotaC)
                } else {
                    stringResource(R.string.teplota_chybi)
                }



                Text(
                    text = stringResource(R.string.detail_aktualni_teplota, textTeploty),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailObsahPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(
                mesto = Mesto(
                    id = 1,
                    nazev = "Zlín",
                    sirka = 49.2265,
                    delka = 17.6679
                )
            ),
            onZpet = {}
        )
    }
}
