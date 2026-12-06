package org.setu.learningmanager.auth

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class AuthStore(context: Context) {

    private val preferences = context.getSharedPreferences(
        "user_accounts",
        Context.MODE_PRIVATE
    )

    val currentUserId: String?
        get() = preferences.getString("current_user", null)

    fun signUp(email: String, password: String): Boolean {
        val accountEmail = normalizeEmail(email)

        // An account already exists with this email.
        if (preferences.contains("id_$accountEmail")) {
            return false
        }

        val userId = UUID.randomUUID().toString()

        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)

        val passwordHash = hashPassword(password, salt)

        preferences.edit()
            .putString("id_$accountEmail", userId)
            .putString(
                "salt_$accountEmail",
                Base64.encodeToString(salt, Base64.NO_WRAP)
            )
            .putString("password_$accountEmail", passwordHash)
            .apply()

        return true
    }

    fun signIn(email: String, password: String): Boolean {
        val accountEmail = normalizeEmail(email)

        val userId = preferences.getString(
            "id_$accountEmail", null
        ) ?: return false

        val savedSalt = preferences.getString(
            "salt_$accountEmail", null
        ) ?: return false

        val savedHash = preferences.getString(
            "password_$accountEmail", null
        ) ?: return false

        val salt = Base64.decode(savedSalt, Base64.NO_WRAP)
        val enteredHash = hashPassword(password, salt)

        val matches = MessageDigest.isEqual(
            Base64.decode(savedHash, Base64.NO_WRAP),
            Base64.decode(enteredHash, Base64.NO_WRAP)
        )

        if (!matches) {
            return false
        }

        preferences.edit()
            .putString("current_user", userId)
            .apply()

        return true
    }

    fun signOut() {
        preferences.edit()
            .remove("current_user")
            .apply()
    }

    private fun normalizeEmail(email: String): String {
        return email.trim().lowercase(Locale.ROOT)
    }

    private fun hashPassword(
        password: String,
        salt: ByteArray
    ): String {
        val specification = PBEKeySpec(
            password.toCharArray(),
            salt,
            600_000,
            256
        )

        return try {
            val hash = SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA1")
                .generateSecret(specification)
                .encoded

            Base64.encodeToString(hash, Base64.NO_WRAP)
        } finally {
            specification.clearPassword()
        }
    }
}