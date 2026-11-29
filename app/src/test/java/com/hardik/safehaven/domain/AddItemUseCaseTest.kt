package com.hardik.safehaven.domain

import com.hardik.safehaven.domain.model.ItemType
import com.hardik.safehaven.domain.model.SecureItem
import com.hardik.safehaven.domain.repository.SecureItemRepository
import com.hardik.safehaven.domain.usecase.AddItemUseCase
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@RunWith(JUnit4::class)
@OptIn(ExperimentalCoroutinesApi::class)
class AddItemUseCaseTest {

    // Mock repository because we are testing AddItemUseCase independently.
    private val repository: SecureItemRepository = mockk()

    private lateinit var addItemUseCase: AddItemUseCase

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

    // TEST 1: Item added successfully
    @Test
    fun addItemUseCase_addItem_callsRepositorySuccessfully() =
        runTest {

            // Arrange
            val testItem = createTestSecureItem()

            coEvery {
                repository.addItem(testItem)
            } just Runs

            addItemUseCase = AddItemUseCase(repository)

            // Act
            addItemUseCase(testItem)

            // Assert
            coVerify(exactly = 1) {
                repository.addItem(testItem)
            }

        }

    // TEST 2: Repository throws exception
    @Test
    fun addItemUseCase_repositoryThrowsException_propagatesException() =
        runTest {
            // Arrange
            val testItem = createTestSecureItem()

            coEvery {
                repository.addItem(testItem)
            } throws RuntimeException("Database failure")

            addItemUseCase = AddItemUseCase(repository)

            // Act + Assert
            val exception = assertFailsWith<RuntimeException> {
                addItemUseCase(testItem)
            }

            assertEquals(
                "Database failure",
                exception.message
            )

            coVerify(exactly = 1) {
                repository.addItem(testItem)
            }
        }

}