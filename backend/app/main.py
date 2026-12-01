from contextlib import asynccontextmanager
from fastapi import FastAPI
from app.api.transactions import router as transactions_router
from app.core.config import APP_TITLE
from app.db import Base, engine
from app import models  # noqa: F401 - register ORM metadata

@asynccontextmanager
async def lifespan(app: FastAPI):
    Base.metadata.create_all(bind=engine)
    yield

app = FastAPI(title=APP_TITLE, version="0.1.0", lifespan=lifespan)
app.include_router(transactions_router)

@app.get("/health", tags=["health"])
def health():
    return {"status": "ok", "mode": "local-development", "currency": "INR"}
