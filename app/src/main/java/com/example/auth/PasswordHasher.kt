package com.example.auth

import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {
  private const val ITERATIONS = 10_000
  private const val KEY_LENGTH_BITS = 256
  private const val B64 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

  fun generateSaltBase64(): String {
    val bytes = ByteArray(16)
    SecureRandom().nextBytes(bytes)
    return encodeBase64(bytes)
  }

  fun hashPassword(password: String, saltBase64: String): String {
    val salt = decodeBase64(saltBase64)
    val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
    val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
    val encoded = factory.generateSecret(spec).encoded
    spec.clearPassword()
    return encodeBase64(encoded)
  }

  fun verifyPassword(password: String, saltBase64: String, expectedHash: String): Boolean {
    if (saltBase64.isBlank() || expectedHash.isBlank()) return false
    val candidate = hashPassword(password, saltBase64)
    return constantTimeEquals(candidate, expectedHash)
  }

  private fun constantTimeEquals(a: String, b: String): Boolean {
    if (a.length != b.length) return false
    var diff = 0
    for (i in a.indices) {
      diff = diff or (a[i].code xor b[i].code)
    }
    return diff == 0
  }

  private fun encodeBase64(bytes: ByteArray): String {
    val out = StringBuilder(((bytes.size + 2) / 3) * 4)
    var i = 0
    while (i < bytes.size) {
      val b0 = bytes[i].toInt() and 0xFF
      val b1 = if (i + 1 < bytes.size) bytes[i + 1].toInt() and 0xFF else 0
      val b2 = if (i + 2 < bytes.size) bytes[i + 2].toInt() and 0xFF else 0
      out.append(B64[b0 shr 2])
      out.append(B64[((b0 and 0x03) shl 4) or (b1 shr 4)])
      out.append(if (i + 1 < bytes.size) B64[((b1 and 0x0F) shl 2) or (b2 shr 6)] else '=')
      out.append(if (i + 2 < bytes.size) B64[b2 and 0x3F] else '=')
      i += 3
    }
    return out.toString()
  }

  private fun decodeBase64(input: String): ByteArray {
    val clean = input.filter { !it.isWhitespace() }
    if (clean.isEmpty()) return ByteArray(0)
    val out = ArrayList<Byte>((clean.length * 3) / 4)
    var i = 0
    while (i + 3 < clean.length) {
      val c0 = B64.indexOf(clean[i]).coerceAtLeast(0)
      val c1 = B64.indexOf(clean[i + 1]).coerceAtLeast(0)
      val p2 = clean[i + 2]
      val p3 = clean[i + 3]
      val c2 = if (p2 == '=') 0 else B64.indexOf(p2).coerceAtLeast(0)
      val c3 = if (p3 == '=') 0 else B64.indexOf(p3).coerceAtLeast(0)
      out.add(((c0 shl 2) or (c1 shr 4)).toByte())
      if (p2 != '=') out.add((((c1 and 0x0F) shl 4) or (c2 shr 2)).toByte())
      if (p3 != '=') out.add((((c2 and 0x03) shl 6) or c3).toByte())
      i += 4
    }
    return out.toByteArray()
  }
}
