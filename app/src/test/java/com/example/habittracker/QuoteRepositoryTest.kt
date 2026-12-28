package com.example.habittracker

import com.example.habittracker.data.local.QuoteEntity
import com.example.habittracker.data.remote.QuoteDto
import com.example.habittracker.data.repository.QuoteRepository
import com.example.habittracker.data.repository.RefreshResult
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class QuoteRepositoryTest {

    private val today = LocalDate.of(2027, 3, 1)
    private val oldQuote = QuoteEntity("2027-02-28", "Old", "Author")
    private val dao = FakeQuoteDao().apply { quotes.value = listOf(oldQuote) }
    private val api = FakeZenQuotesApi { listOf(QuoteDto("New", "Author")) }
    private val repository = QuoteRepository(api, dao) { today }

    @Test
    fun `new quote is saved and observed`() = runTest {
        assertEquals(RefreshResult.UPDATED, repository.refresh())
        assertEquals(QuoteEntity("2027-03-01", "New", "Author"), repository.observeLatest().first())
    }

    @Test
    fun `api is not called when today is cached`() = runTest {
        repository.refresh()
        assertEquals(RefreshResult.ALREADY_FRESH, repository.refresh())
        assertEquals(1, api.callCount)
    }

    @Test
    fun `empty list keeps old quote`() = runTest {
        api.response = { emptyList() }
        assertFailureKeepsOldQuote(RefreshResult.EMPTY)
    }

    @Test
    fun `blank text is treated as empty`() = runTest {
        api.response = { listOf(QuoteDto(" ", "Author")) }
        assertFailureKeepsOldQuote(RefreshResult.EMPTY)
    }

    @Test
    fun `timeout keeps old quote`() = runTest {
        api.response = { throw SocketTimeoutException() }
        assertFailureKeepsOldQuote(RefreshResult.TIMEOUT)
    }

    @Test
    fun `no internet keeps old quote`() = runTest {
        api.response = { throw UnknownHostException() }
        assertFailureKeepsOldQuote(RefreshResult.NO_NETWORK)
    }

    @Test
    fun `http 429 keeps old quote`() = runTest {
        api.response = { throw HttpException(Response.error<Any>(429, "".toResponseBody())) }
        assertFailureKeepsOldQuote(RefreshResult.TOO_MANY_REQUESTS)
    }

    @Test
    fun `http 500 keeps old quote`() = runTest {
        api.response = { throw HttpException(Response.error<Any>(500, "".toResponseBody())) }
        assertFailureKeepsOldQuote(RefreshResult.SERVER_ERROR)
    }

    @Test
    fun `service warning is not saved as a quote`() = runTest {
        api.response = { listOf(QuoteDto("Too many requests.", "zenquotes.io")) }
        assertFailureKeepsOldQuote(RefreshResult.TOO_MANY_REQUESTS)
    }

    @Test
    fun `another quote replaces today quote even when it is cached`() = runTest {
        repository.refresh()
        api.response = { listOf(QuoteDto("Another", "Author")) }
        assertEquals(RefreshResult.UPDATED, repository.loadAnother())
        assertEquals("Another", repository.observeLatest().first()?.text)
        assertEquals(2, api.callCount)
    }

    @Test
    fun `failed another quote keeps the current one`() = runTest {
        repository.refresh()
        api.response = { throw UnknownHostException() }
        assertEquals(RefreshResult.NO_NETWORK, repository.loadAnother())
        assertEquals("New", repository.observeLatest().first()?.text)
    }

    private suspend fun assertFailureKeepsOldQuote(expected: RefreshResult) {
        assertEquals(expected, repository.refresh())
        assertEquals(oldQuote, repository.observeLatest().first())
    }

    @Test
    fun `favorite stays when the quote of the day changes`() = runTest {
        repository.toggleFavorite("Old", "Author")
        repository.refresh()
        assertEquals(listOf("Old"), repository.observeFavorites().first().map { it.text })
        repository.toggleFavorite("Old", "Author")
        assertEquals(emptyList<String>(), repository.observeFavorites().first().map { it.text })
    }
}
