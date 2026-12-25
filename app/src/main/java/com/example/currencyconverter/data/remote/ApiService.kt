package com.example.currencyconverter.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {

    @GET("latest")
    suspend fun getLatestRates(
        @Query("from") from: String,
        @Query("to") to: String
    ): CurrencyResponse

    @GET("currencies")
    suspend fun getCurrencies(): Map<String, String>
}