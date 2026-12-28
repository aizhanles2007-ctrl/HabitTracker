package com.example.habittracker.ui.quote

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.habittracker.HabitApp
import com.example.habittracker.data.local.FavoriteQuoteEntity
import com.example.habittracker.data.local.QuoteEntity
import com.example.habittracker.data.repository.QuoteRepository
import com.example.habittracker.data.repository.RefreshResult
import com.example.habittracker.ui.components.QuoteLoad
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class QuoteUiState(
    val quote: QuoteEntity? = null,
    val load: QuoteLoad = QuoteLoad(),
    val favorites: List<FavoriteQuoteEntity> = emptyList()
) {
    val isFavorite: Boolean get() = favorites.any { it.text == quote?.text }
}

class QuoteViewModel(private val repository: QuoteRepository) : ViewModel() {

    private val load = MutableStateFlow(QuoteLoad())

    val uiState: StateFlow<QuoteUiState> =
        combine(repository.observeLatest(), load, repository.observeFavorites(), ::QuoteUiState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), QuoteUiState())

    init {
        request(repository::refresh)
    }

    fun loadAnother() = request(repository::loadAnother)

    fun toggleFavorite(text: String, author: String) {
        viewModelScope.launch { repository.toggleFavorite(text, author) }
    }

    private fun request(action: suspend () -> RefreshResult) {
        if (load.value.isLoading) return
        load.value = QuoteLoad(isLoading = true)
        viewModelScope.launch { load.value = QuoteLoad(status = action()) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                QuoteViewModel((this[APPLICATION_KEY] as HabitApp).container.quoteRepository)
            }
        }
    }
}
