package com.example.sis5app.data.local
import androidx.room.*

@Dao
interface QuoteDao {

    @Query("SELECT * FROM quotes")
    suspend fun getQuotes(): List<QuoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuotes(quotes: List<QuoteEntity>)

    @Query("DELETE FROM quotes")
    suspend fun deleteAll()
}
