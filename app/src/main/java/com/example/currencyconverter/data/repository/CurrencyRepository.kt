package com.example.currencyconverter.data.repository

import com.example.currencyconverter.data.local.AppDatabase
import com.example.currencyconverter.data.local.FavoritePairEntity
import com.example.currencyconverter.data.remote.ApiService
import com.example.currencyconverter.data.remote.CbrResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CurrencyRepository(
    private val api: ApiService,
    private val database: AppDatabase
) {
    private val dao = database.favoritePairDao()

    suspend fun getDailyRates(): CbrResponse = withContext(Dispatchers.IO) {
        api.getDailyRates()
    }

    fun getFavorites() = dao.getAll()

    suspend fun addFavorite(from: String, to: String) = withContext(Dispatchers.IO) {
        if (!dao.exists(from, to)) {
            dao.insert(FavoritePairEntity(fromCurrency = from, toCurrency = to))
        }
    }

    suspend fun removeFavorite(pair: FavoritePairEntity) = withContext(Dispatchers.IO) {
        dao.delete(pair)
    }
}