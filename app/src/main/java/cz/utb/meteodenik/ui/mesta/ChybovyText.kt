package cz.utb.meteodenik.ui.mesta

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.DuvodSelhani

@StringRes
fun DuvodSelhani.textProUzivatele(): Int = when (this) {
    DuvodSelhani.BEZ_PRIPOJENI -> R.string.chyba_bez_pripojeni
    DuvodSelhani.SERVER_NEODPOVIDA -> R.string.chyba_server_neodpovida
    DuvodSelhani.PRILIS_MNOHO_DOTAZU -> R.string.chyba_prilis_mnoho_dotazu
    DuvodSelhani.CHYBA_POZADAVKU -> R.string.chyba_pozadavku
    DuvodSelhani.CHYBA_SERVERU -> R.string.chyba_serveru
    DuvodSelhani.NEPLATNA_ODPOVED -> R.string.chyba_neplatna_odpoved
    DuvodSelhani.JINA_CHYBA_SITE -> R.string.chyba_jina_site
}

@Composable
fun ChybovyText(
    chyba: DuvodSelhani,
    onZkusitZnovu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.errorContainer,
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(chyba.textProUzivatele()),
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onZkusitZnovu) {
                Text(text = stringResource(R.string.akce_zkusit_znovu))
            }
        }
    }
}