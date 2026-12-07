package com.hardik.safehaven.domain

import com.hardik.safehaven.domain.usecase.ValidateItemUseCase
import com.hardik.safehaven.domain.validation.ValidationResult
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import kotlin.test.assertEquals

@RunWith(JUnit4::class)
class ValidateItemUseCaseTest {

    private lateinit var validateItemUseCase: ValidateItemUseCase

    @Before
    fun setUp() {
        validateItemUseCase = ValidateItemUseCase()
    }

    // TEST 1 : Empty title
    @Test
    fun validateItemUseCase_emptyTitle_returnsError() {

        // Act
        val result = validateItemUseCase(
            title = "",
            content = "Passport details"
        )

        // Assert
        assertEquals(
            ValidationResult.Error("Title cannot be empty"),
            result
        )
    }

    // TEST 2: Whitespace title
    @Test
    fun validateItemUseCase_blankTitle_returnsError() {

        // Act
        val result = validateItemUseCase(
            title = "   ",
            content = "Passport details"
        )

        // Assert
        assertEquals(
            ValidationResult.Error("Title cannot be empty"),
            result
        )
    }

    // TEST 3: Empty content
    @Test
    fun validateItemUseCase_emptyContent_returnsError() {

        // Act
        val result = validateItemUseCase(
            title = "Passport",
            content = ""
        )

        // Assert
        assertEquals(
            ValidationResult.Error("Content cannot be empty"),
            result
        )

    }

    // TEST 4: Whitespace content
    @Test
    fun validateItemUseCase_blankContent_returnsError() {

        // Act
        val result = validateItemUseCase(
            title = "Passport",
            content = "   "
        )

        // Assert
        assertEquals(
            ValidationResult.Error("Content cannot be empty"),
            result
        )
    }

    // TEST 5: Title shorter than 4 characters
    @Test
    fun validateItemUseCase_shortTitle_returnsError() {

        // Act
        val result = validateItemUseCase(
            title = "ID",
            content = "Passport details"
        )

        // Assert
        assertEquals(
            ValidationResult.Error("title too short"),
            result
        )
    }

    // TEST 6: Title exactly 4 characters
    @Test
    fun validateItemUseCase_titleExactlyFourCharacters_returnsSuccess() {

        // Act
        val result = validateItemUseCase(
            title = "ABCD",
            content = "Passport details"
        )

        // Assert
        assertEquals(
            ValidationResult.Success,
            result
        )
    }

    // TEST 7: Valid title and content
    @Test
    fun validateItemUseCase_validInputs_returnsSuccess() {

        // Act
        val result = validateItemUseCase(
            title = "Passport",
            content = "Passport details"
        )

        // Assert
        assertEquals(
            ValidationResult.Success,
            result
        )
    }

}