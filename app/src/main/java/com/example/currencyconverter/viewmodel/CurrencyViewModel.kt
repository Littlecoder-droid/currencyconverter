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

    // --- Списки для «Из» ---
    private val _fiatCurrencies = MutableLiveData<Map<String, String>>()
    val fiatCurrencies: LiveData<Map<String, String>> = _fiatCurrencies

    private val _cryptoCurrencies = MutableLiveData<Map<String, String>>()
    val cryptoCurrencies: LiveData<Map<String, String>> = _cryptoCurrencies

    // --- Объединённый список для «В» (фиат + крипта) ---
    private val _allTargets = MutableLiveData<Map<String, String>>()
    val allTargets: LiveData<Map<String, String>> = _allTargets

    // --- Результаты ---
    private val _fiatConverted = MutableLiveData<Double?>()
    val fiatConverted: LiveData<Double?> = _fiatConverted

    private val _cryptoConverted = MutableLiveData<Double?>()
    val cryptoConverted: LiveData<Double?> = _cryptoConverted

    // --- Загрузка и ошибки ---
    private val _fiatLoading = MutableLiveData<Boolean>()
    val fiatLoading: LiveData<Boolean> = _fiatLoading

    private val _cryptoLoading = MutableLiveData<Boolean>()
    val cryptoLoading: LiveData<Boolean> = _cryptoLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    val favorites: LiveData<List<FavoritePairEntity>> = repository.getFavorites()

    // Курсы к рублю: fiatRates["USD"] = 95.5, cryptoRates["BTC"] = 6500000.0
    private var fiatRates: Map<String, Double> = emptyMap()
    private var cryptoRates: Map<String, Double> = emptyMap()

    // Объединённые названия: код -> русское название
    private val allNames = mutableMapOf<String, String>()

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

    fun loadFiatCurrencies() {
        viewModelScope.launch {
            _fiatLoading.value = true
            try {
                val response = repository.getDailyRates()
                val map = mutableMapOf<String, Double>()
                val names = mutableMapOf<String, String>()

                map["RUB"] = 1.0
                names["RUB"] = "Российский рубль"

                response.valute.forEach { (code, currency) ->
                    map[code] = currency.value / currency.nominal
                    names[code] = currency.name ?: code
                }

                fiatRates = map
                _fiatCurrencies.value = names
                allNames.putAll(names)
                _allTargets.value = allNames.toMap()
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message ?: "Ошибка загрузки курсов ЦБ РФ"
            } finally {
                _fiatLoading.value = false
            }
        }
    }

    fun loadCryptoCurrencies() {
        viewModelScope.launch {
            _cryptoLoading.value = true
            try {
                val response = coinGeckoApi.getCryptoPrices(
                    ids = cryptoIds.values.joinToString(","),
                    vs = "rub"
                )
                val map = mutableMapOf<String, Double>()
                val names = mutableMapOf<String, String>()

                cryptoIds.forEach { (ticker, id) ->
                    val rubPrice = response[id]?.get("rub")
                    if (rubPrice != null) {
                        map[ticker] = rubPrice
                        names[ticker] = cryptoNames[ticker] ?: ticker
                    }
                }

                cryptoRates = map
                _cryptoCurrencies.value = names
                allNames.putAll(names)
                _allTargets.value = allNames.toMap()
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message ?: "Ошибка загрузки крипто-курсов"
            } finally {
                _cryptoLoading.value = false
            }
        }
    }

    /**
     * Универсальная конвертация: ищет курс в fiatRates или cryptoRates.
     * from и to могут быть любого типа (фиат или крипта).
     */
    private fun findRate(code: String): Double? =
        fiatRates[code] ?: cryptoRates[code]

    fun convertFiat(amount: Double, from: String, to: String) {
        val fromRate = findRate(from)
        val toRate = findRate(to)
        if (fromRate == null || toRate == null) {
            _error.value = "Курс для выбранной валюты не загружен"
            return
        }
        _fiatConverted.value = amount * fromRate / toRate
        _error.value = null
    }

    fun convertCrypto(amount: Double, from: String, to: String) {
        val fromRate = findRate(from)
        val toRate = findRate(to)
        if (fromRate == null || toRate == null) {
            _error.value = "Курс для выбранной валюты не загружен"
            return
        }
        _cryptoConverted.value = amount * fromRate / toRate
        _error.value = null
    }

    fun addFavorite(from: String, to: String) {
        viewModelScope.launch { repository.addFavorite(from, to) }
    }

    fun removeFavorite(pair: FavoritePairEntity) {
        viewModelScope.launch { repository.removeFavorite(pair) }
    }
}