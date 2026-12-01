# MyFinance — Android personal finance tracker

MyFinance is an offline-first Android app for manually tracking personal finances in INR.

## Features in this build
- Income, expense and transfer entries with amount, category, account, date and notes.
- Transaction list, search, type filters and delete.
- Manual account balances for cash, bank and wallet accounts.
- Debt and receivable tracking with original and remaining amounts and due date.
- Investment portfolio with invested amount, current valuation, units and gain/loss.
- Monthly category budgets with progress against recorded expenses.
- Overview with income, expenses, monthly spending, investment value and estimated net worth.
- Local SQLCipher database; random database passphrase wrapped using Android Keystore.
- Biometric/device-credential prompt on devices that support it.
- No analytics, cloud sync, bank integration or financial credentials.

## Build
Open the android/ folder in Android Studio (JDK 17). Allow Gradle sync, then run the app or choose Build > Build APK(s).

A GitHub Actions workflow builds a debug APK on pushes to Android source and publishes it as a prerelease. See https://github.com/saidattaputta/MyFinance/actions and https://github.com/saidattaputta/MyFinance/releases.

## Data and accounting notes
All monetary values are stored as integer paise (₹1 = 100 paise). Investment values are manually entered; there is no live market feed. Account balances are manually entered and are not automatically reconciled with transactions. Transfers are recorded separately and excluded from income/expense totals. Estimated net worth uses account balances + investment current values + receivables − debts owed.

## Important limitations
- This is an initial usable release, not audited financial software.
- Encrypted export/import and device migration are not yet implemented. Uninstalling or losing the device may permanently lose local records.
- Transaction edits, recurring transactions, scheduled loan amortization, automatic account reconciliation, charts, CSV/PDF reports, multi-currency, and cloud sync are not included.
- Authentication falls back on devices without supported biometrics/device credentials. The current prompt is not a substitute for a security audit.
- Test on a spare device with dummy data before relying on it. Keep the device OS updated and use a strong screen lock.

Never enter bank passwords, UPI PINs, card CVVs, OTPs or internet-banking credentials.
