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
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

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

}