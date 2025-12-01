package com.example.climavibe

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.bumptech.glide.Glide
// Asegúrate de que esta importación sea correcta según la ubicación de tu ViewModel
import com.example.climavibe.viewmodel.MainViewModel
// La siguiente importación es CRUCIAL. Si no está, el 'event.getContentIfNotHandled()' dará error.

class MainActivity : AppCompatActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    // Vistas de la UI
    private lateinit var mainContainer: ConstraintLayout
    private lateinit var tvCityName: TextView
    private lateinit var tvTemperature: TextView
    private lateinit var tvWeatherDescription: TextView
    private lateinit var ivWeatherIcon: ImageView
    private lateinit var progressBar: ProgressBar
    private lateinit var etCitySearch: EditText
    private lateinit var btnSearch: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupObservers()
        setupSearch()

        // Cargar una ciudad por defecto al iniciar
        mainViewModel.fetchWeatherData("Madrid")
    }

    private fun initViews() {
        mainContainer = findViewById(R.id.main_container)
        tvCityName = findViewById(R.id.tv_city_name)
        tvTemperature = findViewById(R.id.tv_temperature)
        tvWeatherDescription = findViewById(R.id.tv_weather_description)
        ivWeatherIcon = findViewById(R.id.iv_weather_icon)
        progressBar = findViewById(R.id.progressBar)
        etCitySearch = findViewById(R.id.et_city_search)
        btnSearch = findViewById(R.id.btn_search)
    }

    private fun setupSearch() {
        btnSearch.setOnClickListener { performSearch() }

        etCitySearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch()
                return@setOnEditorActionListener true
            }
            false
        }
    }

    private fun performSearch() {
        val cityName = etCitySearch.text.toString().trim()
        if (cityName.isNotBlank()) {
            mainViewModel.fetchWeatherData(cityName)
            hideKeyboard()
        } else {
            Toast.makeText(this, "Por favor, introduce una ciudad", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupObservers() {
        mainViewModel.weatherData.observe(this) { weatherResponse ->
            updateWeatherVisibility(true)
            tvCityName.text = weatherResponse.name
            tvTemperature.text = "${weatherResponse.main.temp.toInt()}°C"
            tvWeatherDescription.text = weatherResponse.weather.firstOrNull()?.description?.replaceFirstChar { it.uppercase() } ?: ""

            updateWeatherVisuals(weatherResponse.weather.firstOrNull()?.main ?: "Clear")

            val iconCode = weatherResponse.weather.firstOrNull()?.icon
            val iconUrl = "https://openweathermap.org/img/wn/$iconCode@4x.png"
            Glide.with(this).load(iconUrl).into(ivWeatherIcon)
        }

        mainViewModel.loading.observe(this) { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        // El observador de error ahora consume el evento
        mainViewModel.error.observe(this) { event ->
            event.getContentIfNotHandled()?.let { errorMessage ->
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                updateWeatherVisibility(false) // Ocultar la UI del clima
            }
        }
    }

    private fun updateWeatherVisibility(show: Boolean) {
        val visibility = if (show) View.VISIBLE else View.INVISIBLE
        tvCityName.visibility = visibility
        tvTemperature.visibility = visibility
        tvWeatherDescription.visibility = visibility
        ivWeatherIcon.visibility = visibility
    }

    private fun updateWeatherVisuals(weatherCondition: String) {
        val background = when (weatherCondition) {
            "Rain", "Drizzle", "Thunderstorm" -> R.drawable.background_rainy
            "Clouds" -> R.drawable.background_cloudy
            else -> R.drawable.background_sunny
        }
        mainContainer.setBackgroundResource(background)
    }

    private fun hideKeyboard() {
        val inputMethodManager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        currentFocus?.let {
            inputMethodManager.hideSoftInputFromWindow(it.windowToken, 0)
        }
    }
}
