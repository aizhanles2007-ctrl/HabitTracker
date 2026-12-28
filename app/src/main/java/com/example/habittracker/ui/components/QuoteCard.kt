package com.example.habittracker.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.habittracker.R
import com.example.habittracker.data.local.QuoteEntity
import com.example.habittracker.data.repository.RefreshResult
import com.example.habittracker.ui.theme.QuoteTextStyle

/** Цитатаны жүктеу күйі: экрандар мен ViewModel-дер ортақ қолданады. */
data class QuoteLoad(
    val isLoading: Boolean = false,
    val status: RefreshResult? = null
)

/** Басты экрандағы қысқа карточка. Басқанда цитатаның толық беті ашылады. */
@Composable
fun QuoteCard(
    quote: QuoteEntity?,
    load: QuoteLoad,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val secondary = colors.onPrimaryContainer.copy(alpha = 0.75f)

    Surface(
        onClick = onOpen,
        shape = MaterialTheme.shapes.large,
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (quote != null) {
                Text(
                    quote.text,
                    style = QuoteTextStyle,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                val message = quoteMessage(load.status, hasQuote = false)
                Text(
                    stringResource(message ?: R.string.quote_loading),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = quote?.author ?: stringResource(R.string.quote_title),
                    style = MaterialTheme.typography.bodyMedium,
                    color = secondary,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    painterResource(R.drawable.ic_next),
                    contentDescription = stringResource(R.string.quote_open),
                    tint = secondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@StringRes
fun quoteMessage(status: RefreshResult?, hasQuote: Boolean): Int? = when (status) {
    null, RefreshResult.UPDATED, RefreshResult.ALREADY_FRESH -> null
    RefreshResult.NO_NETWORK ->
        if (hasQuote) R.string.quote_offline_cached else R.string.quote_no_network
    RefreshResult.TIMEOUT -> R.string.quote_timeout
    RefreshResult.EMPTY -> R.string.quote_empty
    RefreshResult.TOO_MANY_REQUESTS -> R.string.quote_too_many
    RefreshResult.SERVER_ERROR -> R.string.quote_server_error
}
