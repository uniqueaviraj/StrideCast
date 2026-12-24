package com.stridecast.app.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.stridecast.app.model.HourlyForecastItem
import com.stridecast.app.model.WeatherCondition
import com.stridecast.app.model.WeatherState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlin.math.roundToInt

class WeatherRepository(private val context: Context) {

    private data class GeoPoint(
        val latitude: Double,
        val longitude: Double,
        val displayName: String
    )

    suspend fun fetchWeather(
        useAutoLocation: Boolean,
        manualCity: String
    ): WeatherState = withContext(Dispatchers.IO) {
        try {
            val targetPoint = resolveTargetPoint(useAutoLocation, manualCity)
            val url = "https://api.open-meteo.com/v1/forecast" +
                "?latitude=${targetPoint.latitude}" +
                "&longitude=${targetPoint.longitude}" +
                "&current=temperature_2m,apparent_temperature,weather_code,is_day" +
                "&hourly=temperature_2m,weather_code,is_day" +
                "&forecast_hours=5" +
                "&timezone=auto"

            val body = httpGet(url)
            val json = JSONObject(body)
            val current = json.getJSONObject("current")
            val tempC = current.getDouble("temperature_2m").roundToInt()
            val feelsLikeC = if (current.has("apparent_temperature")) {
                current.getDouble("apparent_temperature").roundToInt()
            } else null
            val code = current.getInt("weather_code")
            val isDay = current.optInt("is_day", 1) == 1
            val (condition, label) = mapWmoCode(code, isDay)

            val hourlyList = mutableListOf<HourlyForecastItem>()
            val hourlyObj = json.optJSONObject("hourly")
            if (hourlyObj != null) {
                val times = hourlyObj.optJSONArray("time")
                val temps = hourlyObj.optJSONArray("temperature_2m")
                val codes = hourlyObj.optJSONArray("weather_code")
                val days = hourlyObj.optJSONArray("is_day")
                if (times != null && temps != null && codes != null) {
                    val startIdx = if (times.length() > 3) 1 else 0
                    val endIdx = minOf(times.length(), startIdx + 3)
                    for (i in startIdx until endIdx) {
                        val rawTime = times.optString(i, "")
                        val hh = rawTime.substringAfter("T", rawTime).take(2).ifBlank { "--" }
                        val itemTemp = temps.optDouble(i, Double.NaN)
                        val itemCode = codes.optInt(i, 3)
                        val itemIsDay = days?.optInt(i, 1) == 1
                        if (!itemTemp.isNaN()) {
                            hourlyList.add(
                                HourlyForecastItem(
                                    timeLabel = "${hh}h",
                                    temperatureC = itemTemp.roundToInt(),
                                    condition = mapWmoCode(itemCode, itemIsDay).first
                                )
                            )
                        }
                    }
                }
            }

            WeatherState(
                cityName = targetPoint.displayName,
                temperatureC = tempC,
                feelsLikeC = feelsLikeC,
                conditionLabel = label,
                condition = condition,
                hourly = hourlyList,
                isLoading = false,
                error = null
            )
        } catch (e: Exception) {
            WeatherState(
                cityName = manualCity.ifBlank { DEFAULT_CITY_NAME },
                temperatureC = null,
                feelsLikeC = null,
                conditionLabel = "Offline",
                condition = WeatherCondition.CLOUDY,
                hourly = emptyList(),
                isLoading = false,
                error = e.message ?: "Weather unavailable"
            )
        }
    }

