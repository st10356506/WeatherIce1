package com.example.weatherradar

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.weatherradar.databinding.ActivityMainBinding
import com.example.weatherradar.utilities.NetworkUtil
import com.google.gson.Gson
import kotlin.concurrent.thread


class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //defines a click listener - a block of code that runs when a View (like a Button) is clicked.
        val clickListener = View.OnClickListener { view ->
            thread {
                val weather: String = try {
                    val netUtil = NetworkUtil()
                    val url = netUtil.buildURLForWeather()
                    if (url != null) {
                        /*
                        Open a connection to the URL.
                        Read the entire content as a plain text string (e.g., HTML, JSON, etc.).
                        Return the result as a String.
                         */
                        url.readText()
                    } else {
                        ""
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    "Error fetching weather: ${e.message}"
                }

                runOnUiThread {
                    if (weather.isEmpty()) {
                        showDialog("URL ERROR", "URL is null")
                    } else {
                        when (view.id) {
                            R.id.btnGetRawJson -> {
                                binding.tvWeatherData.text = weather
                            }

                            R.id.btnGetProcessedJson -> {
                                consumeJson(weather)
                            }
                        }
                        showDialog("SUCCESSFUL REQUEST", "Data Request complete.")
                    }
                }
            }
        }
        //assign a click listener to the buttons in your layout
        binding.btnGetRawJson.setOnClickListener(clickListener)
        binding.btnGetProcessedJson.setOnClickListener(clickListener)
    }

    private fun showDialog(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun consumeJson(weatherJSON: String?) {
        if (weatherJSON == null) {
            showDialog("Error", "No weather data available")
            return
        }

        try {
            val gson = Gson()
            val forecast = gson.fromJson(weatherJSON, WeatherResponse::class.java)
            val builder = StringBuilder()

            for ((index, day) in forecast.DailyForecasts.withIndex()) {
                builder.append("Date: ${day.Date.substring(0, 10)}\n")
                builder.append("Min: ${day.Temperature.Minimum.Value}°${day.Temperature.Minimum.Unit}\n")
                builder.append("Max: ${day.Temperature.Maximum.Value}°${day.Temperature.Maximum.Unit}\n")
                builder.append("\n")
            }

            binding.tvWeatherData.text = builder.toString()

        } catch (e: Exception) {
            e.printStackTrace()
            showDialog("Parsing Error", "Could not parse weather data.")
        }
    }
}

data class WeatherResponse(
    val DailyForecasts: List<DailyForecast>
)

data class DailyForecast(
    val Date: String,
    val Temperature: Temperature,
)

data class Temperature(
    val Minimum: TempValue,
    val Maximum: TempValue
)

data class TempValue(
    val Value: Double,
    val Unit: String
)
