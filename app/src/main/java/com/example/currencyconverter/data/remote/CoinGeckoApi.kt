package com.example.currencyconverter.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface CoinGeckoApi {
    @GET("api/v3/simple/price")
    suspend fun getCryptoPrices(
        @Query("ids") ids: String,
        @Query("vs_currencies") vs: String
    ): Map<String, Map<String, Double>>
}