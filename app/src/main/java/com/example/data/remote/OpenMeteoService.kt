package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class OpenMeteoAqiResponse(
    val current: CurrentAqiDto? = null,
    val hourly: HourlyAqiDto? = null
)

@JsonClass(generateAdapter = true)
data class CurrentAqiDto(
    val time: String? = null,
    @Json(name = "pm2_5") val pm25: Double? = null,
    @Json(name = "pm10") val pm10: Double? = null,
    @Json(name = "us_aqi") val usAqi: Int? = null,
    @Json(name = "european_aqi") val europeanAqi: Int? = null
)

@JsonClass(generateAdapter = true)
data class HourlyAqiDto(
    val time: List<String> = emptyList(),
    @Json(name = "us_aqi") val usAqi: List<Int?> = emptyList(),
    @Json(name = "pm2_5") val pm25: List<Double?> = emptyList()
)

@JsonClass(generateAdapter = true)
data class OpenMeteoWeatherResponse(
    val current: CurrentWeatherDto? = null
)

@JsonClass(generateAdapter = true)
data class CurrentWeatherDto(
    val time: String? = null,
    @Json(name = "temperature_2m") val temperature2m: Double? = null,
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: Int? = null
)

interface OpenMeteoAqiApi {
    @GET("v1/air-quality")
    suspend fun getAirQuality(
        @Query("latitude") latitude: Double = 29.3956,
        @Query("longitude") longitude: Double = 71.6836,
        @Query("current") current: String = "pm2_5,pm10,us_aqi,european_aqi",
        @Query("hourly") hourly: String = "pm2_5,us_aqi",
        @Query("timezone") timezone: String = "Asia/Karachi",
        @Query("forecast_days") forecastDays: Int = 1
    ): OpenMeteoAqiResponse
}

interface OpenMeteoWeatherApi {
    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double = 29.3956,
        @Query("longitude") longitude: Double = 71.6836,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m",
        @Query("timezone") timezone: String = "Asia/Karachi"
    ): OpenMeteoWeatherResponse
}
