package com.hardik.safehaven.core

import android.content.Context
import android.content.SharedPreferences
import androidx.test.core.app.ApplicationProvider
import com.hardik.safehaven.data.security.CryptoManager
import com.hardik.safehaven.data.security.CryptoResult
import com.hardik.safehaven.data.security.DatabasePassphraseManager
import com.hardik.safehaven.data.security.EncryptedData
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import junit.framework.TestCase.assertEquals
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

}