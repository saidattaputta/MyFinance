from datetime import datetime
from typing import Literal
from pydantic import BaseModel, ConfigDict, Field, field_validator

class TransactionCreate(BaseModel):
    kind: Literal["income", "expense", "transfer"]
    amount_paise: int = Field(gt=0, le=10**14)
    currency: Literal["INR"] = "INR"
    category: str = Field(min_length=1, max_length=60)
    account: str = Field(min_length=1, max_length=80)
    description: str = Field(default="", max_length=180)
    notes: str = Field(default="", max_length=2000)
    occurred_at: datetime | None = None

    @field_validator("category", "account")
    @classmethod
    def strip_required_text(cls, value: str) -> str:
        value = value.strip()
        if not value:
            raise ValueError("must not be blank")
        return value

class TransactionRead(BaseModel):
    model_config = ConfigDict(from_attributes=True)
    id: int
    kind: str
    amount_paise: int
    currency: str
    category: str
    account: str
    description: str
    notes: str
    occurred_at: datetime
