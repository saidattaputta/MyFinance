from fastapi.testclient import TestClient
from app.main import app

def test_create_and_list_transaction():
    with TestClient(app) as client:
        response = client.post("/transactions", json={
            "kind": "expense", "amount_paise": 12550, "category": "Food",
            "account": "Cash", "description": "Lunch", "currency": "INR"
        })
        assert response.status_code == 201
        created = response.json()
        assert created["amount_paise"] == 12550
        assert created["currency"] == "INR"
        listed = client.get("/transactions")
        assert listed.status_code == 200
        assert any(item["id"] == created["id"] for item in listed.json())

def test_rejects_zero_amount():
    with TestClient(app) as client:
        response = client.post("/transactions", json={
            "kind": "expense", "amount_paise": 0, "category": "Food", "account": "Cash"
        })
        assert response.status_code == 422
