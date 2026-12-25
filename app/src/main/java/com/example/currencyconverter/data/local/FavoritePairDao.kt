package com.example.currencyconverter.data.local

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface FavoritePairDao {

    @Query("SELECT * FROM favorite_pairs ORDER BY id DESC")
    fun getAll(): LiveData<List<FavoritePairEntity>>

    @Insert
    suspend fun insert(pair: FavoritePairEntity)

    @Delete
    suspend fun delete(pair: FavoritePairEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_pairs WHERE fromCurrency = :from AND toCurrency = :to)")
    suspend fun exists(from: String, to: String): Boolean
}