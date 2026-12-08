package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.DuvodSelhani

@Composable
fun ChybovyText(
    chyba: DuvodSelhani,
    onZkusitZnovu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val zpravaId = when (chyba) {
        DuvodSelhani.BEZ_SITE -> R.string.chyba_bez_pripojeni
        DuvodSelhani.SERVER -> R.string.chyba_serveru
        DuvodSelhani.NEPLATNA_DATA -> R.string.chyba_neplatna_odpoved
        DuvodSelhani.NEZNAMY -> R.string.chyba_jina_site
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(zpravaId),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium
        )
        Button(onClick = onZkusitZnovu) {
            Text(text = stringResource(R.string.akce_zkusit_znovu))
        }
    }
}
