package com.convert2hex.base.encoding

/**
 * Supported text encoding formats displayed by the converter.
 */
enum class EncodingFormat(
    val id: String,
    val label: String,
    val subtitle: String
) {
    HEX8("hex8", "Hex8", "8-bit UTF-8 baytları (onaltılık)"),
    HEX16("hex16", "Hex16", "16-bit UTF-16 kod birimleri"),
    BASE8("base8", "Base8", "8-bit sekizlik (oktal) gösterim"),
    BASE32("base32", "Base32", "RFC 4648 standart kodlama"),
    BASE58("base58", "Base58", "Bitcoin alfabesi kodlaması"),
    BASE64("base64", "Base64", "RFC 4648 standart kodlama")
}

/**
 * Pure Kotlin implementations of Hex8, Hex16, Base8, Base32, Base58, and Base64 encoders.
 */
object TextEncoders {

    private const val HEX_DIGITS = "0123456789ABCDEF"
    private const val BASE32_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
    private const val BASE58_ALPHABET = "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz"
    private const val BASE64_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

    /**
     * Encodes [input] into all supported [EncodingFormat] values.
     */
    fun encodeAll(input: String): Map<EncodingFormat, String> {
        if (input.isEmpty()) {
            return EncodingFormat.entries.associateWith { "" }
        }
        val utf8Bytes = input.toByteArray(Charsets.UTF_8)
        return mapOf(
            EncodingFormat.HEX8 to encodeHex8(utf8Bytes),
            EncodingFormat.HEX16 to encodeHex16(input),
            EncodingFormat.BASE8 to encodeBase8(utf8Bytes),
            EncodingFormat.BASE32 to encodeBase32(utf8Bytes),
            EncodingFormat.BASE58 to encodeBase58(utf8Bytes),
            EncodingFormat.BASE64 to encodeBase64(utf8Bytes)
        )
    }

    /**
     * Encodes [input] using the specified [format].
     */
    fun encode(input: String, format: EncodingFormat): String {
        if (input.isEmpty()) return ""
        return when (format) {
            EncodingFormat.HEX8 -> encodeHex8(input.toByteArray(Charsets.UTF_8))
            EncodingFormat.HEX16 -> encodeHex16(input)
            EncodingFormat.BASE8 -> encodeBase8(input.toByteArray(Charsets.UTF_8))
            EncodingFormat.BASE32 -> encodeBase32(input.toByteArray(Charsets.UTF_8))
            EncodingFormat.BASE58 -> encodeBase58(input.toByteArray(Charsets.UTF_8))
            EncodingFormat.BASE64 -> encodeBase64(input.toByteArray(Charsets.UTF_8))
        }
    }

    fun encodeHex8(bytes: ByteArray): String {
        if (bytes.isEmpty()) return ""
        val sb = StringBuilder(bytes.size * 3 - 1)
        for (i in bytes.indices) {
            if (i > 0) sb.append(' ')
            val v = bytes[i].toInt() and 0xFF
            sb.append(HEX_DIGITS[v ushr 4])
            sb.append(HEX_DIGITS[v and 0x0F])
        }
        return sb.toString()
    }

    fun encodeHex16(input: String): String {
        if (input.isEmpty()) return ""
        val sb = StringBuilder(input.length * 5 - 1)
        for (i in input.indices) {
            if (i > 0) sb.append(' ')
            val code = input[i].code
            sb.append(HEX_DIGITS[(code ushr 12) and 0x0F])
            sb.append(HEX_DIGITS[(code ushr 8) and 0x0F])
            sb.append(HEX_DIGITS[(code ushr 4) and 0x0F])
            sb.append(HEX_DIGITS[code and 0x0F])
        }
        return sb.toString()
    }

    fun encodeBase8(bytes: ByteArray): String {
        if (bytes.isEmpty()) return ""
        val sb = StringBuilder(bytes.size * 4 - 1)
        for (i in bytes.indices) {
            if (i > 0) sb.append(' ')
            val v = bytes[i].toInt() and 0xFF
            sb.append((v ushr 6) and 0x07)
            sb.append((v ushr 3) and 0x07)
            sb.append(v and 0x07)
        }
        return sb.toString()
    }

    fun encodeBase32(bytes: ByteArray): String =
        encodeBitGroup(bytes = bytes, bitWidth = 5, alphabet = BASE32_ALPHABET, padBlockSize = 8)

    fun encodeBase64(bytes: ByteArray): String =
        encodeBitGroup(bytes = bytes, bitWidth = 6, alphabet = BASE64_ALPHABET, padBlockSize = 4)

    fun encodeBase58(bytes: ByteArray): String {
        if (bytes.isEmpty()) return ""
        var leadingZeros = 0
        while (leadingZeros < bytes.size && bytes[leadingZeros].toInt() == 0) {
            leadingZeros++
        }

        val work = bytes.copyOf()
        val encoded = CharArray(work.size * 2)
        var outputStart = encoded.size
        var inputStart = leadingZeros

        while (inputStart < work.size) {
            var remainder = 0
            for (i in inputStart until work.size) {
                val digit = work[i].toInt() and 0xFF
                val temp = remainder * 256 + digit
                work[i] = (temp / 58).toByte()
                remainder = temp % 58
            }
            encoded[--outputStart] = BASE58_ALPHABET[remainder]
            if ((work[inputStart].toInt() and 0xFF) == 0) {
                inputStart++
            }
        }

        while (outputStart < encoded.size && encoded[outputStart] == BASE58_ALPHABET[0]) {
            outputStart++
        }
        repeat(leadingZeros) {
            encoded[--outputStart] = BASE58_ALPHABET[0]
        }

        return String(encoded, outputStart, encoded.size - outputStart)
    }

    private fun encodeBitGroup(
        bytes: ByteArray,
        bitWidth: Int,
        alphabet: String,
        padBlockSize: Int
    ): String {
        if (bytes.isEmpty()) return ""
        val mask = (1 shl bitWidth) - 1
        val sb = StringBuilder(((bytes.size * 8 + bitWidth - 1) / bitWidth) + padBlockSize)
        var buffer = 0
        var bitsLeft = 0

        for (byte in bytes) {
            buffer = (buffer shl 8) or (byte.toInt() and 0xFF)
            bitsLeft += 8
            while (bitsLeft >= bitWidth) {
                bitsLeft -= bitWidth
                sb.append(alphabet[(buffer ushr bitsLeft) and mask])
            }
        }

        if (bitsLeft > 0) {
            sb.append(alphabet[(buffer shl (bitWidth - bitsLeft)) and mask])
        }

        while (sb.length % padBlockSize != 0) {
            sb.append('=')
        }
        return sb.toString()
    }
}
