package com.hardik.safehaven.domain

import com.hardik.safehaven.domain.model.ItemType
import com.hardik.safehaven.domain.model.SecureItem
import com.hardik.safehaven.domain.repository.SecureItemRepository
import com.hardik.safehaven.domain.usecase.GetItemsUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import kotlin.test.Test
import kotlin.test.assertFailsWith

@RunWith(JUnit4::class)
class GetItemUseCaseTest {

    private val repository: SecureItemRepository = mockk()

    private lateinit var getItemsUseCase: GetItemsUseCase

    private fun createTestSecureItem(
        id: String,
        title: String,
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

    // TEST 1: Return all available items
    @Test
    fun getItemsUseCase_itemsAvailable_returnsItems() = runTest {

        // Arrange
        val testItems = listOf(
            createTestSecureItem(
                id = "doc_101",
                title = "Passport"
            ),
            createTestSecureItem(
                id = "doc_102",
                title = "Personal Notes",
                type = ItemType.NOTE
            ),
            createTestSecureItem(
                id = "doc_103",
                title = "Gmail Password",
                type = ItemType.PASSWORD
            )
        )

        every {
            repository.getItems()
        } returns flowOf(testItems)

        getItemsUseCase = GetItemsUseCase(repository)

        // Act
        val result = getItemsUseCase().first()

        // Assert
        assertEquals(3, result.size)

        assertEquals("doc_101", result[0].id)
        assertEquals("doc_102", result[1].id)
        assertEquals("doc_103", result[2].id)

        assertEquals("Passport", result[0].title)
        assertEquals("Personal Notes", result[1].title)

        verify(exactly = 1) {
            repository.getItems()
        }
    }

    // TEST 2: Return empty list
    @Test
    fun getItemsUseCase_noItemsAvailable_returnsEmptyList() =
        runTest {

            // Arrange
            every {
                repository.getItems()
            } returns flowOf(emptyList())

            getItemsUseCase = GetItemsUseCase(repository)

            // Act
            val result = getItemsUseCase().first()

            // Assert
            assertTrue(result.isEmpty())

            verify(exactly = 1) {
                repository.getItems()
            }
        }

    // TEST 3: Repository throws exception
    @Test
    fun getItemsUseCase_repositoryThrowsException_propagatesException() =
        runTest {

            // Arrange
            every {
                repository.getItems()
            } returns flow {
                throw RuntimeException("Database failure")
            }

            getItemsUseCase = GetItemsUseCase(repository)

            // Act + Assert
            val exception = assertFailsWith<RuntimeException> {
                getItemsUseCase().first()
            }

            assertEquals("Database failure", exception.message)
        }

}