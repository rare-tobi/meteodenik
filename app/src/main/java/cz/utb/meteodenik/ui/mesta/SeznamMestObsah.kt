package cz.utb.meteodenik.ui.mesta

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SeznamMestObsah(
    uiState: MestaUiState,
    onZkusitZnovu: () -> Unit,
    onKlikNaMesto: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (uiState.chyba != null) {
            ChybovyText(
                chyba = uiState.chyba,
                onZkusitZnovu = onZkusitZnovu
            )
        }

        if (uiState.nacitaSe && uiState.mesta.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(uiState.mesta, key = { it.mesto.id }) { polozka ->
                    val teplotaText = polozka.pocasi?.let { "${it.teplotaC} °C" } ?: "—"
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onKlikNaMesto(polozka.mesto.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = polozka.mesto.nazev,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = teplotaText,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}
