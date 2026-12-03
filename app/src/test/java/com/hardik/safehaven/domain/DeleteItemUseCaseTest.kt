package com.hardik.safehaven.domain

import com.hardik.safehaven.domain.repository.SecureItemRepository
import com.hardik.safehaven.domain.usecase.DeleteItemUseCase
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
class DeleteItemUseCaseTest {

    private val repository: SecureItemRepository = mockk()

    private lateinit var deleteItemUseCase: DeleteItemUseCase

    // TEST 1: Delete item successfully
    @Test
    fun deleteItemUseCase_deleteItem_callsRepositorySuccessfully() =
        runTest {

            // Arrange
            val itemId = "doc_101"

            coEvery {
                repository.deleteItem(itemId)
            } just Runs

            deleteItemUseCase = DeleteItemUseCase(repository)

            // Act
            deleteItemUseCase(itemId)

            // Assert
            coVerify(exactly = 1) {
                repository.deleteItem(itemId)
            }

        }

    // TEST 2: Delete item uses correct ID
    @Test
    fun deleteItemUseCase_deleteItem_usesCorrectItemId() =
        runTest {

            // Arrange
            val itemId = "doc_202"

            coEvery {
                repository.deleteItem(itemId)
            } just Runs

            deleteItemUseCase = DeleteItemUseCase(repository)

            // Act
            deleteItemUseCase(itemId)

            // Assert
            coVerify(exactly = 1) {
                repository.deleteItem("doc_202")
            }

            coVerify(exactly = 0) {
                repository.deleteItem("doc_101")
            }
        }

    // TEST 3: Repository throws exception
    @Test
    fun deleteItemUseCase_repositoryThrowsException_propagatesException() =
        runTest {

            // Arrange
            val itemId = "doc_101"

            coEvery {
                repository.deleteItem(itemId)
            } throws RuntimeException("Delete failed")

            deleteItemUseCase = DeleteItemUseCase(repository)

            // Act + Assert
            val exception = assertFailsWith<RuntimeException> {
                deleteItemUseCase(itemId)
            }

            assertEquals("Delete failed", exception.message)

            coVerify(exactly = 1) {
                repository.deleteItem(itemId)
            }
        }
}