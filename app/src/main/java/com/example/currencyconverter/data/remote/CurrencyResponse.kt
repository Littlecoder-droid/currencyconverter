package com.example.currencyconverter.data.remote

import com.google.gson.annotations.SerializedName

data class CbrResponse(
    @SerializedName("Date") val date: String,
    @SerializedName("Valute") val valute: Map<String, CbrCurrency>
)

data class CbrCurrency(
    @SerializedName("Value") val value: Double,
    @SerializedName("Nominal") val nominal: Int,
    @SerializedName("Name") val name: String
)