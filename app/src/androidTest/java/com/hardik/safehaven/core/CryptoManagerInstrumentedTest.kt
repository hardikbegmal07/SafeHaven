package com.hardik.safehaven.core

import android.util.Base64
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.hardik.safehaven.data.security.CryptoManager
import com.hardik.safehaven.data.security.CryptoResult
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.security.KeyStore
import javax.crypto.SecretKey

@RunWith(AndroidJUnit4::class)
class CryptoManagerInstrumentedTest {

    private lateinit var cryptoManager: CryptoManager

    companion object {
        private const val KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "SAFEHAVEN_ASS_KEY"
    }

    @Before
    fun setUp() {
        cryptoManager = CryptoManager()
    }

    // TEST 1: Key should exist after initialization
    @Test
    fun cryptoManager_initialization_generatesKeystoreKey() {

        val keyStore = KeyStore.getInstance(KEYSTORE).apply {
            load(null)
        }

        assertTrue(keyStore.containsAlias(KEY_ALIAS))
    }

    // TEST 2: Key should not be regenerated
    @Test
    fun cryptoManager_reinitialization_reusesExistingKey() {

        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }

        val originalKey = keyStore.getKey(
            KEY_ALIAS,
            null
        )

        CryptoManager()

        val newKeyStore = KeyStore.getInstance(KEYSTORE).apply {
            load(null)
        }

        val newKey = newKeyStore.getKey(
            KEY_ALIAS,
            null
        )

        assertNotNull(originalKey)
        assertNotNull(newKey)

