/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 * Contact / WhatsApp: +20 101 958 4594 | Email: yousefzaky25@outlook.com
 * Unauthorized copying, modification, or redistribution is strictly prohibited.
 */

package com.youssefreda.mihwar.data.cloud

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.youssefreda.mihwar.BuildConfig
import java.util.Locale
import kotlinx.coroutines.tasks.await

/**
 * Zero-cost identity & owner user-count manager:
 * - Uses Base Firebase Auth (Spark Plan — DO NOT upgrade to Identity Platform).
 * - Uses Jetpack Credential Manager for Google Sign-In.
 * - Writes ONLY minimal metadata to Firestore (`users/{uid}`) and increments
 *   `stats/overview.totalUsers` atomically on a user's first-ever sign-in.
 * - Gracefully no-ops when google-services.json is absent.
 */
object GoogleAuthAndStatsManager {

    private const val COLLECTION_USERS = "users"
    private const val COLLECTION_STATS = "stats"
    private const val DOC_OVERVIEW = "overview"

    fun isFirebaseConfigured(context: Context): Boolean =
        runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

    fun getCurrentUser(context: Context): CloudUser? {
        if (!isFirebaseConfigured(context)) return null
        val user = FirebaseAuth.getInstance().currentUser ?: return null
        val email = user.email ?: return null
        return CloudUser(
            uid = user.uid,
            email = email,
            isEmailVerified = user.isEmailVerified,
            displayName = user.displayName
        )
    }

    suspend fun signInWithGoogle(context: Context): Result<CloudUser> = runCatching {
        val isArabic = Locale.getDefault().language.startsWith("ar")
        check(isFirebaseConfigured(context)) {
            if (isArabic) {
                "المزامنة السحابية عبر Google غير مفعّلة في هذه النسخة التجريبية. يمكنك الاستمرار في استخدام التطبيق محلياً بنسبة 100%."
            } else {
                "Google Cloud Sync is not enabled in this preview build. You can continue using Mihwar 100% offline."
            }
        }

        val webClientIdRes = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName
        )
        check(webClientIdRes != 0) {
            if (isArabic) {
                "إعدادات تسجيل الدخول عبر Google غير مكتملة في هذه النسخة. يعمل التطبيق محلياً دون انقطاع."
            } else {
                "Google Sign-In configuration is incomplete in this build. Local offline use continues normally."
            }
        }
        val serverClientId = context.getString(webClientIdRes)

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(serverClientId)
            .setAutoSelectEnabled(true)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val credentialManager = CredentialManager.create(context)
        val result = credentialManager.getCredential(context = context, request = request)
        val cred = result.credential
        check(cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            "Unexpected credential type returned."
        }

        val googleIdToken = GoogleIdTokenCredential.createFrom(cred.data).idToken
        val firebaseCred = GoogleAuthProvider.getCredential(googleIdToken, null)
        val authResult = FirebaseAuth.getInstance().signInWithCredential(firebaseCred).await()
        val fbUser = authResult.user ?: error("Firebase sign-in returned null user.")

        val cloudUser = CloudUser(
            uid = fbUser.uid,
            email = fbUser.email.orEmpty(),
            isEmailVerified = fbUser.isEmailVerified,
            displayName = fbUser.displayName
        )
        registerOrPingUser(cloudUser)
        cloudUser
    }

    fun signOut(context: Context) {
        if (!isFirebaseConfigured(context)) return
        runCatching { FirebaseAuth.getInstance().signOut() }
    }

    /**
     * Creates `users/{uid}` and atomically increments `stats/overview.totalUsers` by +1
     * ONLY on a user's first-ever Google Sign-In. Subsequent launches only update
     * `lastSeenAt` and `appVersion`.
     */
    suspend fun registerOrPingUser(user: CloudUser) {
        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection(COLLECTION_USERS).document(user.uid)
        val statsRef = db.collection(COLLECTION_STATS).document(DOC_OVERVIEW)
        val nowMs = System.currentTimeMillis()
        val lang = Locale.getDefault().language.ifBlank { "ar" }.take(8)

        runCatching {
            val snap = userRef.get().await()
            if (!snap.exists()) {
                val batch = db.batch()
                batch.set(
                    userRef,
                    mapOf(
                        "email" to user.email,
                        "createdAt" to nowMs,
                        "lastSeenAt" to nowMs,
                        "appVersion" to BuildConfig.VERSION_NAME,
                        "deviceLang" to lang
                    )
                )
                batch.update(statsRef, "totalUsers", FieldValue.increment(1L))
                batch.commit().await()
            } else {
                userRef.update(
                    mapOf(
                        "lastSeenAt" to nowMs,
                        "appVersion" to BuildConfig.VERSION_NAME,
                        "deviceLang" to lang
                    )
                ).await()
            }
        }
    }

    suspend fun pingUserIfDue(context: Context, lastPingMs: Long): Long {
        val user = getCurrentUser(context) ?: return lastPingMs
        val twentyFourHours = 24L * 60L * 60L * 1000L
        val now = System.currentTimeMillis()
        if (now - lastPingMs < twentyFourHours) return lastPingMs
        registerOrPingUser(user)
        return now
    }

    /**
     * Reads `stats/overview` (just 1 Firestore read!) plus optional preview of recent 25 sign-ins.
     * Enforced server-side by firestore.rules to verified owner `yousefzaky25@gmail.com`.
     */
    suspend fun fetchOwnerStats(context: Context, includeRecent: Boolean = true): Result<OwnerStats> =
        runCatching {
            check(isFirebaseConfigured(context)) { "Firebase not configured." }
            val user = getCurrentUser(context)
            check(user?.isOwner == true) { "Owner privileges required." }

            val db = FirebaseFirestore.getInstance()
            val overviewDoc = db.collection(COLLECTION_STATS).document(DOC_OVERVIEW).get().await()
            val total = overviewDoc.getLong("totalUsers") ?: 0L

            val recent = if (includeRecent) {
                runCatching {
                    val q = db.collection(COLLECTION_USERS)
                        .orderBy("lastSeenAt", Query.Direction.DESCENDING)
                        .limit(25)
                        .get()
                        .await()
                    q.documents.map { doc ->
                        RecentUserEntry(
                            uid = doc.id,
                            email = doc.getString("email").orEmpty(),
                            appVersion = doc.getString("appVersion").orEmpty(),
                            deviceLang = doc.getString("deviceLang").orEmpty(),
                            lastSeenAtMs = doc.getLong("lastSeenAt") ?: 0L
                        )
                    }
                }.getOrDefault(emptyList())
            } else {
                emptyList()
            }

            OwnerStats(totalUsers = total, recentUsers = recent)
        }
}
