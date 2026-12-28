package com.example.habittracker.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface QuoteDao {

    @Query("SELECT * FROM daily_quotes ORDER BY date DESC LIMIT 1")
    fun observeLatest(): Flow<QuoteEntity?>

    @Query("SELECT * FROM daily_quotes WHERE date = :date")
    suspend fun getByDate(date: String): QuoteEntity?

    @Upsert
    suspend fun save(quote: QuoteEntity)

    @Query("SELECT * FROM favorite_quotes ORDER BY savedAt DESC")
    fun observeFavorites(): Flow<List<FavoriteQuoteEntity>>

    @Upsert
    suspend fun saveFavorite(quote: FavoriteQuoteEntity)

    /** Өшірілген жол санын қайтарады: 0 болса, цитата таңдаулыда болмаған. */
    @Query("DELETE FROM favorite_quotes WHERE text = :text")
    suspend fun deleteFavorite(text: String): Int
}
