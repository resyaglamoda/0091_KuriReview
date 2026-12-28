package com.example.kurireview.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class TokenManager(context: Context) {

    private val preferences = context.applicationContext
        .getSharedPreferences(
            "kuri_secure_session",
            Context.MODE_PRIVATE
        )

    private val keyAlias = "kurireview_session_key"

    private val keyStore = KeyStore
        .getInstance("AndroidKeyStore")
        .apply { load(null) }

    data class SessionTokens(
        val accessToken: String,
        val refreshToken: String
    )

    @Synchronized
    private fun getSecretKey(): SecretKey {

        val existingKey = keyStore.getKey(
            keyAlias,
            null
        ) as? SecretKey

        if (existingKey != null) {
            return existingKey
        }

        val generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )

        val specification = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or
                KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(
                KeyProperties.ENCRYPTION_PADDING_NONE
            )
            .setKeySize(256)
            .build()

        generator.init(specification)

        return generator.generateKey()
    }

    private fun encrypt(value: String): String {

        val cipher = Cipher.getInstance(
            "AES/GCM/NoPadding"
        )

        cipher.init(
            Cipher.ENCRYPT_MODE,
            getSecretKey()
        )

        val encrypted = cipher.doFinal(
            value.toByteArray(Charsets.UTF_8)
        )

        val iv = Base64.encodeToString(
            cipher.iv,
            Base64.NO_WRAP
        )

        val payload = Base64.encodeToString(
            encrypted,
            Base64.NO_WRAP
        )

        return "$iv:$payload"
    }

    private fun decrypt(value: String): String {

        val parts = value.split(":", limit = 2)

        require(parts.size == 2)

        val iv = Base64.decode(
            parts[0],
            Base64.NO_WRAP
        )

        val encrypted = Base64.decode(
            parts[1],
            Base64.NO_WRAP
        )

        val cipher = Cipher.getInstance(
            "AES/GCM/NoPadding"
        )

        cipher.init(
            Cipher.DECRYPT_MODE,
            getSecretKey(),
            GCMParameterSpec(128, iv)
        )

        return String(
            cipher.doFinal(encrypted),
            Charsets.UTF_8
        )
    }

    @Synchronized
    fun saveTokens(
        accessToken: String,
        refreshToken: String
    ) {
        require(accessToken.isNotBlank())
        require(refreshToken.isNotBlank())

        val session = JSONObject()
            .put("access_token", accessToken)
            .put("refresh_token", refreshToken)
            .toString()

        val saved = preferences.edit()
            .putString("session", encrypt(session))
            .commit()

        check(saved) {
            "Unable to save secure session"
        }
    }

    @Synchronized
    fun getTokens(): SessionTokens? {

        val encrypted = preferences
            .getString("session", null)
            ?: return null

        return try {

            val session = JSONObject(
                decrypt(encrypted)
            )

            SessionTokens(
                accessToken = session.getString(
                    "access_token"
                ),
                refreshToken = session.getString(
                    "refresh_token"
                )
            )

        } catch (_: Exception) {

            clearTokens()
            null
        }
    }

    fun getAccessToken(): String? =
        getTokens()?.accessToken

    fun getRefreshToken(): String? =
        getTokens()?.refreshToken

    fun hasSession(): Boolean =
        getTokens() != null

    @Synchronized
    fun clearTokens() {
        check(preferences.edit().clear().commit()) {
            "Unable to clear secure session"
        }
    }
}