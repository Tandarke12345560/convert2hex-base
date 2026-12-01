package com.convert2hex.base.encoding

import org.junit.Assert.assertEquals
import org.junit.Test

class TextEncodersTest {

    @Test
    fun `empty input returns empty string for all formats`() {
        val result = TextEncoders.encodeAll("")
        assertEquals(6, result.size)
        EncodingFormat.entries.forEach { format ->
            assertEquals("", result[format])
        }
    }

    @Test
    fun `hex8 encodes ascii and utf8 bytes`() {
        assertEquals("48 65 6C 6C 6F", TextEncoders.encode("Hello", EncodingFormat.HEX8))
        assertEquals("C3 A7", TextEncoders.encode("ç", EncodingFormat.HEX8))
    }

    @Test
    fun `hex16 encodes utf16 code units`() {
        assertEquals("0048 0069", TextEncoders.encode("Hi", EncodingFormat.HEX16))
        assertEquals("00E7", TextEncoders.encode("ç", EncodingFormat.HEX16))
    }

    @Test
    fun `base8 encodes bytes as 3-digit octal`() {
        assertEquals("101 102", TextEncoders.encode("AB", EncodingFormat.BASE8))
    }

    @Test
    fun `base32 matches RFC 4648 test vectors`() {
        assertEquals("MY======", TextEncoders.encode("f", EncodingFormat.BASE32))
        assertEquals("MZXQ====", TextEncoders.encode("fo", EncodingFormat.BASE32))
        assertEquals("MZXW6===", TextEncoders.encode("foo", EncodingFormat.BASE32))
        assertEquals("MZXW6YQ=", TextEncoders.encode("foob", EncodingFormat.BASE32))
        assertEquals("MZXW6YTB", TextEncoders.encode("fooba", EncodingFormat.BASE32))
        assertEquals("MZXW6YTBOI======", TextEncoders.encode("foobar", EncodingFormat.BASE32))
    }

    @Test
    fun `base64 matches RFC 4648 test vectors`() {
        assertEquals("Zg==", TextEncoders.encode("f", EncodingFormat.BASE64))
        assertEquals("Zm8=", TextEncoders.encode("fo", EncodingFormat.BASE64))
        assertEquals("Zm9v", TextEncoders.encode("foo", EncodingFormat.BASE64))
        assertEquals("Zm9vYg==", TextEncoders.encode("foob", EncodingFormat.BASE64))
        assertEquals("Zm9vYmE=", TextEncoders.encode("fooba", EncodingFormat.BASE64))
        assertEquals("Zm9vYmFy", TextEncoders.encode("foobar", EncodingFormat.BASE64))
    }

    @Test
    fun `base58 encodes standard strings and leading zero bytes`() {
        assertEquals("JxF12TrwUP45BMd", TextEncoders.encode("Hello World", EncodingFormat.BASE58))
        assertEquals("112", TextEncoders.encodeBase58(byteArrayOf(0, 0, 1)))
    }
}
