from datetime import datetime, timezone
from fastapi import APIRouter, Depends, HTTPException, Query, status
from sqlalchemy import select
from sqlalchemy.orm import Session
from app.db import get_db
from app.models.transaction import Transaction
from app.schemas.transaction import TransactionCreate, TransactionRead

router = APIRouter(prefix="/transactions", tags=["transactions"])

@router.post("", response_model=TransactionRead, status_code=status.HTTP_201_CREATED)
def create_transaction(payload: TransactionCreate, db: Session = Depends(get_db)):
    values = payload.model_dump()
    occurred_at = values.pop("occurred_at")
    if occurred_at is not None and occurred_at.tzinfo is None:
        raise HTTPException(status_code=422, detail="occurred_at must include a timezone")
    row = Transaction(**values, occurred_at=occurred_at or datetime.now(timezone.utc))
    db.add(row)
    db.commit()
    db.refresh(row)
    return row

@router.get("", response_model=list[TransactionRead])
def list_transactions(limit: int = Query(100, ge=1, le=500), offset: int = Query(0, ge=0), db: Session = Depends(get_db)):
    statement = select(Transaction).order_by(Transaction.occurred_at.desc(), Transaction.id.desc()).limit(limit).offset(offset)
    return list(db.scalars(statement))

@router.delete("/{transaction_id}", status_code=status.HTTP_204_NO_CONTENT)
def delete_transaction(transaction_id: int, db: Session = Depends(get_db)):
    row = db.get(Transaction, transaction_id)
    if row is None:
        raise HTTPException(status_code=404, detail="Transaction not found")
    db.delete(row)
    db.commit()
