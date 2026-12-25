package com.example.currencyconverter.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.currencyconverter.data.local.AppDatabase
import com.example.currencyconverter.data.local.FavoritePairEntity
import com.example.currencyconverter.data.remote.ApiService
import com.example.currencyconverter.data.remote.CoinGeckoApi
import com.example.currencyconverter.data.repository.CurrencyRepository
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class CurrencyViewModel(application: Application) : AndroidViewModel(application) {

    private val cbrApi: ApiService = Retrofit.Builder()
        .baseUrl("https://www.cbr-xml-daily.ru/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)

    private val coinGeckoApi: CoinGeckoApi = Retrofit.Builder()
        .baseUrl("https://api.coingecko.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(CoinGeckoApi::class.java)

    private val repository = CurrencyRepository(cbrApi, AppDatabase.getDatabase(application))

    private val _currencies = MutableLiveData<Map<String, String>>()
    val currencies: LiveData<Map<String, String>> = _currencies

    private val _convertedAmount = MutableLiveData<Double?>()
    val convertedAmount: LiveData<Double?> = _convertedAmount

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    val favorites: LiveData<List<FavoritePairEntity>> = repository.getFavorites()

    // rates[код] = сколько рублей за 1 единицу валюты/крипты
    private var rates: Map<String, Double> = emptyMap()

    private val cryptoIds = mapOf(
        "BTC" to "bitcoin",
        "ETH" to "ethereum",
        "USDT" to "tether",
        "BNB" to "binancecoin",
        "SOL" to "solana"
    )

    private val cryptoNames = mapOf(
        "BTC" to "Биткоин",
        "ETH" to "Эфириум",
        "USDT" to "Тезер",
        "BNB" to "Бинанс Коин",
        "SOL" to "Солана"
    )

    fun loadCurrencies() {
        viewModelScope.launch {
            _loading.value = true
            val map = mutableMapOf<String, Double>()
            val names = mutableMapOf<String, String>()

            // --- Фиатные валюты ЦБ РФ ---
            try {
                val response = repository.getDailyRates()
                map["RUB"] = 1.0
                names["RUB"] = "Российский рубль"

                response.valute.forEach { (code, currency) ->
                    map[code] = currency.value / currency.nominal
                    names[code] = currency.name
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Ошибка загрузки курсов ЦБ РФ"
            }

            // --- Криптовалюты CoinGecko ---
            try {
                val cryptoResponse = coinGeckoApi.getCryptoPrices(
                    ids = cryptoIds.values.joinToString(","),
                    vs = "rub"
                )
                cryptoIds.forEach { (ticker, id) ->
                    val rubPrice = cryptoResponse[id]?.get("rub")
                    if (rubPrice != null) {
                        map[ticker] = rubPrice
                        names[ticker] = cryptoNames[ticker] ?: ticker
                    }
                }
            } catch (e: Exception) {
                _error.value = "Крипто-курсы не загружены: ${e.message}"
            }

            rates = map
            _currencies.value = names
            _loading.value = false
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