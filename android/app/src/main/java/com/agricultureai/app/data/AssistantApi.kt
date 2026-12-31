package com.agricultureai.app.data

import com.agricultureai.app.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

data class ChatTurn(
    val role: String,
    val content: String
)

data class ChatRequest(
    val message: String,
    val countryCode: String = "KE",
    val locale: String = "en-KE",
    val currency: String = "KES",
    val history: List<ChatTurn> = emptyList()
)

data class ChatResponse(
    val answer: String,
    val mode: String,
    val disclaimer: String
)

data class WeatherResponse(
    val location: String,
    val temperature_c: Double,
    val apparent_temperature_c: Double,
    val humidity_percent: Int,
    val precipitation_mm: Double,
    val wind_speed_kmh: Double,
    val weather_code: Int,
    val observed_at: String,
    val source: String
)

data class MarketStatusResponse(
    val available: Boolean,
    val source: String?,
    val message: String
)

interface AssistantApi {

    @POST("v1/chat")
    suspend fun chat(
        @Body request: ChatRequest
    ): ChatResponse

    @GET("v1/weather")
    suspend fun weather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("location") location: String
    ): WeatherResponse

    @GET("v1/markets")
    suspend fun markets(): MarketStatusResponse
}

object ApiProvider {

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val assistant: AssistantApi by lazy {
        retrofit.create(AssistantApi::class.java)
    }
}
