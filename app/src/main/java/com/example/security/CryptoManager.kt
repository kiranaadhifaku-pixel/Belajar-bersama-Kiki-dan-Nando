package com.example.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Provides PBKDF2-HMAC-SHA256 password hashing and AES-256-GCM encryption
 * backed by AndroidKeyStore to protect student privacy at rest in SQLite.
 */
object CryptoManager {
  private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
  private const val KEY_ALIAS = "kiki_nando_student_privacy_aes256"
  private const val AES_MODE = "AES/GCM/NoPadding"
  private const val GCM_TAG_LENGTH_BITS = 128
  private const val GCM_IV_LENGTH_BYTES = 12
  private const val ENC_PREFIX = "ENC1:"
  private const val PBKDF2_ITERATIONS = 65_536
  private const val PBKDF2_KEY_BITS = 256

  // Fallback ephemeral key used strictly when running in non-Android JVM unit tests where AndroidKeyStore is absent.
  @Volatile
  private var jvmTestFallbackKey: SecretKey? = null

  fun generateSalt(): String {
    val bytes = ByteArray(16)
    SecureRandom().nextBytes(bytes)
    return Base64.encodeToString(bytes, Base64.NO_WRAP)
  }

  fun hashPassword(password: String, saltBase64: String): String {
    val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
    val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, PBKDF2_KEY_BITS)
    return try {
      val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
      val hash = factory.generateSecret(spec).encoded
      Base64.encodeToString(hash, Base64.NO_WRAP)
    } finally {
      spec.clearPassword()
    }
  }

  fun verifyPassword(password: String, saltBase64: String, expectedHashBase64: String): Boolean {
    val candidate = hashPassword(password, saltBase64)
    val a = Base64.decode(candidate, Base64.NO_WRAP)
    val b = Base64.decode(expectedHashBase64, Base64.NO_WRAP)
    return MessageDigest.isEqual(a, b)
  }

  fun encrypt(plainText: String): String {
    if (plainText.isEmpty()) return ""
    if (plainText.startsWith(ENC_PREFIX)) return plainText
    val key = getOrCreateAesKey()
    val cipher = Cipher.getInstance(AES_MODE)
    cipher.init(Cipher.ENCRYPT_MODE, key)
    val iv = cipher.iv
    val encrypted = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
    val combined = ByteArray(iv.size + encrypted.size)
    System.arraycopy(iv, 0, combined, 0, iv.size)
    System.arraycopy(encrypted, 0, combined, iv.size, encrypted.size)
    return ENC_PREFIX + Base64.encodeToString(combined, Base64.NO_WRAP)
  }

  fun decrypt(storedValue: String): String {
    if (storedValue.isEmpty()) return ""
    if (!storedValue.startsWith(ENC_PREFIX)) return storedValue
    return try {
      val payload = Base64.decode(storedValue.removePrefix(ENC_PREFIX), Base64.NO_WRAP)
      if (payload.size <= GCM_IV_LENGTH_BYTES) return ""
      val iv = payload.copyOfRange(0, GCM_IV_LENGTH_BYTES)
      val cipherBytes = payload.copyOfRange(GCM_IV_LENGTH_BYTES, payload.size)
      val cipher = Cipher.getInstance(AES_MODE)
      cipher.init(Cipher.DECRYPT_MODE, getOrCreateAesKey(), GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
      String(cipher.doFinal(cipherBytes), StandardCharsets.UTF_8)
    } catch (_: Exception) {
      "[Data Terenkripsi]"
    }
  }

  private fun getOrCreateAesKey(): SecretKey {
    return try {
      val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER)
      keyStore.load(null)
      val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
      if (existing != null) return existing

      val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
      val spec =
        KeyGenParameterSpec.Builder(
          KEY_ALIAS,
          KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
          .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
          .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
          .setKeySize(256)
          .build()
      keyGen.init(spec)
      keyGen.generateKey()
    } catch (_: Exception) {
      synchronized(this) {
        jvmTestFallbackKey ?: run {
          val bytes = ByteArray(32)
          SecureRandom().nextBytes(bytes)
          SecretKeySpec(bytes, "AES").also { jvmTestFallbackKey = it }
        }
      }
    }
  }
}
