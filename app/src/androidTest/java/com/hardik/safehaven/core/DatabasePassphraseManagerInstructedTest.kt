package com.hardik.safehaven.core

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.hardik.safehaven.data.security.CryptoManager
import com.hardik.safehaven.data.security.DatabasePassphraseManager
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertNotNull
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabasePassphraseManagerInstructedTest {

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

        cryptoManager = CryptoManager()

        passphraseManager = DatabasePassphraseManager(context, cryptoManager)
    }

    @After
    fun tearDown() {
        prefs.edit().clear().commit()
    }

    // TEST 1: Generate 32-byte passphrase
    @Test
    fun getOrCreatePassphrase_generates32BytePassphrase() {

        val passphrase =
            passphraseManager.getOrCreatePassphrase()

        assertEquals(32, passphrase.size)
    }

    // TEST 2: Passphrase should be persisted
    @Test
    fun getOrCreatePassphrase_storesEncryptedPassphrase() {

        val passphrase = passphraseManager.getOrCreatePassphrase()

        val storedCipher = prefs.getString(
            "encrypted_db_passphrase",
            null
        )

        val storedIv = prefs.getString(
            "encrypted_db_passphrase_iv",
            null
        )

        assertNotNull(storedCipher)
        assertNotNull(storedIv)

        assertFalse(
            storedCipher.isNullOrEmpty()
        )

        assertFalse(
            storedIv.isNullOrEmpty()
        )

        val encodedPassphrase = Base64.encodeToString(
            passphrase,
            Base64.DEFAULT
        )

        assertNotEquals(
            encodedPassphrase,
            storedCipher
        )
    }

    // TEST 3: Retrieve the same passphrase
    @Test
    fun getOrCreatePassphrase_calledTwice_returnsSamePassphrase() {

        val firstPassphrase = passphraseManager.getOrCreatePassphrase()

        val secondPassphrase = passphraseManager.getOrCreatePassphrase()

        assertArrayEquals(
            firstPassphrase,
            secondPassphrase
        )

    }

    // TEST 4: Retrieve passphrase using a new manager instance
    @Test
    fun getOrCreatePassphrase_newManagerInstance_returnsSamePassphrase() {

        val firstPassphrase = passphraseManager.getOrCreatePassphrase()

        val newCryptoManager = CryptoManager()

        val newPassphraseManager = DatabasePassphraseManager(context, newCryptoManager)

        val secondPassphrase =
            newPassphraseManager.getOrCreatePassphrase()

        assertArrayEquals(
            firstPassphrase,
            secondPassphrase
        )
    }

    // TEST 5: Stored ciphertext should be decryptable
    @Test
    fun getOrCreatePassphrase_storedCiphertext_canBeDecrypted() {

        val originalPassphrase =
            passphraseManager.getOrCreatePassphrase()

        val storedCipher = prefs.getString(
            "encrypted_db_passphrase",
            null
        )!!

        val storedIv = prefs.getString(
            "encrypted_db_passphrase_iv",
            null
        )!!

        val decryptedBase64 = cryptoManager.decrypt(
            storedCipher,
            storedIv
        )

        val decryptedPassphrase = Base64.decode(
            decryptedBase64,
            Base64.DEFAULT
        )

        assertArrayEquals(
            originalPassphrase,
            decryptedPassphrase
        )
    }
}