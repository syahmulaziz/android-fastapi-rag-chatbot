# Android FastAPI RAG Chatbot

An end-to-end Android AI chatbot built with **Kotlin, XML layouts, Retrofit, FastAPI, JWT authentication, ChromaDB, and Ollama**.

The application allows users to log in securely through a JWT-protected backend and ask questions about an internship programme. Answers are generated using Retrieval-Augmented Generation (RAG) with information retrieved from a local knowledge base.

## Features

- Android application developed using Kotlin and traditional XML layouts
- REST API integration using Retrofit
- JWT-based authentication and protected chatbot endpoint
- PDF and TXT document ingestion
- Text chunking and vector embedding generation
- Persistent vector storage using ChromaDB
- Semantic similarity search
- Local LLM inference using Ollama
- Handling of unsupported questions and network errors

## Technology Stack

| Component | Technology |
|---|---|
| Mobile application | Android, Kotlin, XML |
| HTTP client | Retrofit, OkHttp |
| Backend | Python, FastAPI |
| Authentication | JWT (PyJWT) |
| Vector database | ChromaDB |
| Embedding model | nomic-embed-text |
| Language model | qwen3:4b |
| LLM runtime | Ollama |
| Document processing | pypdf |

## System Architecture

```text
Android Application
       |
       | Retrofit HTTP requests
       v
FastAPI Backend
       |
       +---- POST /login
       |        |
       |        +---- JWT generation
       |
       +---- POST /chat
                |
                +---- JWT verification
                |
                +---- Question embedding (Ollama)
                |
                +---- ChromaDB similarity search
                |
                +---- Retrieved document context
                |
                +---- Ollama answer generation
                |
                v
          JSON response
                |
                v
        Android Application
```

## Project Structure

```text
android-fastapi-rag-chatbot/
├── android/             # Android Studio project
├── backend/
│   ├── documents/       # Sample knowledge source
│   ├── main.py          # RAG and ChromaDB implementation
│   ├── api.py           # FastAPI and JWT authentication
│   ├── requirements.txt
│   └── .env.example
├── screenshots/
├── .gitignore
└── README.md
```

## Backend Setup

### 1. Install Python dependencies

From the `backend` directory:

```bash
python -m venv .venv
```

Activate the virtual environment and install dependencies:

```bash
python -m pip install -r requirements.txt
```

### 2. Prepare Ollama

Install Ollama and download the required models:

```bash
ollama pull qwen3:4b
ollama pull nomic-embed-text
```

Ensure the Ollama server is running on `localhost:11434`.

### 3. Configure environment variables

Copy `.env.example` to `.env` and configure:

```dotenv
JWT_SECRET=replace-with-a-secure-random-secret
DEMO_USERNAME=student
DEMO_PASSWORD=replace-with-a-demo-password
```

Generate a signing secret with:

```bash
python -c "import secrets; print(secrets.token_hex(32))"
```

Never commit actual credentials to GitHub.

### 4. Prepare the knowledge base

Place supported PDF or TXT files inside `backend/documents/`.

A fictional internship knowledge document is provided for demonstration.

### 5. Start FastAPI

```bash
python -m uvicorn api:app --host 127.0.0.1 --port 8000
```

Open the interactive API documentation:

`http://127.0.0.1:8000/docs`

The backend creates document embeddings and populates ChromaDB during startup.

## API Endpoints

| Method | Endpoint | Description | Authentication |
|---|---|---|---|
| GET | `/` | Backend health check | No |
| POST | `/login` | Authenticate and obtain JWT | No |
| POST | `/chat` | Ask a RAG chatbot question | Bearer JWT |

### Login example

Request:

```json
{
  "username": "student",
  "password": "your-configured-password"
}
```

Successful response contains an `access_token` and `token_type`.

### Chat example

Send a POST request to `/chat` with:

```text
Authorization: Bearer <access_token>
```

Request body:

```json
{
  "question": "How long is the internship?"
}
```

The response contains the question, generated answer, and authenticated username.

## Android Setup

1. Open the `android` directory in Android Studio.
2. Sync the Gradle project.
3. Configure the backend URL in `RetrofitClient.kt`.
4. Connect a physical Android device with USB debugging enabled.
5. Build and run the application.
6. Log in using the configured demonstration credentials.
7. Ask an internship-related question.

For a physical Android device connected through the same trusted Wi-Fi network, use the backend computer's local IPv4 address and start Uvicorn on `0.0.0.0`.

Alternatively, use USB debugging with `adb reverse tcp:8000 tcp:8000` and configure the Android client to connect to `http://127.0.0.1:8000/`.

The demonstration uses HTTP for local development only. Production deployments require HTTPS.

## Functional Testing

Seven manual test scenarios were completed successfully:

| Test | Result |
|---|---|
| Valid login | Passed |
| Invalid login | Passed |
| Relevant RAG question | Passed |
| Unsupported question | Passed |
| Expired or invalid JWT | Passed |
| Logout | Passed |
| Backend unavailable | Passed |

These are manual functional tests, not a comprehensive automated security or reliability assessment.

## Screenshots

Screenshots of the Android login screen, chatbot responses, FastAPI documentation, and retrieved ChromaDB records can be added to the `screenshots` directory.

## Current Limitations

- Authentication uses one environment-configured demonstration user.
- Passwords are not managed through a user database.
- JWT logout clears the client-side token but does not revoke it server-side.
- ChromaDB embeddings are regenerated at backend startup.
- Retrieval does not currently enforce a relevance threshold.
- The Android backend URL is configured manually.
- Local HTTP is used for demonstration.
- LLM responses may be inaccurate and should be checked against source documents.

## Future Improvements

- Add automated tests using pytest.
- Implement incremental document indexing.
- Improve retrieval relevance filtering.
- Return source references with chatbot answers.
- Add configurable backend environments.
- Implement production-grade authentication and HTTPS.
- Improve Android UI and session management.

## Development Background

This project was developed as part of an AI application development and integration learning workshop.

It demonstrates how mobile applications can integrate with Python-based LLM services using REST APIs, JWT authentication, and retrieval-augmented generation.

The public sample knowledge base contains fictional information and does not represent official university internship policies.

## Disclaimer

This is an educational demonstration project and is not intended for production deployment without additional security, reliability, and privacy improvements.