package com.example.climavibe.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.climavibe.data.WeatherResponse
import com.example.climavibe.data.remote.RetrofitClient
// Esta es la importación CLAVE que probablemente falta o es incorrecta
import com.example.climavibe.utils.Event
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    // ¡¡¡MUY IMPORTANTE!!! Reemplaza "TU_API_KEY" con tu clave real.
    // Si no lo haces, recibirás un error 401 (API Key inválida).
    private val apiKey = "fb95fe83555371424950d40e69d16e95"

    private val _weatherData = MutableLiveData<WeatherResponse>()
    val weatherData: LiveData<WeatherResponse> = _weatherData

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    // El LiveData ahora contiene un Evento de tipo String
    private val _error = MutableLiveData<Event<String>>()
    val error: LiveData<Event<String>> = _error

    fun fetchWeatherData(city: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = RetrofitClient.instance.getWeatherData(city, apiKey)
                if (response.isSuccessful && response.body() != null) {
                    _weatherData.value = response.body()!! // Usar !! es seguro por el check de isSuccessful y body() != null
                } else {
                    // Envolvemos el mensaje de error en un Event
                    val errorMessage = when (response.code()) {
                        404 -> "Ciudad no encontrada."
                        401 -> "API Key inválida o inactiva. Revisa la clave en el ViewModel."
                        else -> "Error: ${response.message()}"
                    }
                    _error.value = Event(errorMessage)
                }
            } catch (e: Exception) {
                // También envolvemos los errores de conexión en un Event
                _error.value = Event("Error de conexión. Revisa tu internet.")
            } finally {
                _loading.value = false
            }
        }
    }
}
