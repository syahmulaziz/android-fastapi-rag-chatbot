
package com.example.gdipinternshipchatbot

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Replace with your laptop's actual Wi-Fi IPv4 address
    private const val BASE_URL = "http://172.20.10.2:8000/"

    // Configure HTTP timeouts for slower LLM responses
    private val okHttpClient = OkHttpClient.Builder()

        // Maximum time to establish a connection
        .connectTimeout(15, TimeUnit.SECONDS)

        // Wait up to 120 seconds for response data
        .readTimeout(120, TimeUnit.SECONDS)

        // Maximum time to send the request
        .writeTimeout(30, TimeUnit.SECONDS)

        // Maximum duration of the entire request
        .callTimeout(150, TimeUnit.SECONDS)

        .build()

    // Create Retrofit client using our custom OkHttp settings
    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
