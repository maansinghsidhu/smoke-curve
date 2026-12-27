# Privacy Policy — SmokeCurve

**Effective Date:** December 27, 2026  
**Publisher:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Support Contact:** maanindersinghsidhu@gmail.com  
**Online Policy URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#smoke-curve

## 1. Local-First Core Architecture
SmokeCurve operates offline by default. Your cook plans, probe checkpoints, cure batches, and smoker profiles are stored locally on your device using Android Room and DataStore Preferences. No account or internet connection is required to use core BBQ timeline, thermal curve, wood pairing, or cure calculation features.

## 2. Optional Cloud Sync & Authentication (Pro)
If you choose to sign in with Google in Settings to enable Pro multi-device sync:
- Authentication uses Google Credential Manager and a tenant-isolated Firebase Authentication instance (`smoke-curve-ainer`).
- Your synced cook logs, cure batches, and smoker profiles are stored under your private user ID (`/users/{uid}/...`) in Cloud Firestore (`smoke-curve`) and cannot be read by other users.
- You may sign out at any time or request account/data deletion via our published deletion page (`https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html`).

## 3. Optional AI Bark & Stall Analysis (Pro)
When you explicitly tap **Analyze Stall & Bark**, SmokeCurve sends your entered temperature/time telemetry and any photo you manually selected via Android Photo Picker to Google Gemini (`gemini-2.5-flash`) through Firebase AI Logic solely to return your cook recommendation. Photos are never scanned in the background.

## 4. Permissions & Billing
- `POST_NOTIFICATIONS`: Requested only when you enable the persistent live cook-stage notification.
- `INTERNET`: Used solely for optional Google Play Billing, optional Cloud Sync, and optional AI Bark analysis.
- Payments are processed securely by Google Play Billing; Northfield Software LTD never receives or stores credit card numbers.

## 5. Contact
Questions or data deletion requests: **maanindersinghsidhu@gmail.com**
