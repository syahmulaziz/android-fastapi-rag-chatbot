
import os
import secrets
from datetime import datetime, timedelta, timezone
from contextlib import asynccontextmanager

import jwt
from jwt import InvalidTokenError

from fastapi import FastAPI, Depends, HTTPException
from fastapi.security import HTTPBearer, HTTPAuthorizationCredentials
from pydantic import BaseModel, Field

from main import ingest_documents, ask

from dotenv import load_dotenv
from pathlib import Path

# Load environment variables from .env
load_dotenv(Path(__file__).parent / ".env")


# STEP 1: Read authentication settings
SECRET_KEY = os.environ["JWT_SECRET"]
DEMO_USERNAME = os.environ["DEMO_USERNAME"]
DEMO_PASSWORD = os.environ["DEMO_PASSWORD"]

ALGORITHM = "HS256"
TOKEN_MINUTES = 30

# Read Bearer tokens from the Authorization header
bearer = HTTPBearer(auto_error=False)


# STEP 2: Load ChromaDB when FastAPI starts
@asynccontextmanager
async def lifespan(app: FastAPI):
    app.state.collection = ingest_documents()
    yield


app = FastAPI(
    title="GDip SA Internship RAG API",
    version="2.0.0",
    lifespan=lifespan
)


# STEP 3: Define incoming JSON formats
class LoginRequest(BaseModel):
    username: str
    password: str


class QuestionRequest(BaseModel):
    question: str = Field(min_length=1)


# STEP 4: Generate a signed JWT
def create_token(username):
    now = datetime.now(timezone.utc)

    payload = {
        "sub": username,
        "iat": now,
        "exp": now + timedelta(minutes=TOKEN_MINUTES)
    }

    return jwt.encode(
        payload,
        SECRET_KEY,
        algorithm=ALGORITHM
    )


# STEP 5: Verify the JWT for protected routes
def verify_token(
    credentials: HTTPAuthorizationCredentials | None = Depends(bearer)
):
    if credentials is None:
        raise HTTPException(
            status_code=401,
            detail="Missing authentication token"
        )

    try:
        payload = jwt.decode(
            credentials.credentials,
            SECRET_KEY,
            algorithms=[ALGORITHM],
            options={"require": ["sub", "iat", "exp"]}
        )

        if payload.get("sub") != DEMO_USERNAME:
            raise InvalidTokenError("Unknown user")

        return payload["sub"]

    except InvalidTokenError:
        raise HTTPException(
            status_code=401,
            detail="Invalid or expired token"
        )


# STEP 6: Public health-check endpoint
@app.get("/")
def home():
    return {"status": "running"}


# STEP 7: Public login endpoint
@app.post("/login")
def login(request: LoginRequest):

    valid_username = secrets.compare_digest(
        request.username, DEMO_USERNAME
    )

    valid_password = secrets.compare_digest(
        request.password, DEMO_PASSWORD
    )

    if not (valid_username and valid_password):
        raise HTTPException(
            status_code=401,
            detail="Invalid credentials"
        )

    return {
        "access_token": create_token(request.username),
        "token_type": "bearer"
    }


# STEP 8: Protected RAG chatbot endpoint
@app.post("/chat")
def chat(
    request: QuestionRequest,
    username: str = Depends(verify_token)
):
    answer_text = ask(
        request.question,
        app.state.collection
    )

    return {
        "question": request.question,
        "answer": answer_text,
        "user": username
    }
