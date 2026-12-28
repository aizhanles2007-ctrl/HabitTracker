package com.example.habittracker.data.repository

import com.example.habittracker.data.local.FavoriteQuoteEntity
import com.example.habittracker.data.local.QuoteDao
import com.example.habittracker.data.local.QuoteEntity
import com.example.habittracker.data.remote.QuoteDto
import com.example.habittracker.data.remote.ZenQuotesApi
import java.io.IOException
import java.io.InterruptedIOException
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

enum class RefreshResult {
    UPDATED, ALREADY_FRESH, EMPTY, TIMEOUT, NO_NETWORK, TOO_MANY_REQUESTS, SERVER_ERROR
}

/** Offline-first: экран тек Room-ды бақылайды, желі Room-ды ғана жаңартады. */
class QuoteRepository(
    private val api: ZenQuotesApi,
    private val dao: QuoteDao,
    private val today: () -> LocalDate = { LocalDate.now() }
) {
    // Экран мен фондық жұмыс қатар шақырса, API-ге бір ғана сұрау кетеді.
    private val mutex = Mutex()

    fun observeLatest(): Flow<QuoteEntity?> = dao.observeLatest()

    /** Күн цитатасы. Бүгінгісі сақталған болса, желіге шықпайды. */
    suspend fun refresh(): RefreshResult = mutex.withLock {
        if (dao.getByDate(today().toString()) != null) {
            RefreshResult.ALREADY_FRESH
        } else {
            load { api.today() }
        }
    }

    /** Пайдаланушы басқа цитата сұрады. Қате болса, бұрынғысы орнында қалады. */
    suspend fun loadAnother(): RefreshResult = mutex.withLock { load { api.random() } }

    fun observeFavorites(): Flow<List<FavoriteQuoteEntity>> = dao.observeFavorites()

    /** Таңдаулыда болса алып тастайды, болмаса қосады. */
    suspend fun toggleFavorite(text: String, author: String) {
        if (dao.deleteFavorite(text) == 0) {
            dao.saveFavorite(FavoriteQuoteEntity(text, author, System.currentTimeMillis()))
        }
    }

    private suspend fun load(request: suspend () -> List<QuoteDto>): RefreshResult = try {
        val quote = request().firstOrNull { it.text.isNotBlank() }
        when {
            quote == null -> RefreshResult.EMPTY
            // Шектен асқанда ZenQuotes ескертуін кәдімгі цитата түрінде қайтаруы мүмкін.
            quote.author.trim().equals(SERVICE_AUTHOR, ignoreCase = true) ->
                RefreshResult.TOO_MANY_REQUESTS
            else -> {
                dao.save(QuoteEntity(today().toString(), quote.text.trim(), quote.author.trim()))
                RefreshResult.UPDATED
            }
        }
    } catch (e: InterruptedIOException) {
        // Таймаут. IOException-ның мұрагері болғандықтан бірінші тұрады.
        RefreshResult.TIMEOUT
    } catch (e: IOException) {
        RefreshResult.NO_NETWORK
    } catch (e: HttpException) {
        if (e.code() == 429) RefreshResult.TOO_MANY_REQUESTS else RefreshResult.SERVER_ERROR
    } catch (e: SerializationException) {
        RefreshResult.SERVER_ERROR
    }

    private companion object {
        const val SERVICE_AUTHOR = "zenquotes.io"
    }
}
