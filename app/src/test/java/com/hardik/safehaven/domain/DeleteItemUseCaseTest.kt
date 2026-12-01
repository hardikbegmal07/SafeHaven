package com.hardik.safehaven.domain

import com.hardik.safehaven.domain.repository.SecureItemRepository
import com.hardik.safehaven.domain.usecase.DeleteItemUseCase
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
@OptIn(ExperimentalCoroutinesApi::class)
class DeleteItemUseCaseTest {

    private val repository: SecureItemRepository = mockk()

    private lateinit var deleteItemUseCase: DeleteItemUseCase

}