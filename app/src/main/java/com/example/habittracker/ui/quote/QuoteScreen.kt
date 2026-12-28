package com.example.habittracker.ui.quote

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habittracker.R
import com.example.habittracker.data.local.QuoteEntity
import com.example.habittracker.ui.components.CircleButton
import com.example.habittracker.ui.components.DayRing
import com.example.habittracker.ui.components.LightStatusBarIcons
import com.example.habittracker.ui.components.RingSegment
import com.example.habittracker.ui.components.dayAndMonth
import com.example.habittracker.ui.components.quoteMessage
import com.example.habittracker.ui.theme.Ink
import com.example.habittracker.ui.theme.PinkGradient
import com.example.habittracker.ui.theme.QuoteTextStyle
import java.time.LocalDate

private val Muted = Color.White.copy(alpha = 0.85f)
private val Glass = Color.White.copy(alpha = 0.2f)

@Composable
fun QuoteScreen(
    onBack: () -> Unit,
    onOpenFavorites: () -> Unit,
    viewModel: QuoteViewModel = viewModel(factory = QuoteViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    QuoteContent(
        state = state,
        onBack = onBack,
        onLoadAnother = viewModel::loadAnother,
        onToggleFavorite = { viewModel.toggleFavorite(it.text, it.author) },
        onShare = { shareQuote(context, it.text, it.author) },
        onOpenFavorites = onOpenFavorites
    )
}

/** Бұл экран екі тақырыпта да қызғылт: цитата ақ мәтінмен алдыңғы қатарға шығады. */
@Composable
fun QuoteContent(
    state: QuoteUiState,
    onBack: () -> Unit,
    onLoadAnother: () -> Unit,
    onToggleFavorite: (QuoteEntity) -> Unit,
    onShare: (QuoteEntity) -> Unit,
    onOpenFavorites: () -> Unit
) {
    LightStatusBarIcons()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PinkGradient)
            .clipToBounds(),
        contentAlignment = Alignment.TopCenter
    ) {
        DecorRing()
        BoxWithConstraints(
            Modifier
                .systemBarsPadding()
                .widthIn(max = 640.dp)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(start = 24.dp, top = 16.dp, end = 24.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassButton(R.drawable.ic_back, R.string.back, onBack)
                    Spacer(Modifier.weight(1f))
                    state.quote?.let { quote ->
                        GlassButton(R.drawable.ic_share, R.string.share) { onShare(quote) }
                        GlassButton(
                            icon = if (state.isFavorite) R.drawable.ic_heart_filled else R.drawable.ic_heart,
                            description =
                                if (state.isFavorite) R.string.favorite_remove else R.string.favorite_add
                        ) { onToggleFavorite(quote) }
                    }
                }
                Column(
                    modifier = Modifier.padding(top = 160.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    QuoteText(state)
                    StatusMessage(state)
                    AnotherQuoteButton(state.load.isLoading, onLoadAnother)
                    if (state.favorites.isNotEmpty()) {
                        TextButton(
                            onClick = onOpenFavorites,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                stringResource(R.string.favorites_count, state.favorites.size),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                    SourceLink(Modifier.align(Alignment.CenterHorizontally))
                }
            }
        }
    }
}

@Composable
private fun GlassButton(@DrawableRes icon: Int, @StringRes description: Int, onClick: () -> Unit) =
    CircleButton(
        icon = icon,
        description = stringResource(description),
        onClick = onClick,
        containerColor = Glass,
        contentColor = Color.White
    )

@Composable
private fun DecorRing() {
    DayRing(
        segments = List(5) { RingSegment(it.toLong(), Color.White.copy(alpha = 0.16f), 1f) },
        strokeWidth = 64.dp,
        trackColor = Color.Transparent,
        modifier = Modifier
            .offset(x = 200.dp, y = (-340).dp)
            .requiredSize(620.dp)
    )
}

@Composable
private fun QuoteText(state: QuoteUiState) {
    AnimatedContent(
        targetState = state.quote,
        transitionSpec = { fadeIn(tween(400, delayMillis = 150)) togetherWith fadeOut(tween(150)) },
        label = "quote"
    ) { quote ->
        if (quote == null) {
            Text(
                stringResource(R.string.quote_title),
                style = MaterialTheme.typography.displaySmall,
                color = Color.White
            )
        } else {
            QuoteBody(quote)
        }
    }
}

@Composable
private fun QuoteBody(quote: QuoteEntity) {
    // Ұзын цитата да бір экранға сыюы үшін қаріп кішірейеді.
    val size = if (quote.text.length <= 90) 36.sp else 28.sp
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            stringResource(R.string.quote_date, dayAndMonth(LocalDate.parse(quote.date))),
            style = MaterialTheme.typography.titleSmall,
            color = Muted
        )
        Text(
            quote.text,
            style = QuoteTextStyle.copy(fontSize = size, lineHeight = size * 1.25f),
            color = Color.White
        )
        Text(quote.author, style = MaterialTheme.typography.titleMedium, color = Color.White)
    }
}

@Composable
private fun StatusMessage(state: QuoteUiState) {
    val message = when {
        state.load.isLoading && state.quote == null -> R.string.quote_loading
        state.load.isLoading -> null
        else -> quoteMessage(state.load.status, hasQuote = state.quote != null)
    } ?: return
    Text(
        stringResource(message),
        style = MaterialTheme.typography.bodyLarge,
        color = Muted,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    )
}

@Composable
private fun AnotherQuoteButton(isLoading: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = Ink,
            disabledContainerColor = Glass,
            disabledContentColor = Color.White
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
        } else {
            Icon(
                painterResource(R.drawable.ic_refresh),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            stringResource(R.string.quote_another),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(start = 10.dp)
        )
    }
}

/** ZenQuotes тегін нұсқасы сілтеме көрсетуді талап етеді. */
@Composable
private fun SourceLink(modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    TextButton(
        // Браузер жоқ телефонда openUri қате береді, қолданба құламауы керек.
        onClick = { runCatching { uriHandler.openUri("https://zenquotes.io/") } },
        modifier = modifier
    ) {
        Text(
            stringResource(R.string.quote_source),
            style = MaterialTheme.typography.labelMedium,
            color = Muted,
            textDecoration = TextDecoration.Underline
        )
    }
}
