# Security plan and current limitations

## Current scaffold status

This initial scaffold does **not** yet encrypt the Room database, implement biometric/PIN locking, or provide encrypted backups. Do not enter real financial data until those controls are implemented and tested. Android backup is disabled in the manifest. The optional Python API is for local development only and should remain bound to 127.0.0.1.

## Required before production use

1. Generate a random database encryption key on-device and protect its wrapping key with Android Keystore.
2. Use a maintained SQLCipher-compatible Room integration; verify key loss/recovery behavior and migration handling.
3. Gate app access with BiometricPrompt plus a secure device-credential fallback; define inactivity timeout and background-screen protection.
4. Redact all financial values from logs, analytics, notifications, and crash reports.
5. Implement encrypted export/import with authenticated encryption, versioned format, integrity checks, and explicit user confirmation.
6. Add tests for lockout, key invalidation, backup restore, database migrations, and app lifecycle edge cases.
7. Review dependency updates and run static analysis before releases.

Never collect/store UPI PINs, card CVVs, OTPs, bank passwords, or internet-banking credentials.
