package com.example.weatherradar.utilities

import android.net.Uri
import android.util.Log
import java.net.MalformedURLException
import java.net.URL
import com.example.weatherradar.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

//utility or helper class with method to build the URL
public class NetworkUtil {
    //declare parameters as required in the request query or URL
    // Location code 328328 is for London, UK
    private val WEATHERBASE_URL: String = "https://dataservice.accuweather.com/forecasts/v1/daily/5day/328328"
    private val PARAM_METRIC: String = "metric"
    private val METRIC_VALUE: String = "true" // this enables temperature to be returned in degrees celcius
    private val PARAM_API_KEY: String = "apikey"
    private val LOGGING_TAG: String = "URLWECREATED"


    public fun buildURLForWeather(): URL? {
        //parse creates a new Uri string and buildUpon constructs new builder copying attributes from Uri
        val buildUri = Uri.parse(WEATHERBASE_URL).buildUpon()
            .appendQueryParameter(PARAM_API_KEY, BuildConfig.ACCUWEATHER_API_KEY) // API key
            .appendQueryParameter(PARAM_METRIC, METRIC_VALUE) // Metric setting
            .build()
        //create a pointer to an endpoint
        Log.i(LOGGING_TAG, "buildUriForWeather: $buildUri")
        Log.d(LOGGING_TAG, "API Key: ${BuildConfig.ACCUWEATHER_API_KEY}")
        var url: URL? = null
        try {
            //create a URL from the string representation of the Uri
            url = URL(buildUri.toString())
            Log.i(LOGGING_TAG, "buildURLForWeather: $url")
        } catch (e: MalformedURLException) {
            Log.e(LOGGING_TAG, "Malformed URL: ${buildUri}", e)
            e.printStackTrace()
        }
        return url
    }

    // Alternative method for 5-day forecast with a different location
    public fun buildURLForForecast(): URL? {
        val FORECAST_URL: String = "https://dataservice.accuweather.com/forecasts/v1/daily/5day/328328"
        
        val buildUri = Uri.parse(FORECAST_URL).buildUpon()
            .appendQueryParameter(PARAM_API_KEY, BuildConfig.ACCUWEATHER_API_KEY)
            .appendQueryParameter(PARAM_METRIC, METRIC_VALUE)
            .build()
            
        Log.i(LOGGING_TAG, "buildUriForForecast: $buildUri")
        Log.d(LOGGING_TAG, "API Key: ${BuildConfig.ACCUWEATHER_API_KEY}")
        var url: URL? = null
        try {
            url = URL(buildUri.toString())
            Log.i(LOGGING_TAG, "buildURLForForecast: $url")
        } catch (e: MalformedURLException) {
            Log.e(LOGGING_TAG, "Malformed URL: ${buildUri}", e)
            e.printStackTrace()
        }
        return url
    }

    // Alternative test with a different location (Paris)
    public fun testAPIConnectionAlternative(): String {
        return try {
            val testUrl = URL("https://dataservice.accuweather.com/currentconditions/v1/328328?apikey=${BuildConfig.ACCUWEATHER_API_KEY}&metric=true")
            Log.d(LOGGING_TAG, "Testing alternative API connection with: $testUrl")
            val response = testUrl.readText()
            Log.d(LOGGING_TAG, "Alternative test response: ${response.take(100)}...")
            "SUCCESS: $response"
        } catch (e: Exception) {
            Log.e(LOGGING_TAG, "Alternative test failed: ${e.message}", e)
            "FAILED: ${e.javaClass.simpleName} - ${e.message}"
        }
    }

