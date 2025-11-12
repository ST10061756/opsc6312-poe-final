package com.example.exploreo.auth

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private const val DEFAULT_ITERATIONS = 120_000

data class PasswordPayload(
    val hash: String,
    val salt: String,
    val iterations: Int = DEFAULT_ITERATIONS,
)

object PasswordSecurity {
    private const val KEY_LENGTH = 256
    private val secureRandom = SecureRandom()

    fun generateSalt(): ByteArray {
        val salt = ByteArray(16)
        secureRandom.nextBytes(salt)
        return salt
    }

    fun hashPassword(password: String, salt: ByteArray = generateSalt(), iterations: Int = DEFAULT_ITERATIONS): PasswordPayload {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, KEY_LENGTH)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val hash = factory.generateSecret(spec).encoded
        val encodedSalt = Base64.encodeToString(salt, Base64.NO_WRAP)
        val encodedHash = Base64.encodeToString(hash, Base64.NO_WRAP)
        return PasswordPayload(hash = encodedHash, salt = encodedSalt, iterations = iterations)
    }

    fun verifyPassword(password: String, payload: PasswordPayload): Boolean {
        if (payload.hash.isBlank() || payload.salt.isBlank()) return false
        val saltBytes = Base64.decode(payload.salt, Base64.NO_WRAP)
        val spec = PBEKeySpec(password.toCharArray(), saltBytes, payload.iterations, KEY_LENGTH)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val newHash = factory.generateSecret(spec).encoded
        val encodedNewHash = Base64.encodeToString(newHash, Base64.NO_WRAP)
        return MessageDigest.isEqual(encodedNewHash.toByteArray(), payload.hash.toByteArray())
    }
}


