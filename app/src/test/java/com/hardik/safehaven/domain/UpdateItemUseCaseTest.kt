package com.hardik.safehaven.domain

import com.hardik.safehaven.domain.model.ItemType
import com.hardik.safehaven.domain.model.SecureItem
import com.hardik.safehaven.domain.repository.SecureItemRepository
import com.hardik.safehaven.domain.usecase.UpdateItemUseCase
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@RunWith(JUnit4::class)
@OptIn(ExperimentalCoroutinesApi::class)
class UpdateItemUseCaseTest {

    private val repository: SecureItemRepository = mockk()

    private lateinit var updateItemUseCase: UpdateItemUseCase

    private fun createTestSecureItem(
        id: String = "doc_101",
        title: String = "Updated Passport",
        content: String = "Updated content",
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

    // TEST 1: Update item successfully
    @Test
    fun updateItemUseCase_updateItem_callsRepositorySuccessfully() =
        runTest {

            // Arrange
            val testItem = createTestSecureItem()

            coEvery {
                repository.updateItem(testItem)
            } just Runs

            updateItemUseCase = UpdateItemUseCase(repository)

            // Act
            updateItemUseCase(testItem)

            // Assert
            coVerify(exactly = 1) {
                repository.updateItem(testItem)
            }
        }

    // TEST 2: Update correct item
    @Test
    fun updateItemUseCase_updateItem_passesCorrectUpdatedItem() =
        runTest {

            // Arrange
            val updatedItem = createTestSecureItem(
                id = "doc_202",
                title = "Updated Driving Licence",
                content = "New licence details"
            )

            coEvery {
                repository.updateItem(updatedItem)
            } just Runs

            updateItemUseCase = UpdateItemUseCase(repository)

            // Act
            updateItemUseCase(updatedItem)

            // Assert
            coVerify(exactly = 1) {
                repository.updateItem(
                    match {
                        it.id == "doc_202" &&
                                it.title == "Updated Driving Licence" &&
                                it.content == "New licence details"
                    }
                )
            }
        }

    // TEST 3: Repository throws exception
    @Test
    fun updateItemUseCase_repositoryThrowsException_propagatesException() =
        runTest {

            // Arrange
            val testItem = createTestSecureItem()

            coEvery {
                repository.updateItem(testItem)
            } throws RuntimeException("Update failed")

            updateItemUseCase = UpdateItemUseCase(repository)

            // Act + Assert
            val exception = assertFailsWith<RuntimeException> {
                updateItemUseCase(testItem)
            }

            assertEquals("Update failed", exception.message)

            coVerify(exactly = 1) {
                repository.updateItem(testItem)
            }
        }

}