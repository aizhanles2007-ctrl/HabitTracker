package com.example.habittracker.ui.quote

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habittracker.R
import com.example.habittracker.data.local.FavoriteQuoteEntity
import com.example.habittracker.ui.components.BackHeader
import com.example.habittracker.ui.components.CenteredContent
import com.example.habittracker.ui.components.CircleButton
import com.example.habittracker.ui.components.SectionCard
import com.example.habittracker.ui.theme.QuoteTextStyle

@Composable
fun FavoritesScreen(
    onBack: () -> Unit,
    viewModel: QuoteViewModel = viewModel(factory = QuoteViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    FavoritesContent(
        quotes = state.favorites,
        onBack = onBack,
        onShare = { shareQuote(context, it.text, it.author) },
        onRemove = { viewModel.toggleFavorite(it.text, it.author) }
    )
}

@Composable
fun FavoritesContent(
    quotes: List<FavoriteQuoteEntity>,
    onBack: () -> Unit,
    onShare: (FavoriteQuoteEntity) -> Unit,
    onRemove: (FavoriteQuoteEntity) -> Unit
) {
    CenteredContent(Modifier.systemBarsPadding()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") { BackHeader(stringResource(R.string.favorites), onBack) }
            if (quotes.isEmpty()) {
                item(key = "empty") {
                    Text(
                        stringResource(R.string.favorites_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp)
                    )
                }
            }
            items(quotes, key = { it.text }) { quote ->
                FavoriteCard(
                    quote = quote,
                    onShare = { onShare(quote) },
                    onRemove = { onRemove(quote) },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

@Composable
private fun FavoriteCard(
    quote: FavoriteQuoteEntity,
    onShare: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    SectionCard(modifier, spacing = 8.dp) {
        Text(quote.text, style = QuoteTextStyle)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                quote.author,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            CircleButton(R.drawable.ic_share, stringResource(R.string.share), onShare)
            CircleButton(
                icon = R.drawable.ic_heart_filled,
                description = stringResource(R.string.favorite_remove),
                onClick = onRemove,
                contentColor = MaterialTheme.colorScheme.primary
            )
        }
    }
}
