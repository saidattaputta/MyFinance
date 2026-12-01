# MyFinance

Private, local-first personal finance tracker for Android. Default currency: INR (₹).

## Current status

This repository scaffold contains an Android/Kotlin application foundation and an optional Python/FastAPI development API. The Android app is intended to remain usable offline; the API is not required for daily use. No bank credentials or live banking integrations are included.

## Architecture

- Android: Kotlin, Jetpack Compose, Room, Android Keystore.
- Local data: Room/SQLite on-device. Amounts are stored as integer paise (`Long`) to avoid floating-point currency errors.
- Python: FastAPI + Pydantic + SQLAlchemy for local development, data validation, and future import/report workflows. It binds to `127.0.0.1` by default and is not exposed to the network.
- Tests: Pytest for backend domain rules; Android unit/instrumentation tests to be added alongside UI features.

## Security baseline

- Never store bank passwords, UPI PINs, card CVVs, OTPs, or internet-banking credentials.
- Keep financial data out of logs and crash reports.
- Use Android Keystore for cryptographic key material; do not hardcode keys.
- Configure encrypted Room storage before entering real financial data. The current Android database is a development scaffold and must not be treated as encrypted yet.
- Backups must be opt-in, encrypted, and user-controlled. No cloud sync is implemented.

## Run the Python development API

```bash
cd backend
python -m venv .venv
source .venv/bin/activate  # Windows: .venv\\Scripts\\activate
pip install -e '.[dev]'
uvicorn app.main:app --host 127.0.0.1 --port 8000
```

Open `http://127.0.0.1:8000/docs`. The API uses a local SQLite file under `backend/data/` and is not connected to any bank.

## Open Android project

Open the `android/` directory in Android Studio (current stable version with JDK 17 support). Let Gradle sync, then run the `app` configuration on an emulator or device. The current screen is a foundation; transaction, debt, and investment screens are staged for subsequent implementation.

## Roadmap

1. Transaction CRUD, accounts, transfers, and categories.
2. Debt/loan accounts and repayment schedule.
3. Investment holdings and manual valuation updates.
4. Budgets, recurring reminders, reports, and exports.
5. Database encryption, biometric app lock, encrypted export/restore, and security tests before real-world use.

## Data model rules

- All currency amounts use integer paise (₹1 = 100 paise).
- Transfers are represented distinctly from income/expense to avoid double-counting.
- Net worth = asset balances + investment market value + receivables - liabilities.
- Investment valuation is user-entered; no market data feed or trade execution exists.
