package com.app.lifequest.data.dto.remote.network

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import org.json.JSONObject
import java.util.UUID

/**
 * Stores the access token encrypted with an AES key held by Android Keystore.
 * The key is non-exportable and never written to app preferences.
 */
object TokenStorage {
    data class SessionSnapshot(val userId: String, val accessToken: String)

    private const val PREFS_NAME = "lifequest_secure_session"
    private const val TOKEN_KEY = "encrypted_access_token"
    private const val IV_KEY = "token_iv"
    private const val KEY_ALIAS = "lifequest_access_token_key"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"

    @Volatile
    private var preferences: android.content.SharedPreferences? = null

    fun initialize(context: Context) {
        preferences = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    @Synchronized
    fun saveAccessToken(token: String, userId: String) {
        require(token.isNotBlank()) { "Access token cannot be blank" }
        val prefs = requirePreferences()
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val encrypted = cipher.doFinal(token.toByteArray(Charsets.UTF_8))
        prefs.edit()
            .putString(TOKEN_KEY, Base64.encodeToString(encrypted, Base64.NO_WRAP))
            .putString(IV_KEY, Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .putString("session_user_id", userId)
            .apply()
    }

    @Synchronized
    fun getAccessToken(): String? {
        val prefs = preferences ?: return null
        val encryptedValue = prefs.getString(TOKEN_KEY, null) ?: return null
        val ivValue = prefs.getString(IV_KEY, null) ?: return null
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            val iv = Base64.decode(ivValue, Base64.NO_WRAP)
            val encrypted = Base64.decode(encryptedValue, Base64.NO_WRAP)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(encrypted), Charsets.UTF_8)
        } catch (_: Exception) {
            clear()
            null
        }
    }

    @Synchronized
    fun getUserId(): String? {
        val prefs = preferences ?: return null
        prefs.getString("session_user_id", null)?.takeIf { it.isNotBlank() }?.let { return it }

        // Older installs stored the encrypted JWT before session_user_id was introduced.
        // Recover its UUID subject locally so existing signed-in users keep working.
        val token = getAccessToken() ?: return null
        val payload = token.split('.').getOrNull(1) ?: return null
        val subject = runCatching {
            val decoded = String(
                Base64.decode(payload, Base64.URL_SAFE or Base64.NO_WRAP),
                Charsets.UTF_8
            )
            JSONObject(decoded).optString("sub").takeIf { it.isNotBlank() }
        }.getOrNull() ?: return null
        val userId = runCatching { UUID.fromString(subject).toString() }.getOrNull() ?: return null

        prefs.edit().putString("session_user_id", userId).apply()
        return userId
    }

    @Synchronized
    fun getSessionSnapshot(): SessionSnapshot? {
        val token = getAccessToken() ?: return null
        val userId = getUserId() ?: return null
        return SessionSnapshot(userId, token)
    }

    @Synchronized
    fun clear() {
        preferences?.edit()?.remove(TOKEN_KEY)?.remove(IV_KEY)?.remove("session_user_id")?.apply()
    }

    private fun requirePreferences(): android.content.SharedPreferences =
        checkNotNull(preferences) { "TokenStorage.initialize(context) must be called first" }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }
}