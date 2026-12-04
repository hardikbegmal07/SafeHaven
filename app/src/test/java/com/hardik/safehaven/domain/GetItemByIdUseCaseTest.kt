package com.hardik.safehaven.domain

import com.hardik.safehaven.domain.model.ItemType
import com.hardik.safehaven.domain.model.SecureItem
import com.hardik.safehaven.domain.repository.SecureItemRepository
import com.hardik.safehaven.domain.usecase.GetItemByIdUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@RunWith(JUnit4::class)
class GetItemByIdUseCaseTest {

    private val repository: SecureItemRepository = mockk()

    private lateinit var getItemByIdUseCase: GetItemByIdUseCase

    private val itemId = "doc_101"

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

    // TEST 1: Return item successfully
    @Test
    fun getItemByIdUseCase_itemExists_returnsItem() = runTest {

        // Arrange
        val testItem = createTestSecureItem()

        every {
            repository.getItemById(itemId)
        } returns flowOf(testItem)

        getItemByIdUseCase = GetItemByIdUseCase(repository)

        // Act
        val result = getItemByIdUseCase(itemId).first()

        // Assert
        assertNotNull(result)
        assertEquals(itemId, result.id)
        assertEquals("Passport", result.title)
        assertEquals("Test content", result.content)

        verify(exactly = 1) {
            repository.getItemById(itemId)
        }
    }

    // TEST 2: Item does not exist
    @Test
    fun getItemByIdUseCase_itemDoesNotExists_returnsNull() = runTest {

        // Arrange
        every {
            repository.getItemById(itemId)
        } returns flowOf(null)

        getItemByIdUseCase = GetItemByIdUseCase(repository)

        // Act
        val result = getItemByIdUseCase(itemId).first()

        // Assert
        assertNull(result)

        verify(exactly = 1) {
            repository.getItemById(itemId)
        }

    }

    // TEST 3: Repository throws exception
    @Test
    fun getItemByIdUseCase_repositoryThrowsException_propagatesException() =
        runTest {

            // Arrange
            every {
                repository.getItemById(itemId)
            } returns flow {
                throw RuntimeException("Database failure")
            }

            getItemByIdUseCase = GetItemByIdUseCase(repository)

            // Act + Assert
            val exception = assertFailsWith<RuntimeException> {
                getItemByIdUseCase(itemId).first()
            }

            assertEquals("Database failure", exception.message)
        }

}