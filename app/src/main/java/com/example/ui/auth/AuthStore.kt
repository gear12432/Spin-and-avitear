package com.example.ui.auth

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom

data class AuthUser(
    val name: String,
    val mobile: String,
    val email: String,
)

sealed interface AuthResult {
    data class Success(val user: AuthUser) : AuthResult
    data class Error(val message: String) : AuthResult
}

/**
 * Local SharedPreferences authentication store for Spin 567 User app.
 * Stores passwords strictly as salted SHA-256 digests (never plaintext).
 */
class AuthStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_LOGGED_IN, false)

    val currentUser: AuthUser?
        get() {
            if (!isLoggedIn) return null
            val name = prefs.getString(KEY_ACTIVE_NAME, "").orEmpty()
            val mobile = prefs.getString(KEY_ACTIVE_MOBILE, "").orEmpty()
            val email = prefs.getString(KEY_ACTIVE_EMAIL, "").orEmpty()
            return if (name.isNotBlank()) AuthUser(name, mobile, email) else null
        }

    fun register(
        name: String,
        mobile: String,
        email: String,
        password: String,
        confirmPassword: String,
    ): AuthResult {
        val cleanName = name.trim()
        val cleanMobile = mobile.filter { it.isDigit() }
        val cleanEmail = email.trim().lowercase()

        when {
            cleanName.length < 2 -> return AuthResult.Error("Please enter your full name")
            cleanMobile.length != 10 -> return AuthResult.Error("Enter a valid 10-digit mobile number")
            !cleanEmail.contains("@") || !cleanEmail.contains(".") -> return AuthResult.Error("Enter a valid Gmail address")
            password.length < 6 -> return AuthResult.Error("Password must be at least 6 characters")
            password != confirmPassword -> return AuthResult.Error("Passwords do not match")
        }

        val users = readUsersArray()
        for (i in 0 until users.length()) {
            val existing = users.getJSONObject(i)
            if (existing.optString("mobile") == cleanMobile) {
                return AuthResult.Error("Mobile number already registered. Please Login.")
            }
            if (existing.optString("email").equals(cleanEmail, ignoreCase = true)) {
                return AuthResult.Error("Gmail already registered. Please Login.")
            }
        }

        val saltBytes = ByteArray(16)
        SecureRandom().nextBytes(saltBytes)
        val salt = Base64.encodeToString(saltBytes, Base64.NO_WRAP)
        val hash = hashPassword(password, salt)

        users.put(
            JSONObject().apply {
                put("name", cleanName)
                put("mobile", cleanMobile)
                put("email", cleanEmail)
                put("salt", salt)
                put("hash", hash)
            },
        )

        val user = AuthUser(cleanName, cleanMobile, cleanEmail)
        prefs.edit()
            .putString(KEY_USERS_JSON, users.toString())
            .putBoolean(KEY_LOGGED_IN, true)
            .putString(KEY_ACTIVE_NAME, user.name)
            .putString(KEY_ACTIVE_MOBILE, user.mobile)
            .putString(KEY_ACTIVE_EMAIL, user.email)
            .apply()

        return AuthResult.Success(user)
    }

    fun login(identifier: String, password: String): AuthResult {
        val cleanId = identifier.trim().lowercase()
        if (cleanId.isBlank()) return AuthResult.Error("Enter mobile number or Gmail")
        if (password.isBlank()) return AuthResult.Error("Enter your password")

        val users = readUsersArray()
        for (i in 0 until users.length()) {
            val obj = users.getJSONObject(i)
            val mobile = obj.optString("mobile")
            val email = obj.optString("email").lowercase()
            if (cleanId == mobile || cleanId == email) {
                val salt = obj.optString("salt")
                val expectedHash = obj.optString("hash")
                val actualHash = hashPassword(password, salt)
                if (actualHash == expectedHash) {
                    val user = AuthUser(
                        name = obj.optString("name"),
                        mobile = mobile,
                        email = obj.optString("email"),
                    )
                    prefs.edit()
                        .putBoolean(KEY_LOGGED_IN, true)
                        .putString(KEY_ACTIVE_NAME, user.name)
                        .putString(KEY_ACTIVE_MOBILE, user.mobile)
                        .putString(KEY_ACTIVE_EMAIL, user.email)
                        .apply()
                    return AuthResult.Success(user)
                } else {
                    return AuthResult.Error("Incorrect password")
                }
            }
        }
        return AuthResult.Error("Account not found. Please Sign Up first.")
    }

    fun logout() {
        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, false)
            .remove(KEY_ACTIVE_NAME)
            .remove(KEY_ACTIVE_MOBILE)
            .remove(KEY_ACTIVE_EMAIL)
            .apply()
    }

    private fun readUsersArray(): JSONArray {
        val raw = prefs.getString(KEY_USERS_JSON, null) ?: return JSONArray()
        return try {
            JSONArray(raw)
        } catch (_: Exception) {
            JSONArray()
        }
    }

    private fun hashPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val combined = "$salt:$password".toByteArray(Charsets.UTF_8)
        return Base64.encodeToString(digest.digest(combined), Base64.NO_WRAP)
    }

    private companion object {
        const val PREFS_NAME = "spin567_auth_prefs"
        const val KEY_USERS_JSON = "users_json"
        const val KEY_LOGGED_IN = "is_logged_in"
        const val KEY_ACTIVE_NAME = "active_name"
        const val KEY_ACTIVE_MOBILE = "active_mobile"
        const val KEY_ACTIVE_EMAIL = "active_email"
    }
}
