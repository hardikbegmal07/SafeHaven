package com.hardik.safehaven

import com.hardik.safehaven.core.ui.state.UiState
import com.hardik.safehaven.domain.model.ItemType
import com.hardik.safehaven.domain.model.SecureItem
import com.hardik.safehaven.domain.usecase.DeleteItemUseCase
import com.hardik.safehaven.domain.usecase.GetItemByIdUseCase
import com.hardik.safehaven.feature_view.ViewItemViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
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

    // Initial state should be Loading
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

}