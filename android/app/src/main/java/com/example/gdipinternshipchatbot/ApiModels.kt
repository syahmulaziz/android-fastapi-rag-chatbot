package com.example.gdipinternshipchatbot

// Data sent to POST /login
data class LoginRequest(
    val username: String,
    val password: String
)

// Data received after successful login
data class LoginResponse(
    val access_token: String,
    val token_type: String
)

// Data sent to POST /chat
data class ChatRequest(
    val question: String
)

// Data received from the RAG chatbot
data class ChatResponse(
    val question: String,
    val answer: String,
    val user: String
)
