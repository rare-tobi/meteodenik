package cz.utb.meteodenik.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.data.repository.MestoSPocasim

@Composable
fun PocasiScreen(
    viewModel: PocasiViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is PocasiUiState.Nacitani -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is PocasiUiState.Chyba -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
            ) {
                Text(
                    text = state.zprava,
                    style = MaterialTheme.typography.bodyLarge
                )
                Button(onClick = { viewModel.nactiData() }) {
                    Text(text = "Zkusit znovu")
                }
            }
        }

        is PocasiUiState.Uspech -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = state.polozky,
                    key = { it.nazevMesta }
                ) { polozka ->
                    MestoRadek(polozka = polozka)
                }
            }
        }
    }
}

@Composable
private fun MestoRadek(polozka: MestoSPocasim) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = polozka.nazevMesta,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = polozka.zaznam.stav.name,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(
                text = "${polozka.zaznam.teplotaC} °C",
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}
