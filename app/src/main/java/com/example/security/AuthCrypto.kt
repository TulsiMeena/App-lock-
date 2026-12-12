package com.example.security

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object AuthCrypto {
  private const val ALGORITHM = "PBKDF2WithHmacSHA256"
  private const val ITERATIONS = 10000
  private const val KEY_LENGTH_BITS = 256
  private const val SALT_LENGTH_BYTES = 16

  fun generateSalt(): ByteArray {
    val salt = ByteArray(SALT_LENGTH_BYTES)
    SecureRandom().nextBytes(salt)
    return salt
  }

  fun hashCredential(credential: CharArray, salt: ByteArray): ByteArray {
    val spec = PBEKeySpec(credential, salt, ITERATIONS, KEY_LENGTH_BITS)
    return try {
      val factory = SecretKeyFactory.getInstance(ALGORITHM)
      factory.generateSecret(spec).encoded
    } finally {
      spec.clearPassword()
    }
  }

  fun verifyCredential(credential: CharArray, salt: ByteArray, expectedHash: ByteArray): Boolean {
    val computedHash = hashCredential(credential, salt)
    return MessageDigest.isEqual(computedHash, expectedHash)
  }

  fun toBase64(bytes: ByteArray): String {
    return Base64.encodeToString(bytes, Base64.NO_WRAP)
  }

  fun fromBase64(base64Str: String): ByteArray {
    return Base64.decode(base64Str, Base64.NO_WRAP)
  }
}