        assertEquals(
            originalKey,
            newKey
        )
    }

    // TEST 3: Key should be non-exportable
    @Test
    fun cryptoManager_generatedKey_isNonExportable() {

        val keyStore = KeyStore.getInstance(KEYSTORE).apply {
            load(null)
        }

        val secretKey = keyStore.getKey(
            KEY_ALIAS,
            null
        ) as SecretKey

        assertNull(secretKey.encoded)
    }

    // TEST 4: Encrypt plaintext successfully
    @Test
    fun encrypt_returnsEncryptedData() {

        val plainText = "My confidential passport details"

        val result = cryptoManager.encrypt(plainText)

        assertNotNull(result)
        assertNotEquals(plainText, result.cipherText)
        assertNotNull(result.iv)
    }

    // TEST 5: Decrypt encrypted plaintext successfully
    @Test
    fun decrypt_returnsOriginalPlainText() {

        val original = "SafeHaven confidential document"

        val encrypted = cryptoManager.encrypt(original)

        val decrypted = cryptoManager.decrypt(
            encrypted.cipherText,
            encrypted.iv
        )

        assertEquals(original, decrypted)
    }

    // TEST 6: Same plaintext should generate different ciphertext
    @Test
    fun encrypt_samePlainText_generatesDifferentCipherText() {

        val plainText = "Hello SafeHaven"

        val first = cryptoManager.encrypt(plainText)
        val second = cryptoManager.encrypt(plainText)

        assertNotEquals(
            first.iv,
            second.iv
        )

        assertNotEquals(
            first.cipherText,
            second.cipherText
        )
    }

    // TEST 7: IV should be 12 bytes
    @Test
    fun encrypt_generatesValidGcmIv() {

        val encrypted = cryptoManager.encrypt("Test")

        val decodedIv = Base64.decode(
            encrypted.iv,
            Base64.DEFAULT
        )

        assertEquals(12, decodedIv.size)
    }

    // TEST 8: Tampered ciphertext should fail
    @Test
    fun decrypt_whenCipherTextIsModified_throwsException() {

        val encrypted = cryptoManager.encrypt(
            "Confidential information"
        )

        val cipherBytes = Base64.decode(
            encrypted.cipherText,
            Base64.DEFAULT
        )

        // Modify one ciphertext byte.
        cipherBytes[0] = (
                cipherBytes[0].toInt() xor 1
                ).toByte()

        val tamperedCipherText = Base64.encodeToString(
            cipherBytes,
            Base64.DEFAULT
        )

        assertThrows(Exception::class.java) {
            cryptoManager.decrypt(
                tamperedCipherText,
                encrypted.iv
            )
        }
    }

    // TEST 9: Incorrect IV should fail authentication
    @Test
    fun decrypt_whenIvIsModified_throwsException() {

        val encrypted = cryptoManager.encrypt(
            "Confidential information"
        )

        val ivBytes = Base64.decode(
            encrypted.iv,
            Base64.DEFAULT
        )

        ivBytes[0] = (
                ivBytes[0].toInt() xor 1
                ).toByte()

        val modifiedIv = Base64.encodeToString(
            ivBytes,
            Base64.DEFAULT
        )

        assertThrows(Exception::class.java) {
            cryptoManager.decrypt(
                encrypted.cipherText,
                modifiedIv
            )
        }
    }

    // TEST 10: Empty string encryption/decryption
    @Test
    fun encryptAndDecrypt_emptyString_returnsEmptyString() {

        val encrypted = cryptoManager.encrypt("")

        val decrypted = cryptoManager.decrypt(
            encrypted.cipherText,
            encrypted.iv
        )

        assertEquals("", decrypted)
    }

    // TEST 11: ByteArray encryption/decryption
    @Test
    fun encryptBytesAndDecryptBytes_returnsOriginalData() {

        val originalData = "SafeHaven encrypted document".toByteArray(
            Charsets.UTF_8
        )

        val encrypted = cryptoManager.encryptBytes(
            originalData
        )

        val decrypted = cryptoManager.decryptBytes(
            encrypted.cipherText,
            encrypted.iv
        )

        assertArrayEquals(
            originalData,
            decrypted
        )
    }

    // TEST 12: ByteArray tampering should fail
    @Test
    fun decryptBytes_whenCipherTextIsModified_throwsException() {

        val originalData = "Sensitive file data".toByteArray()

        val encrypted = cryptoManager.encryptBytes(
            originalData
        )

        val tamperedCipherText = encrypted.cipherText.clone()

        tamperedCipherText[0] = (
                tamperedCipherText[0].toInt() xor 1
                ).toByte()

        assertThrows(Exception::class.java) {
            cryptoManager.decryptBytes(
                tamperedCipherText,
                encrypted.iv
            )
        }
    }

    // TEST 13: Empty ByteArray encryption/decryption
    @Test
    fun encryptBytesAndDecryptBytes_emptyArray_returnsEmptyArray() {

        val originalData = byteArrayOf()

        val encrypted = cryptoManager.encryptBytes(
            originalData
        )

        val decrypted = cryptoManager.decryptBytes(
            encrypted.cipherText,
            encrypted.iv
        )

        assertArrayEquals(
            originalData,
            decrypted
        )
    }

    // TEST 14. Safe encryption returns Success
    @Test
    fun encryptSafe_whenEncryptionSucceeds_returnsSuccess() {

        val result = cryptoManager.encryptSafe(
            "SafeHaven data"
        )

        assertTrue(result is CryptoResult.Success)

        if (result is CryptoResult.Success) {
            assertNotNull(result.data.cipherText)
            assertNotNull(result.data.iv)
        }
    }

    // TEST 15: Safe decryption returns Success
    @Test
    fun decryptSafe_whenDecryptionSucceeds_returnsSuccess() {

        val original = "SafeHaven confidential data"

        val encrypted = cryptoManager.encrypt(original)

        val result = cryptoManager.decryptSafe(
            encrypted.cipherText,
            encrypted.iv
        )

        assertTrue(result is CryptoResult.Success)

        if (result is CryptoResult.Success) {
            assertEquals(original, result.data)
        }
    }

    // TEST 16: Safe decryption returns Error for tampered data
    @Test
    fun decryptSafe_whenCipherTextIsTampered_returnsError() {

        val encrypted = cryptoManager.encrypt(
            "Sensitive information"
        )

        val cipherBytes = Base64.decode(
            encrypted.cipherText,
            Base64.DEFAULT
        )

        cipherBytes[0] = (
                cipherBytes[0].toInt() xor 1
                ).toByte()

        val tamperedCipherText = Base64.encodeToString(
            cipherBytes,
            Base64.DEFAULT
        )

        val result = cryptoManager.decryptSafe(
            tamperedCipherText,
            encrypted.iv
        )

        assertTrue(result is CryptoResult.Error)
    }

    // TEST 17: Safe encryption handles failure
    //    @Test
    //    fun encryptSafe_whenEncryptionFails_returnsError() {
    //
    //        // Simulate an encryption failure by mocking encrypt().
    //        val cryptoManager = s(CryptoManager())
    //
    //        every { cryptoManager.encrypt(any<String>()) } throws
    //                RuntimeException("Encryption failed")
    //
    //        val result = cryptoManager.encryptSafe("test data")
    //
    //        assertTrue(result is CryptoResult.Error)
    //    }

}