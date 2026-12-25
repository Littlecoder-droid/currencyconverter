package com.example.currencyconverter.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.currencyconverter.data.local.AppDatabase
import com.example.currencyconverter.data.local.FavoritePairEntity
import com.example.currencyconverter.data.remote.ApiService
import com.example.currencyconverter.data.repository.CurrencyRepository
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class CurrencyViewModel(application: Application) : AndroidViewModel(application) {

    private val api: ApiService = Retrofit.Builder()
        .baseUrl("https://www.cbr-xml-daily.ru/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)

    private val repository = CurrencyRepository(api, AppDatabase.getDatabase(application))

    private val _currencies = MutableLiveData<Map<String, String>>()
    val currencies: LiveData<Map<String, String>> = _currencies

    private val _convertedAmount = MutableLiveData<Double?>()
    val convertedAmount: LiveData<Double?> = _convertedAmount

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    val favorites: LiveData<List<FavoritePairEntity>> = repository.getFavorites()

    // rates[код] = сколько рублей за 1 единицу валюты
    private var rates: Map<String, Double> = emptyMap()

    fun loadCurrencies() {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.getDailyRates()
                val map = mutableMapOf<String, Double>()
                val names = mutableMapOf<String, String>()

                // Рубль — базовая валюта
                map["RUB"] = 1.0
                names["RUB"] = "Российский рубль"

                response.valute.forEach { (code, currency) ->
                    map[code] = currency.value / currency.nominal
                    names[code] = code
                }

                rates = map
                _currencies.value = names
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message ?: "Ошибка загрузки курсов ЦБ РФ"
            } finally {
                _loading.value = false
            }
        }
    }

    fun convert(amount: Double, from: String, to: String) {
        val fromRate = rates[from]
        val toRate = rates[to]
        if (fromRate == null || toRate == null) {
            _error.value = "Курс для выбранной валюты не загружен"
            return
        }
        val rub = amount * fromRate
        _convertedAmount.value = rub / toRate
        _error.value = null
    }

    fun addFavorite(from: String, to: String) {
        viewModelScope.launch { repository.addFavorite(from, to) }
    }

    fun removeFavorite(pair: FavoritePairEntity) {
        viewModelScope.launch { repository.removeFavorite(pair) }
    }
}