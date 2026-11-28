package com.hardik.safehaven.feature

import com.hardik.safehaven.domain.model.ItemType
import com.hardik.safehaven.domain.model.SecureItem
import com.hardik.safehaven.domain.usecase.AddItemUseCase
import com.hardik.safehaven.domain.usecase.GetItemByIdUseCase
import com.hardik.safehaven.domain.usecase.UpdateItemUseCase
import com.hardik.safehaven.domain.usecase.ValidateItemUseCase
import com.hardik.safehaven.domain.validation.ValidationResult
import com.hardik.safehaven.feature_add.AddItemViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

// we mock the use cases because we want to verify whether the viewModel calls them correctly.
// Why do we use coEvery and coVerify?
//   MockK function	            Purpose
//   every { }	        Mock a normal, non-suspending function
//   coEvery { }     	Mock a suspend function
//   verify { }	        Verify a normal function call
//   coVerify { }	    Verify a suspend function call

@RunWith(JUnit4::class)
@OptIn(ExperimentalCoroutinesApi::class)
class AddItemViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // Mock all dependencies because we are testing AddItemViewModel independently.
    private val addItemUseCase: AddItemUseCase = mockk()
    private val updateItemUseCase: UpdateItemUseCase = mockk()
    private val validateItemUseCase: ValidateItemUseCase = mockk()
    private val getItemByIdUseCase: GetItemByIdUseCase = mockk()

    private lateinit var viewModel: AddItemViewModel

    // Helper function to create test documents.
    private fun createTestSecureItem(
        id: String = "doc_101",
        title: String = "Passport",
        content: String = "Test content",
        type: ItemType = ItemType.ID,
        imageData: ByteArray? = null,
        mimeType: String? = null
    ): SecureItem {

        return SecureItem(
            id = id,
            title = title,
            content = content,
            type = type.name,
            createdAt = 1730000000000L,
            imageData = imageData,
            mimeType = mimeType
        )
    }

    // initial state when adding a new item
    @Test
    fun addItemViewModel_initialState_returnsDefaultValues() =

        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            viewModel = AddItemViewModel(
                addItemUseCase,
                updateItemUseCase,
                validateItemUseCase,
                getItemByIdUseCase
            )

            // Assert
            assertEquals("", viewModel.title)
            assertEquals("", viewModel.content)
            assertEquals(ItemType.NOTE, viewModel.type)
            assertNull(viewModel.error.value)
            assertNull(viewModel.existingImageData)

        }

    // Load an existing item for editing
    @Test
    fun addItemViewModel_existingItem_loadsItemDetails() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            val existingItem = createTestSecureItem(
                id = "doc_101",
                title = "Driving Licence",
                content = "Personal identification document",
                type = ItemType.ID
            )

            every {
                getItemByIdUseCase("doc_101")
            } returns flowOf(existingItem)

            // Act
            viewModel = AddItemViewModel(
                addItemUseCase,
                updateItemUseCase,
                validateItemUseCase,
                getItemByIdUseCase,
                editItemId = "doc_101"
            )

            advanceUntilIdle()

            // Assert
            assertEquals("Driving Licence", viewModel.title)
            assertEquals(
                "Personal identification document",
                viewModel.content
            )
            assertEquals(ItemType.ID, viewModel.type)

