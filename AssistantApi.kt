package com.agricultureai.app.data
import com.agricultureai.app.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

data class ChatRequest(
    val message: String,
    val countryCode: String = "KE",
    val locale: String = "en-KE",
    val currency: String = "KES"
)
data class ChatResponse(val answer: String, val mode: String, val disclaimer: String)

interface AssistantApi {
    @POST("v1/chat")
    suspend fun chat(@Body request: ChatRequest): ChatResponse
}
object ApiProvider {
    val assistant: AssistantApi by lazy {
        Retrofit.Builder().baseUrl(BuildConfig.API_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(AssistantApi::class.java)
    }
}
