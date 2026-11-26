package com.bracelet.pricing.security

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying salted PBKDF2 PIN hashing, verification, and format validation in [PinCrypto].
 */
class PinCryptoTest {

    @Test
    fun testValidAndInvalidPinFormats() {
        assertTrue(PinCrypto.isValidPinFormat("0000"))
        assertTrue(PinCrypto.isValidPinFormat("1234"))
        assertTrue(PinCrypto.isValidPinFormat("9876"))

        assertFalse(PinCrypto.isValidPinFormat(""))
        assertFalse(PinCrypto.isValidPinFormat("123"))
        assertFalse(PinCrypto.isValidPinFormat("12345"))
        assertFalse(PinCrypto.isValidPinFormat("12a4"))
    }

    @Test
    fun testSaltedHashDeterminismAndVerification() {
        val saltA = PinCrypto.generateSalt()
        val saltB = PinCrypto.generateSalt()

        val hash1 = PinCrypto.hashPin("4829", saltA)
        val hash2 = PinCrypto.hashPin("4829", saltA)
        val hashDifferentSalt = PinCrypto.hashPin("4829", saltB)

        assertArrayEquals("Same PIN + same salt must yield identical hash", hash1, hash2)
        assertFalse("Same PIN + different salt must yield different hash", hash1.contentEquals(hashDifferentSalt))

        assertTrue(PinCrypto.verifyPin("4829", saltA, hash1))
        assertFalse(PinCrypto.verifyPin("4828", saltA, hash1))
        assertFalse(PinCrypto.verifyPin("0000", saltA, hash1))
    }

    @Test
    fun testBase64RoundTrip() {
        val salt = PinCrypto.generateSalt()
        val encoded = PinCrypto.encodeBase64(salt)
        val decoded = PinCrypto.decodeBase64(encoded)
        assertArrayEquals(salt, decoded)
    }
}
