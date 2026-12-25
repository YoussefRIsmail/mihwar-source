# مِحْوَر | Mihwar

> **يومك على مساره.. وحياتك على محورها**  
> *Your day on track. Your life centered.*

**Mihwar (مِحْوَر)** is an independent, privacy-first, offline-first **Native Android application** (Kotlin + Jetpack Compose + Material 3) connecting **Long-Term Goals → Weekly Rhythm → Daily Execution → Monthly Insights** in one calm, Arabic-first (RTL) experience.

---

## Key Features | أبرز المزايا

- **اليوم (Today — Focus Hub):**
  - Dual **Gregorian & Hijri Date** calculated offline using `UmmAlQuraCalendar` with user-adjustable offset (`-2` to `+2` days).
  - **Active Focus Card** highlighting the current or next scheduled block with one-tap start/complete control.
  - **Quick-Check Timeline** grouped by Morning, Afternoon, Evening, and Untimed blocks.
  - **One-Tap Daily Task** creation (one-off today or promote to weekly recurring rhythm).
  - **Daily Reflection** collapsible note saved locally.
- **الأسبوع (Weekly Rhythm):**
  - Recurring weekly template with customizable week-start day (Saturday / Sunday / Monday).
  - **Day Focus Strip** & **Full Week Overview Grid**.
  - Move/duplicate tasks across days with instant **time conflict detection**.
  - Smart override dialog: edit *today only* or update the *weekly template*.
- **الشهر والتحليلات (Insights & Month):**
  - **Monthly Completion Ring Calendar** with dynamic completion arcs per day.
  - **Habit Consistency Cards**, current/longest streaks, and category completion rates.
  - Offline-computed **Smart Insights** (most productive weekday, frequently missed blocks).
  - Inspect past days and reflections.
- **الأهداف (Goals & Roadmap):**
  - 3-tier hierarchy: **Track (مسار)** → **Goal (هدف)** → **Milestones (مراحل)**.
  - Status groups: Active Focus (max 3 recommended), Upcoming, Deferred, Achieved.
  - Link milestones directly to recurring weekly tasks for automatic progress updates.
- **الإعدادات والملكية والتحديثات (Settings, Updates & About):**
  - Light / Dark / System theme (Warm Ivory & Slate / Obsidian & Mint).
  - Arabic (RTL default) & English (LTR) support.
  - Exact offline reminders (`AlarmManager`, reboot recovery, notification actions: Mark Done / Snooze 10m).
  - Versioned JSON Backup Export & Import (`schemaVersion: 1`) with preview validation.
  - Built-in **In-App Update Checker & Installer** powered by GitHub Releases (24h auto-check, manual check, changelog, progress bar, SHA-256 verification, skip version, and `[REQUIRED]` force-update support).
  - Dedicated **About & Ownership** card with direct Call, WhatsApp, and Email actions.

---

## Architecture & Tech Stack

- **Language:** Kotlin 2.0 (JVM 17)
- **UI:** Jetpack Compose + Material 3 + Navigation Compose
- **Local Persistence:** Room (SQLite) + DataStore Preferences
- **Serialization:** Kotlinx Serialization (`schemaVersion: 1` JSON backups)
- **Networking:** Minimal `HttpURLConnection` strictly for GitHub Releases update checks & APK downloads (zero ads, zero tracking, zero analytics)
- **Build & CI/CD:** GitHub Actions (`.github/workflows/android-build.yml`) with JDK 17, Gradle caching, unit tests, R8 obfuscation, signed APK support, and SHA-256 checksums.
- **SDK Targets:** `minSdk = 26` (Android 8.0), `targetSdk = 35`, `compileSdk = 35`.

---

## Building & Releasing via GitHub Actions

All compilation, testing, and APK generation run remotely on **GitHub Actions**:

1. **Optional Release Signing Secrets** (Repository Settings → Secrets and variables → Actions):
   - `KEYSTORE_BASE64` — Base64-encoded `.jks` keystore file
   - `KEYSTORE_PASSWORD` — Keystore password
   - `KEY_ALIAS` — Signing key alias
   - `KEY_PASSWORD` — Signing key password
2. **Optional Dual-Repo Publishing Secret:**
   - `RELEASES_TOKEN` — Fine-grained PAT with `Contents: Read & Write` on `YoussefRIsmail/mihwar-releases` so tagged releases automatically publish APKs + `SHA256SUMS.txt` to the public releases repo (which powers in-app updates while keeping source code private).
3. **Trigger a Build:**
   - Push to `main` (ignoring markdown/docs changes), push a tag like `v1.0.0`, or run manually from **Actions → Build & Release Mihwar APK → Run workflow**.

---

## Ownership & License

**Proprietary — All Rights Reserved © 2026 Eng. Youssef Reda.**  
See [LICENSE](LICENSE), [NOTICE](NOTICE), and [OWNERSHIP.md](OWNERSHIP.md).

- **Developer:** Eng. Youssef Reda
- **Phone / WhatsApp:** [+20 101 958 4594](https://wa.me/201019584594) (`01019584594`)
- **Email:** [yousefzaky25@outlook.com](mailto:yousefzaky25@outlook.com)