    // Modern method using OkHttp for better error handling
    public fun fetchWeatherDataWithOkHttp(): String {
        return try {
            val client = OkHttpClient.Builder()
                .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            
            val url = buildURLForWeather()
            if (url == null) {
                return "Error: Could not build URL"
            }
            
            val request = Request.Builder()
                .url(url)
                .addHeader("Accept", "application/json")
                .build()
            
            Log.d(LOGGING_TAG, "Making request to: $url")
            
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val responseBody = response.body?.string()
                    Log.e(LOGGING_TAG, "HTTP ${response.code} - ${response.message}: $responseBody")
                    
                    return when (response.code) {
                        401 -> "Error: Unauthorized - Check your API key"
                        403 -> "Error: Forbidden - API key may be invalid or expired"
                        429 -> "Error: Too many requests - Rate limit exceeded"
                        500 -> "Error: Server error - Try again later"
                        else -> "Error: HTTP ${response.code} - ${response.message}"
                    }
                }
                
                val responseBody = response.body?.string()
                if (responseBody != null) {
                    Log.d(LOGGING_TAG, "Response received: ${responseBody.take(200)}...")
                    
                    // Check if the response looks like valid JSON
                    if (responseBody.trim().startsWith("{") || responseBody.trim().startsWith("[")) {
                        return responseBody
                    } else {
                        Log.w(LOGGING_TAG, "Response doesn't look like JSON: ${responseBody.take(100)}")
                        return "Error: Response is not valid JSON"
                    }
                } else {
                    return "Error: Empty response body"
                }
            }
        } catch (e: IOException) {
            Log.e(LOGGING_TAG, "Network error: ${e.message}", e)
            "Error: Network error - ${e.message}"
        } catch (e: Exception) {
            Log.e(LOGGING_TAG, "Unexpected error: ${e.message}", e)
            "Error: Unexpected error - ${e.message}"
        }
    }

    // Test API key validity
    public fun testAPIKey(): String {
        return try {
            val client = OkHttpClient.Builder()
                .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            
            // Use a simple endpoint to test the API key
            val testUrl = "https://dataservice.accuweather.com/locations/v1/cities/search?apikey=${BuildConfig.ACCUWEATHER_API_KEY}&q=London"
            
            val request = Request.Builder()
                .url(testUrl)
                .addHeader("Accept", "application/json")
                .build()
            
            Log.d(LOGGING_TAG, "Testing API key with: $testUrl")
            
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val responseBody = response.body?.string()
                    Log.e(LOGGING_TAG, "API Key test failed - HTTP ${response.code}: $responseBody")
                    
                    return when (response.code) {
                        401 -> "API Key Error: Unauthorized - Check your API key"
                        403 -> "API Key Error: Forbidden - API key may be invalid or expired"
                        429 -> "API Key Error: Too many requests - Rate limit exceeded"
                        else -> "API Key Error: HTTP ${response.code} - ${response.message}"
                    }
                }
                
                val responseBody = response.body?.string()
                if (responseBody != null) {
                    Log.d(LOGGING_TAG, "API Key test successful: ${responseBody.take(100)}...")
                    return "API Key Valid: $responseBody"
                } else {
                    return "API Key Error: Empty response body"
                }
            }
        } catch (e: Exception) {
            Log.e(LOGGING_TAG, "API Key test failed: ${e.message}", e)
            "API Key Error: ${e.javaClass.simpleName} - ${e.message}"
        }
    }
    
    // Test with a different location (New York - 349727)
    public fun testDifferentLocation(): String {
        return try {
            val client = OkHttpClient.Builder()
                .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            
            val testUrl = "https://dataservice.accuweather.com/forecasts/v1/daily/5day/349727?apikey=${BuildConfig.ACCUWEATHER_API_KEY}&metric=true"
            
            val request = Request.Builder()
                .url(testUrl)
                .addHeader("Accept", "application/json")
                .build()
            
            Log.d(LOGGING_TAG, "Testing different location (NYC): $testUrl")
            
            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string()
                val status = "HTTP ${response.code} - ${response.message}"
                
                return when {
                    response.isSuccessful -> "NYC Test: $status\nResponse: ${responseBody?.take(200) ?: "Empty"}"
                    response.code == 401 -> "NYC Test: $status\nIssue: Unauthorized - API key may be invalid"
                    response.code == 403 -> "NYC Test: $status\nIssue: Forbidden - API key may be expired or restricted"
                    response.code == 429 -> "NYC Test: $status\nIssue: Rate limit exceeded - Try again later"
                    response.code >= 500 -> "NYC Test: $status\nIssue: Server error - AccuWeather service may be down"
                    else -> "NYC Test: $status\nIssue: Unexpected error"
                }
            }
        } catch (e: Exception) {
            "NYC Test: Connection failed\nError: ${e.javaClass.simpleName} - ${e.message}"
        }
    }
    
    // Method to get detailed API status
    public fun getAPIStatus(): String {
        return try {
            val client = OkHttpClient.Builder()
                .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            
            val url = buildURLForWeather()
            if (url == null) {
                return "Status: URL build failed"
            }
            
            val request = Request.Builder()
                .url(url)
                .addHeader("Accept", "application/json")
                .build()
            
            Log.d(LOGGING_TAG, "Checking API status with: $url")
            
            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string()
                val status = "HTTP ${response.code} - ${response.message}"
                
                return when {
                    response.isSuccessful -> "Status: $status\nResponse: ${responseBody?.take(200) ?: "Empty"}"
                    response.code == 401 -> "Status: $status\nIssue: Unauthorized - API key may be invalid"
                    response.code == 403 -> "Status: $status\nIssue: Forbidden - API key may be expired or restricted"
                    response.code == 429 -> "Status: $status\nIssue: Rate limit exceeded - Try again later"
                    response.code >= 500 -> "Status: $status\nIssue: Server error - AccuWeather service may be down"
                    else -> "Status: $status\nIssue: Unexpected error"
                }
            }
        } catch (e: Exception) {
            "Status: Connection failed\nError: ${e.javaClass.simpleName} - ${e.message}"
        }
    }

}