# Firebase & Zero-Cost Cloud Sync Setup — مِحْوَر (Mihwar v1.1.0)

> **Architecture Goal:** **$0/month forever** at high scale using:
> - **Base Firebase Authentication (Spark Plan)** for Google Sign-In (DO **NOT** upgrade to Identity Platform).
> - **Google Drive `appDataFolder` API** to store each user's JSON backup inside **their own hidden Drive storage** ($0 cost to developer).
> - **Cloud Firestore (Spark Plan)** solely for minimal user metadata (`users/{uid}`) and a single atomic counter document (`stats/overview.totalUsers`) visible only to `yousefzaky25@gmail.com`.
> - **NO** Firebase Analytics, **NO** AdMob, **NO** Crashlytics.

---

## 1. Create / Configure Firebase Project
1. Go to [Firebase Console](https://console.firebase.google.com/) and create a project (e.g., `mihwar-app`) on the **Spark (Free)** plan.
2. **Stay on Base Firebase Auth:** Go to **Authentication → Sign-in method → Google → Enable**.
   - **DO NOT** click "Upgrade to Firebase Authentication with Identity Platform".
3. Add an **Android App** with package name:
   - Production: `com.youssefreda.mihwar`
   - Debug (optional): `com.youssefreda.mihwar.debug`
4. Add both your **Debug** and **Release** `SHA-1` & `SHA-256` fingerprints:
   ```bash
   keytool -list -v -keystore release.jks -alias <YOUR_ALIAS>
   ```
5. Download `google-services.json`.

## 2. Store `google-services.json` Safely in GitHub Secrets
**Never commit `google-services.json` to Git!**
1. Base64-encode it locally:
   ```bash
   base64 -w 0 google-services.json
   ```
2. Add it to GitHub: **Repository Settings → Secrets and variables → Actions → New repository secret**:
   - Name: `GOOGLE_SERVICES_JSON_BASE64`
   - Value: the base64 output.
3. `.github/workflows/android-build.yml` automatically decodes it during CI builds and applies the `com.google.gms.google-services` plugin only when the file is present.

## 3. Enable Google Drive API (for `appDataFolder` Sync)
1. Open Google Cloud Console for the same Firebase project.
2. Go to **APIs & Services → Library → Google Drive API → Enable**.
3. Configure the **OAuth Consent Screen** and add the minimal non-sensitive scope:
   - `https://www.googleapis.com/auth/drive.appdata`

## 4. Deploy Firestore Security Rules
1. Create a Cloud Firestore database on **Spark Plan** (e.g., region `eur3` or `nam5`).
2. Deploy the hardened `firestore.rules` from the repository root:
   ```bash
   firebase deploy --only firestore:rules
   ```
3. Initialize `stats/overview` manually once (or sign in once as `yousefzaky25@gmail.com` inside the app):
   - Document path: `stats/overview`
   - Field: `totalUsers` (number) = `0`

## 5. Dual-Repo Releases Secret (`RELEASES_TOKEN`)
1. Create a public repo named `YoussefRIsmail/mihwar-releases`.
2. Create a Fine-Grained Personal Access Token scoped **only** to `YoussefRIsmail/mihwar-releases` with **Contents: Read & Write**.
3. Save it in `mihwar-source` Secrets as `RELEASES_TOKEN`.
4. Push a git tag (e.g. `git tag v1.1.0 && git push origin v1.1.0`) to build, hash, and publish the release APK + `SHA256SUMS.txt` with `SHA256:` embedded in the release notes.

---

**Copyright © 2026 Eng. Youssef Reda — All Rights Reserved.**  
Contact / WhatsApp: `+20 101 958 4594` | Email: `yousefzaky25@outlook.com`