    private fun resolveTargetPoint(useAutoLocation: Boolean, manualCity: String): GeoPoint {
        if (useAutoLocation) {
            val coarseLocation = getLastKnownCoarseLocation()
            if (coarseLocation != null) {
                val city = reverseGeocodeCity(coarseLocation.latitude, coarseLocation.longitude)
                    ?: manualCity.ifBlank { DEFAULT_CITY_NAME }
                return GeoPoint(coarseLocation.latitude, coarseLocation.longitude, city)
            }
        }

        val cleanedCity = manualCity.trim()
        if (cleanedCity.isNotEmpty() && !cleanedCity.equals(DEFAULT_CITY_NAME, ignoreCase = true)) {
            geocodeCity(cleanedCity)?.let { return it }
            val primaryToken = cleanedCity.substringBefore(",").trim()
            if (primaryToken.isNotEmpty() && primaryToken != cleanedCity) {
                geocodeCity(primaryToken)?.let { return it }
            }
        }

        return GeoPoint(DEFAULT_LAT, DEFAULT_LON, DEFAULT_CITY_NAME)
    }

    @SuppressLint("MissingPermission")
    private fun getLastKnownCoarseLocation(): Location? {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return null

        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
            LocationManager.GPS_PROVIDER
        )
        return providers.mapNotNull { provider ->
            runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }
    }

    @Suppress("DEPRECATION")
    private fun reverseGeocodeCity(lat: Double, lon: Double): String? {
        return runCatching {
            if (!Geocoder.isPresent()) return null
            val geocoder = Geocoder(context, Locale.getDefault())
            val results = geocoder.getFromLocation(lat, lon, 1)
            val address = results?.firstOrNull() ?: return null
            val city = address.locality ?: address.subAdminArea ?: address.adminArea
            val country = address.countryName
            when {
                !city.isNullOrBlank() && !country.isNullOrBlank() -> "$city, $country"
                !city.isNullOrBlank() -> city
                else -> null
            }
        }.getOrNull()
    }

    private fun geocodeCity(query: String): GeoPoint? {
        return runCatching {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = "https://geocoding-api.open-meteo.com/v1/search" +
                "?name=$encoded&count=1&language=en&format=json"
            val json = JSONObject(httpGet(url))
            val results = json.optJSONArray("results") ?: return null
            if (results.length() == 0) return null
            val item = results.getJSONObject(0)
            val name = item.optString("name", query)
            val country = item.optString("country", "")
            val display = if (country.isNotBlank()) "$name, $country" else name
            GeoPoint(
                latitude = item.getDouble("latitude"),
                longitude = item.getDouble("longitude"),
                displayName = display
            )
        }.getOrNull()
    }

    private fun httpGet(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8_000
            readTimeout = 8_000
            setRequestProperty("Accept", "application/json")
        }
        return try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream.bufferedReader().use { it.readText() }
            if (code !in 200..299) {
                error("HTTP $code: $text")
            }
            text
        } finally {
            conn.disconnect()
        }
    }

    private fun mapWmoCode(code: Int, isDay: Boolean): Pair<WeatherCondition, String> {
        return when (code) {
            0 -> if (isDay) WeatherCondition.CLEAR_DAY to "Clear Sky"
            else WeatherCondition.CLEAR_NIGHT to "Clear Night"
            1, 2 -> WeatherCondition.PARTLY_CLOUDY to if (isDay) "Partly Cloudy" else "Cloudy Night"
            3 -> WeatherCondition.CLOUDY to "Overcast"
            45, 48 -> WeatherCondition.FOG to "Haze"
            51, 53, 55, 56, 57 -> WeatherCondition.RAIN to "Drizzle"
            61, 63, 65, 66, 67 -> WeatherCondition.RAIN to "Rain"
            71, 73, 75, 77, 85, 86 -> WeatherCondition.SNOW to "Snow"
            80, 81, 82 -> WeatherCondition.RAIN to "Showers"
            95, 96, 99 -> WeatherCondition.STORM to "Thunderstorm"
            else -> WeatherCondition.CLOUDY to "Cloudy"
        }
    }

    private companion object {
        const val DEFAULT_CITY_NAME = "Bhopal, India"
        const val DEFAULT_LAT = 23.2599
        const val DEFAULT_LON = 77.4126
    }
}
