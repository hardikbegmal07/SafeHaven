package com.hardik.safehaven.core

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import androidx.test.core.app.ApplicationProvider
import com.hardik.safehaven.data.security.CryptoManager
import com.hardik.safehaven.data.security.CryptoResult
import com.hardik.safehaven.data.security.DatabasePassphraseManager
import com.hardik.safehaven.data.security.EncryptedData
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertSame

@RunWith(RobolectricTestRunner::class)
class DatabasePassphraseManagerTest {

    private lateinit var context: Context
    private lateinit var cryptoManager: CryptoManager
    private lateinit var passphraseManager: DatabasePassphraseManager

    private lateinit var prefs: SharedPreferences

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()

        prefs = context.getSharedPreferences(
            "safehaven_secure_prefs",
            Context.MODE_PRIVATE
        )

        prefs.edit().clear().commit()

        cryptoManager = mockk()

        passphraseManager = DatabasePassphraseManager(
            context,
            cryptoManager
        )
    }

    @After
    fun tearDown() {
        prefs.edit().clear().commit()
    }

    // TEST 1: Generate passphrase when none exists
    @Test
    fun getOrCreatePassphrase_whenNoPassphraseExists_generatesPassphrase() {

        val encryptedData = EncryptedData(
            cipherText = "encrypted_data",
            iv = "test_iv"
        )

        every {
            cryptoManager.encryptSafe(any())
        } returns CryptoResult.Success(encryptedData)

        val result = passphraseManager.getOrCreatePassphrase()

        assertEquals(32, result.size)

        verify(exactly = 1) {
            cryptoManager.encryptSafe(any())
        }
    }

    // TEST 2: Generated passphrase should be random
    @Test
    fun getOrCreatePassphrase_generatesRandomPassphrase() {

        every {
            cryptoManager.encryptSafe(any())
        } returns CryptoResult.Success(
            EncryptedData("encrypted", "iv")
        )

        val firstPassphrase = passphraseManager.getOrCreatePassphrase()

        prefs.edit().clear().commit()

        val secondPassphrase = passphraseManager.getOrCreatePassphrase()

        assertEquals(32, firstPassphrase.size)
        assertEquals(32, secondPassphrase.size)

        assertFalse(
            firstPassphrase.contentEquals(secondPassphrase)
        )

    }

    // TEST 3: Passphrase should be encrypted before storage
    @Test
    fun getOrCreatePassphrase_encryptsPassphraseBeforeStoring() {

        every {
            cryptoManager.encryptSafe(any())
        } returns CryptoResult.Success(
            EncryptedData(
                cipherText = "encrypted_passphrase",
                iv = "encrypted_iv"
            )
        )

        passphraseManager.getOrCreatePassphrase()

        verify(exactly = 1) {
            cryptoManager.encryptSafe(match { encodedPassphrase ->

                val decoded = Base64.decode(
                    encodedPassphrase,
                    Base64.DEFAULT
                )

                decoded.size == 32
            })
        }

        assertEquals(
            "encrypted_passphrase",
            prefs.getString("encrypted_db_passphrase", null)
        )

        assertEquals(
            "encrypted_iv",
            prefs.getString("encrypted_db_passphrase_iv", null)
        )

    }

    // TEST 4: Retrieve existing passphrase
    @Test
    fun getOrCreatePassphrase_whenPassphraseExists_returnsDecryptedPassphrase() {

        val originalPassphrase = ByteArray(32) { it.toByte() }

        val encodedPassphrase = Base64.encodeToString(
            originalPassphrase,
            Base64.DEFAULT
        )

        prefs.edit()
            .putString("encrypted_db_passphrase", "encrypted_data")
            .putString("encrypted_db_passphrase_iv", "test_iv")
            .commit()


        every {
            cryptoManager.decryptSafe("encrypted_data", "test_iv")
        } returns CryptoResult.Success(encodedPassphrase)

        val result = passphraseManager.getOrCreatePassphrase()

        assertArrayEquals(originalPassphrase, result)

        verify(exactly = 1) {
            cryptoManager.decryptSafe("encrypted_data", "test_iv")
        }

        verify(exactly = 0) {
            cryptoManager.encryptSafe(any())
        }
    }

    // TEST 5: Passphrase should not be regenerated
    @Test
    fun getOrCreatePassphrase_whenCalledTwice_doesNotRegeneratePassphrase() {

        val encryptedData = EncryptedData(
            cipherText = "encrypted_data",
            iv = "test_iv"
        )

        every {
            cryptoManager.encryptSafe(any())
        } returns CryptoResult.Success(encryptedData)

        val firstPassphrase =
            passphraseManager.getOrCreatePassphrase()

        val encodedPassphrase = Base64.encodeToString(
            firstPassphrase,
            Base64.DEFAULT
        )

        every {
            cryptoManager.decryptSafe("encrypted_data", "test_iv")
        } returns CryptoResult.Success(encodedPassphrase)

        val secondPassphrase =
            passphraseManager.getOrCreatePassphrase()

        assertArrayEquals(firstPassphrase, secondPassphrase)

        verify(exactly = 1) {
            cryptoManager.encryptSafe(any())
        }
    }

    // TEST 6: Passphrase should persist across manager instances
    @Test
    fun getOrCreatePassphrase_acrossInstances_returnsSamePassphrase() {

        every {
            cryptoManager.encryptSafe(any())
        } returns CryptoResult.Success(
            EncryptedData("encrypted_data", "test_iv")
        )

        val firstManager = DatabasePassphraseManager(
            context,
            cryptoManager
        )

        val firstPassphrase =
            firstManager.getOrCreatePassphrase()

        val encodedPassphrase = Base64.encodeToString(
            firstPassphrase,
            Base64.DEFAULT
        )

        every {
            cryptoManager.decryptSafe("encrypted_data", "test_iv")
        } returns CryptoResult.Success(encodedPassphrase)

        val secondManager = DatabasePassphraseManager(
            context,
            cryptoManager
        )

        val secondPassphrase =
            secondManager.getOrCreatePassphrase()

        assertArrayEquals(firstPassphrase, secondPassphrase)
    }

    // TEST 7: Missing ciphertext should generate new passphrase
    @Test
    fun getOrCreatePassphrase_whenCiphertextMissing_generatesNewPassphrase() {

        prefs.edit()
            .putString("encrypted_db_passphrase_iv", "test_iv")
            .commit()

        every {
            cryptoManager.encryptSafe(any())
        } returns CryptoResult.Success(
            EncryptedData("new_encrypted_data", "new_iv")
        )

        val result = passphraseManager.getOrCreatePassphrase()

        assertEquals(32, result.size)

        verify(exactly = 1) {
            cryptoManager.encryptSafe(any())
        }
    }

    // TEST 8: Missing IV should generate new passphrase
    @Test
    fun getOrCreatePassphrase_whenIvMissing_generatesNewPassphrase() {

        prefs.edit()
            .putString("encrypted_db_passphrase", "encrypted_data")
            .commit()

        every {
            cryptoManager.encryptSafe(any())
        } returns CryptoResult.Success(
            EncryptedData("new_encrypted_data", "new_iv")
        )

        val result = passphraseManager.getOrCreatePassphrase()

        assertEquals(32, result.size)

        verify(exactly = 1) {
            cryptoManager.encryptSafe(any())
        }
    }

    // TEST 9: Encryption failure
    @Test
    fun getOrCreatePassphrase_whenEncryptionFails_throwsException() {

        val exception = Exception("Encryption failed")

        every {
            cryptoManager.encryptSafe(any())
        } returns CryptoResult.Error(exception)

        val thrown = assertThrows(
            IllegalStateException::class.java
        ) {
            passphraseManager.getOrCreatePassphrase()
        }

        assertEquals(
            "Failed to encrypt DB passphrase",
            thrown.message
        )

        assertSame(exception, thrown.cause)
    }

    // 10. Decryption failure
    @Test
    fun getOrCreatePassphrase_whenDecryptionFails_throwsException() {

        prefs.edit()
            .putString("encrypted_db_passphrase", "corrupted_data")
            .putString("encrypted_db_passphrase_iv", "test_iv")
            .commit()

        val exception = Exception("Decryption failed")

        every {
            cryptoManager.decryptSafe("corrupted_data", "test_iv")
        } returns CryptoResult.Error(exception)

        val thrown = assertThrows(
            IllegalArgumentException::class.java
        ) {
            passphraseManager.getOrCreatePassphrase()
        }

        assertEquals(
            "Failed to decrypt BD passphrase",
            thrown.message
        )

        assertSame(exception, thrown.cause)
    }

    // 11. Stored passphrase should not be plaintext
    @Test
    fun getOrCreatePassphrase_doesNotStorePlaintextPassphrase() {

        every {
            cryptoManager.encryptSafe(any())
        } returns CryptoResult.Success(
            EncryptedData("encrypted_value", "test_iv")
        )

        val passphrase =
            passphraseManager.getOrCreatePassphrase()

        val storedValue = prefs.getString(
            "encrypted_db_passphrase",
            null
        )

        val storedIv = prefs.getString(
            "encrypted_db_passphrase_iv",
            null
        )

        assertNotNull(storedValue)
        assertNotNull(storedIv)

        assertNotEquals(
            Base64.encodeToString(passphrase, Base64.DEFAULT),
            storedValue
        )
    }

}