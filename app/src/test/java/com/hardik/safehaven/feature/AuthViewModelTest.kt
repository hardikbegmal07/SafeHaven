package com.hardik.safehaven.feature

import com.hardik.safehaven.feature_auth.AuthViewModel
import com.hardik.safehaven.feature_auth.auth.AuthState
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class AuthViewModelTest {

    // create the actual viewModel
    private lateinit var viewModel: AuthViewModel

    // Initial authentication state should be Locked
    @Test
    fun authViewModel_initialState_returnsLocked() {

        // Arrange
        viewModel = AuthViewModel()

        // Assert
        assertEquals(
            AuthState.Locked,
            viewModel.authState.value
        )

    }

    // Initial authentication trigger should be zero
    @Test
    fun authViewModel_initialTrigger_returnsZero() {

        // Arrange
        viewModel = AuthViewModel()

        // Assert
        assertEquals(0, viewModel.authTrigger.value)

    }

    // Unlock should change the authentication state
    @Test
    fun authViewModel_unlock_changesStateToUnlocked() {

        // Arrange
        viewModel = AuthViewModel()

        // Act
        viewModel.unlock()

        // Assert
        assertEquals(
            AuthState.Unlocked,
            viewModel.authState.value
        )
    }

    // Lock should change the authentication state
    @Test
    fun authViewModel_lock_changesStateToLocked() {

        // Arrange
        viewModel = AuthViewModel()

        // First unlock the ViewModel.
        viewModel.unlock()

        // Act
        viewModel.lock()

        // Assert
        assertEquals(
            AuthState.Locked,
            viewModel.authState.value
        )
    }

    // lock should increment authentication trigger
    @Test
    fun authViewModel_lock_incrementAuthTrigger() {

        // Arrange
        viewModel = AuthViewModel()

        // Act
        viewModel.lock()

        // Assert
        assertEquals(1, viewModel.authTrigger.value)
    }

    // Multiple lock calls should increment trigger
    @Test
    fun authViewModel_multipleLockCalls_incrementTriggerEachTime() {

        // Arrange
        viewModel = AuthViewModel()

        // Act
        viewModel.lock()
        viewModel.lock()
        viewModel.lock()

        // Assert
        assertEquals(3, viewModel.authTrigger.value)
    }

    // Unlock should not increment authentication trigger
    @Test
    fun authViewModel_unlock_doesNotIncrementAuthTrigger() {

        // Arrange
        viewModel = AuthViewModel()

        // Act
        viewModel.unlock()

        // Assert
        assertEquals(0, viewModel.authTrigger.value)
    }

    // Lock after unlock should reset state and increment trigger
    @Test
    fun authViewModel_lockAfterUnlock_resetStateAndIncrementsTrigger() {

        // Arrange
        viewModel = AuthViewModel()

        // Act
        viewModel.unlock()

        viewModel.lock()

        // Assert
        assertEquals(
            AuthState.Locked,
            viewModel.authState.value
        )

        assertEquals(1, viewModel.authTrigger.value)

    }

}