//            verify {
//                getItemByIdUseCase("doc_101")
//            }

        }

    // Invalid stored item type falls back to NOTE
    @Test
    fun addItemViewModel_invalidStoredType_returnsDefaultNoteType() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            val existingItem = createTestSecureItem(
                id = "doc_101"
            ).copy(type = "INVALID_TYPE")

            every {
                getItemByIdUseCase("doc_101")
            } returns flowOf(existingItem)

            // Act
            viewModel = AddItemViewModel(
                addItemUseCase,
                updateItemUseCase,
                validateItemUseCase,
                getItemByIdUseCase,
                editItemId = "doc_101"
            )

            advanceUntilIdle()

            // Assert
            assertEquals(ItemType.NOTE, viewModel.type)

        }


    // selecting a new image
    @Test
    fun addItemViewModel_imageSelected_updatesImageData() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            val imageBytes = byteArrayOf(1, 2, 3, 4)
            val mimeType = "image/jpeg"

            viewModel = AddItemViewModel(
                addItemUseCase,
                updateItemUseCase,
                validateItemUseCase,
                getItemByIdUseCase
            )

            // Act
            viewModel.imageSelected(imageBytes, mimeType)

            // Assert
            // The ViewModel removes the old image preview
            // after a new image has been selected.
            assertNull(viewModel.existingImageData)
        }

    // Validation failure should not save the item
    @Test
    fun addItemViewModel_validationFails_returnsError() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            viewModel = AddItemViewModel(
                addItemUseCase,
                updateItemUseCase,
                validateItemUseCase,
                getItemByIdUseCase
            )

            viewModel.title = ""
            viewModel.content = ""

            every {
                validateItemUseCase("", "")
            } returns ValidationResult.Error("Title is required")

            var successCalled = false

            // Act
            viewModel.saveItem {
                successCalled = true
            }

            advanceUntilIdle()

            // Assert
            assertEquals("Title is required", viewModel.error.value)
            assertFalse(successCalled)

            coVerify(exactly = 0) {
                addItemUseCase(any())
            }
        }

    // Successful validation should add a new item
    @Test
    fun addItemViewModel_validItem_addsItemSuccessfully() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            viewModel = AddItemViewModel(
                addItemUseCase,
                updateItemUseCase,
                validateItemUseCase,
                getItemByIdUseCase
            )

            viewModel.title = "Personal Notes"
            viewModel.content = "My private notes"
            viewModel.type = ItemType.NOTE

            every {
                validateItemUseCase("Personal Notes", "My private notes")
            } returns ValidationResult.Success

            coEvery {
                addItemUseCase(any())
            } returns Unit

            var successCalled = true

            // Act
            viewModel.saveItem {
                successCalled = true
            }

            advanceUntilIdle()

            // Assert
            coVerify(exactly = 1) {
                addItemUseCase(
                    match {
                        it.title == "Personal Notes" &&
                                it.content == "My private notes" &&
                                it.type == ItemType.NOTE.name
                    }
                )
            }

            assertTrue(successCalled)
        }

    // Successful edit should update existing item
    @Test
    fun addItemViewModel_validEditedItem_updatesItemSuccessfully() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            val existingItem = createTestSecureItem(
                id = "doc_101",
                title = "Old Title",
                content = "Old Content",
                type = ItemType.ID
            )

            every {
                getItemByIdUseCase("doc_101")
            } returns flowOf(existingItem)

            viewModel = AddItemViewModel(
                addItemUseCase,
                updateItemUseCase,
                validateItemUseCase,
                getItemByIdUseCase,
                editItemId = "doc_101"
            )

            advanceUntilIdle()

            viewModel.title = "Updated Title"
            viewModel.content = "Updated Content"
            viewModel.type = ItemType.PASSWORD

            every {
                validateItemUseCase("Updated Title", "Updated Content")
            } returns ValidationResult.Success

            coEvery {
                updateItemUseCase(any())
            } returns Unit

            var successCalled = false

            // Act
            viewModel.saveItem {
                successCalled = true
            }

            advanceUntilIdle()

            // Assert
            coVerify(exactly = 1) {
                updateItemUseCase(
                    match {
                        it.id == "doc_101" &&
                                it.title == "Updated Title" &&
                                it.content == "Updated Content" &&
                                it.type == ItemType.PASSWORD.name
                    }
                )
            }

            assertTrue(successCalled)

            // Adding a new item should not happen in edit mode.
            coVerify(exactly = 0) {
                addItemUseCase(any())
            }
        }

    // Save an item with a newly selected image
    @Test
    fun addItemViewModel_imageSelected_savesImageWithItem() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            val imageBytes = byteArrayOf(10, 20, 30, 40)
            val mimeType = "image/png"

            viewModel = AddItemViewModel(
                addItemUseCase,
                updateItemUseCase,
                validateItemUseCase,
                getItemByIdUseCase
            )

            viewModel.title = "My Document"
            viewModel.content = "Document details"

            viewModel.imageSelected(imageBytes, mimeType)

            every {
                validateItemUseCase("My Document", "Document details")
            } returns ValidationResult.Success

            coEvery {
                addItemUseCase(any())
            } returns Unit

            // Act
            viewModel.saveItem { }

            advanceUntilIdle()

            // Assert
            coVerify(exactly = 1) {
                addItemUseCase(
                    match {
                        it.imageData?.contentEquals(imageBytes) == true &&
                                it.mimeType == mimeType
                    }
                )
            }
        }

    // Existing item not found during edit
    @Test
    fun addItemViewModel_existingItemNotFound_doesNotUpdateItem() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            every {
                getItemByIdUseCase("doc_101")
            } returns flowOf(null)

            viewModel = AddItemViewModel(
                addItemUseCase,
                updateItemUseCase,
                validateItemUseCase,
                getItemByIdUseCase,
                editItemId = "doc_101"
            )

            advanceUntilIdle()

            viewModel.title = "Updated Title"
            viewModel.content = "Updated Content"

            every {
                validateItemUseCase("Updated Title", "Updated Content")
            } returns ValidationResult.Success

            var successCalled = false

            // Act
            viewModel.saveItem {
                successCalled = true
            }

            advanceUntilIdle()

            // Assert
            // No item should be updated.
            coVerify(exactly = 0) {
                updateItemUseCase(any())
            }

            // No new item should be added
            coVerify(exactly = 0) {
                addItemUseCase(any())
            }

            // navigation callback should not execute
            assertFalse(successCalled)

            // viewmodel should expose the appropriate error.
            assertEquals("Item not found", viewModel.error.value)
        }
}