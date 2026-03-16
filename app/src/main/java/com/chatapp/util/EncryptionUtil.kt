package com.chatapp.util

import android.util.Base64
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * AES-256-GCM symmetric encryption.
 *
 * Each message is encrypted with a key derived from the conversation ID + a
 * fixed application salt via PBKDF2.  This provides confidentiality at rest
 * (Firestore / Room) and in transit (HTTPS already secures the wire).
 *
 * For a production app, use a proper E2E key-exchange (e.g. Signal Protocol /
 * libsodium); the symmetric approach here is suitable for an academic project.
 */
object EncryptionUtil {

    private const val ALGORITHM       = "AES/GCM/NoPadding"
    private const val KEY_ALGORITHM   = "AES"
    private const val KDF_ALGORITHM   = "PBKDF2WithHmacSHA256"
    private const val KEY_SIZE_BITS   = 256
    private const val GCM_IV_LENGTH   = 12
    private const val GCM_TAG_BITS    = 128
    private const val KDF_ITERATIONS  = 65_536
    /** Change this salt for your project; keep it secret. */
    private val SALT = "Ch@tAppS4lt_UFU_2024".toByteArray(Charsets.UTF_8)

    /** Derive a deterministic AES key from the conversation ID. */
    fun deriveKey(conversationId: String): SecretKey {
        val factory = SecretKeyFactory.getInstance(KDF_ALGORITHM)
        val spec = PBEKeySpec(conversationId.toCharArray(), SALT, KDF_ITERATIONS, KEY_SIZE_BITS)
        val raw = factory.generateSecret(spec).encoded
        return SecretKeySpec(raw, KEY_ALGORITHM)
    }

    /** Encrypt [plainText] and return a Base64-encoded ciphertext (IV ‖ data). */
    fun encrypt(plainText: String, key: SecretKey): String {
        val iv = ByteArray(GCM_IV_LENGTH).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance(ALGORITHM)
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        val cipherBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(iv + cipherBytes, Base64.NO_WRAP)
    }

    /** Decrypt a Base64-encoded ciphertext produced by [encrypt]. */
    fun decrypt(cipherText: String, key: SecretKey): String {
        return try {
            val combined = Base64.decode(cipherText, Base64.NO_WRAP)
            val iv         = combined.copyOfRange(0, GCM_IV_LENGTH)
            val cipherData = combined.copyOfRange(GCM_IV_LENGTH, combined.size)
            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(cipherData), Charsets.UTF_8)
        } catch (e: Exception) {
            "[mensagem criptografada]"
        }
    }
}
