package com.hardik.safehaven.feature

import com.hardik.safehaven.core.ui.state.UiState
import com.hardik.safehaven.domain.model.ItemType
import com.hardik.safehaven.domain.model.SecureItem
import com.hardik.safehaven.domain.usecase.DeleteItemUseCase
import com.hardik.safehaven.domain.usecase.GetItemByIdUseCase
import com.hardik.safehaven.feature_view.ViewItemViewModel
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
@OptIn(ExperimentalCoroutinesApi::class)
class ViewItemViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // Mock dependencies because we are testing ViewItemViewModel independently.
    private val getItemByIdUseCase: GetItemByIdUseCase = mockk()
    private val deleteItemUseCase: DeleteItemUseCase = mockk()

    private lateinit var viewModel: ViewItemViewModel

    private val testItemId = "doc_101"

    // Helper function to create sample documents.
    private fun createTestSecureItem(
        id: String = "doc_101",
        title: String = "Passport",
        content: String = "Test content",
        type: ItemType = ItemType.ID
    ): SecureItem {

        return SecureItem(
            id = id,
            title = title,
            content = content,
            type = type.name,
            createdAt = 1730000000000L
        )
    }

    // TEST 1: Initial state should be Loading
    @Test
    fun viewItemViewModel_initialState_returnsLoading() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            every {
                getItemByIdUseCase(testItemId)
            } returns flow { awaitCancellation() }

            // Act
            viewModel = ViewItemViewModel(
                testItemId,
                getItemByIdUseCase,
                deleteItemUseCase
            )

            // Assert
            assertTrue(viewModel.uiState.value is UiState.Loading)
        }

    // TEST 2: Item available should return Success
    @Test
    fun viewItemViewModel_itemAvailable_returnsSuccessState() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            val testItem = createTestSecureItem(
                id = testItemId,
                title = "Passport",
                type = ItemType.ID
            )

            every {
                getItemByIdUseCase(testItemId)
            } returns flowOf(testItem)

            viewModel = ViewItemViewModel(
                testItemId,
                getItemByIdUseCase,
                deleteItemUseCase
            )

            val job = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                viewModel.uiState.collect { }
            }

            // Act
            advanceUntilIdle()

            // Assert
            val state = viewModel.uiState.value

            assertTrue(state is UiState.Success)

            val result = (state as UiState.Success).data

            assertEquals(testItemId, result.id)
            assertEquals("Passport", result.title)
            assertEquals("Test content", result.content)
            assertEquals(ItemType.ID.name, result.type)

            job.cancel()

        }

    // TEST 3: Item not available should return Error
    @Test
    fun viewItemViewModel_itemNotFound_returnsErrorState() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            every {
                getItemByIdUseCase(testItemId)
            } returns flowOf(null)

            viewModel = ViewItemViewModel(
                testItemId,
                getItemByIdUseCase,
                deleteItemUseCase
            )

            val job = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                viewModel.uiState.collect { }
            }

            // Act
            advanceUntilIdle()

            // Assert
            val state = viewModel.uiState.value

            assertTrue(state is UiState.Error)

            assertEquals(
                "Item not found",
                (state as UiState.Error).message
            )

            job.cancel()
        }

    // TEST 4: delete item should call DeleteItemUseCase
    @Test
    fun viewItemViewModel_deleteItem_callsDeleteItemUseCase() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            coEvery {
                deleteItemUseCase(testItemId)
            } just Runs

            every {
                getItemByIdUseCase(testItemId)
            } returns flowOf(createTestSecureItem())

            viewModel = ViewItemViewModel(
                testItemId,
                getItemByIdUseCase,
                deleteItemUseCase
            )

            // Act
            viewModel.deleteItem()

            advanceUntilIdle()

            // Assert
            coVerify(exactly = 1) {
                deleteItemUseCase(testItemId)
            }

        }

    // TEST 5: Delete item should use the correct item ID
    @Test
    fun viewItemViewModel_deleteItem_usesCorrectItemId() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            val anotherItemId = "doc_202"

            coEvery {
                deleteItemUseCase(anotherItemId)
            } just Runs

            every {
                getItemByIdUseCase(anotherItemId)
            } returns flowOf(createTestSecureItem(id = anotherItemId))

            viewModel = ViewItemViewModel(
                anotherItemId,
                getItemByIdUseCase,
                deleteItemUseCase
            )

            // Act
            viewModel.deleteItem()

            advanceUntilIdle()

            // Assert
            coVerify(exactly = 1) {
                deleteItemUseCase(anotherItemId)
            }
        }

    // TEST 6: Flow emits updated item should return updated Success
    @Test
    fun viewItemViewModel_itemUpdated_returnsUpdatedSuccessState() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            val initialItem = createTestSecureItem(
                id = testItemId,
                title = "Passport"
            )

            val updatedItem = createTestSecureItem(
                id = testItemId,
                title = "Updated Passport"
            )

            every {
                getItemByIdUseCase(testItemId)
            } returns flowOf(initialItem, updatedItem)

            viewModel = ViewItemViewModel(
                testItemId,
                getItemByIdUseCase,
                deleteItemUseCase
            )

            val job = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                viewModel.uiState.collect { }
            }

            // Act
            advanceUntilIdle()

            // Assert
            val state = viewModel.uiState.value

            assertTrue(state is UiState.Success)

            val result = (state as UiState.Success).data

            assertEquals("Updated Passport", result.title)

            job.cancel()
        }

    @Test
    fun viewItemViewModel_database_ThrowsException_returnsErrorState() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            every {
                getItemByIdUseCase(testItemId)
            } returns flow { throw RuntimeException("Database failure") }

            viewModel = ViewItemViewModel(
                testItemId,
                getItemByIdUseCase,
                deleteItemUseCase
            )

            val job = backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                viewModel.uiState.collect { }
            }

            // Act
            advanceUntilIdle()

            // Assert
            val state = viewModel.uiState.value

            assertTrue(state is UiState.Error)

            assertEquals(
                "Failed to load item",
                (state as UiState.Error).message
            )

            job.cancel()

        }

}