package com.darshanmakwana.expensemanager.core.data.repository.security

import dev.whyoleg.cryptography.BinarySize.Companion.bits
import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.DelicateCryptographyApi
import dev.whyoleg.cryptography.algorithms.PBKDF2
import dev.whyoleg.cryptography.algorithms.SHA256
import dev.whyoleg.cryptography.random.CryptographyRandom

/**
 * Salted PBKDF2-HMAC-SHA256 hashing for the 4-digit in-app PIN (KMP-compatible across Android
 * and iOS via cryptography-kotlin).
 */
@OptIn(DelicateCryptographyApi::class)
internal object PinHasher {
    const val PIN_LENGTH = 4
    private const val SALT_BYTES = 16
    private const val ITERATIONS = 10_000
    private const val KEY_BITS = 256
    private val HEX_CHARS = "0123456789abcdef".toCharArray()

    private val provider get() = CryptographyProvider.Default

    fun isValidPin(pin: String): Boolean = pin.length == PIN_LENGTH && pin.all { it in '0'..'9' }

    suspend fun hash(pin: String): String {
        require(isValidPin(pin)) { "PIN must be $PIN_LENGTH digits" }
        val salt = CryptographyRandom.nextBytes(SALT_BYTES)
        val derived = derive(pin, salt)
        return "${salt.toHex()}:${derived.toHex()}"
    }

    suspend fun verify(pin: String, stored: String): Boolean {
        if (!isValidPin(pin)) return false
        val parts = stored.split(':')
        if (parts.size != 2) return false
        val salt = fromHex(parts[0]) ?: return false
        val expected = fromHex(parts[1]) ?: return false
        if (salt.size != SALT_BYTES || expected.isEmpty()) return false
        val actual = derive(pin, salt)
        return constantTimeEquals(actual, expected)
    }

    private suspend fun derive(pin: String, salt: ByteArray): ByteArray = provider.get(PBKDF2)
        .secretDerivation(
            digest = SHA256,
            iterations = ITERATIONS,
            outputSize = KEY_BITS.bits,
            salt = salt,
        )
        .deriveSecretToByteArray(pin.encodeToByteArray())

    private fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean {
        if (a.size != b.size) return false
        var diff = 0
        for (i in a.indices) {
            diff = diff or (a[i].toInt() xor b[i].toInt())
        }
        return diff == 0
    }

    private fun ByteArray.toHex(): String = buildString(size * 2) {
        for (byte in this@toHex) {
            val v = byte.toInt() and 0xFF
            append(HEX_CHARS[v ushr 4])
            append(HEX_CHARS[v and 0x0F])
        }
    }

    private fun fromHex(hex: String): ByteArray? {
        if (hex.length % 2 != 0) return null
        val out = ByteArray(hex.length / 2)
        for (i in out.indices) {
            val hi = hex[i * 2].digitToIntOrNull(16) ?: return null
            val lo = hex[i * 2 + 1].digitToIntOrNull(16) ?: return null
            out[i] = ((hi shl 4) or lo).toByte()
        }
        return out
    }
}
