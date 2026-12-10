package com.hardik.safehaven.core

import android.content.Context
import android.content.SharedPreferences
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.hardik.safehaven.data.security.CryptoManager
import com.hardik.safehaven.data.security.DatabasePassphraseManager
import junit.framework.TestCase.assertEquals
import org.junit.After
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
}