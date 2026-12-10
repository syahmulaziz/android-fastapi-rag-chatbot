
package com.example.gdipinternshipchatbot

import android.os.Bundle
import android.view.View
import android.widget.*
//import androidx.appcompat.app.AppCompatActivity
import androidx.activity.ComponentActivity

//perform network calls asynchronously without blocking the Android UI.
import androidx.lifecycle.lifecycleScope

import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    // JWT stored in memory for this workshop
    private var token: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Connect Kotlin variables to XML views
        val loginSection = findViewById<LinearLayout>(R.id.loginSection)
        val chatSection = findViewById<LinearLayout>(R.id.chatSection)

        val usernameInput = findViewById<EditText>(R.id.usernameInput)
        val passwordInput = findViewById<EditText>(R.id.passwordInput)
        val questionInput = findViewById<EditText>(R.id.questionInput)

        val answerText = findViewById<TextView>(R.id.answerText)
        val statusText = findViewById<TextView>(R.id.statusText)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        val loginButton = findViewById<Button>(R.id.loginButton)
        val askButton = findViewById<Button>(R.id.askButton)
        val logoutButton = findViewById<Button>(R.id.logoutButton)

        // STEP 1: Login and retrieve JWT
        loginButton.setOnClickListener {
            val username = usernameInput.text.toString()
            val password = passwordInput.text.toString()

            lifecycleScope.launch {
                progressBar.visibility = View.VISIBLE
                loginButton.isEnabled = false

                try {
                    val response = RetrofitClient.api.login(
                        LoginRequest(username, password)
                    )

                    if (response.isSuccessful) {
                        token = response.body()?.access_token

                        if (token != null) {
                            loginSection.visibility = View.GONE
                            chatSection.visibility = View.VISIBLE
                            statusText.text = "Login successful!"
                        } else {
                            statusText.text = "No token received"
                        }
                    } else {
                        statusText.text = "Login failed: ${response.code()}"
                    }

                } catch (e: Exception) {
                    statusText.text = "Connection error: ${e.message}"
                } finally {
                    progressBar.visibility = View.GONE
                    loginButton.isEnabled = true
                }
            }
        }

        // STEP 2: Ask the RAG chatbot using JWT
        askButton.setOnClickListener {
            val question = questionInput.text.toString()
            val currentToken = token ?: return@setOnClickListener

            if (question.isBlank()) {
                statusText.text = "Please enter a question."
                return@setOnClickListener
            }

            lifecycleScope.launch {
                progressBar.visibility = View.VISIBLE
                askButton.isEnabled = false

                try {
                    val response = RetrofitClient.api.chat(
                        "Bearer $currentToken",
                        ChatRequest(question)
                    )

                    if (response.isSuccessful) {
                        answerText.text = response.body()?.answer
                            ?: "No answer received"
                        statusText.text = "Success"
                    } else if (response.code() == 401) {
                        token = null
                        answerText.text = ""
                        passwordInput.text.clear()
                        chatSection.visibility = View.GONE
                        loginSection.visibility = View.VISIBLE
                        statusText.text = "Session expired. Log in again."
                    } else {
                        statusText.text = "API error: ${response.code()}"
                    }

                } catch (e: Exception) {
                    statusText.text = "Connection error: ${e.message}"
                } finally {
                    progressBar.visibility = View.GONE
                    askButton.isEnabled = true
                }
            }
        }

        // STEP 3: Logout and clear the session
        logoutButton.setOnClickListener {
            token = null
            passwordInput.text.clear()
            questionInput.text.clear()
            answerText.text = ""

            chatSection.visibility = View.GONE
            loginSection.visibility = View.VISIBLE
            statusText.text = "Logged out"
        }
    }
}
