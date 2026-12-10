package com.example.gdipinternshipchatbot

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface ApiService {

    // Send username/password and receive a JWT
    // suspend - Supports asynchronous network calls
    @POST("login")
    suspend fun login(
        @Body request: LoginRequest //Converts a Kotlin object into JSON
    ): Response<LoginResponse>

    // Send a question with a Bearer JWT
    @POST("chat")
    suspend fun chat(
        @Header("Authorization") token: String, //Adds an HTTP header
        @Body request: ChatRequest
    ): Response<ChatResponse>
}
