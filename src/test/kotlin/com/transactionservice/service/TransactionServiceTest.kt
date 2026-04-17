package com.transactionservice.service

import com.transactionservice.dto.CreateTransactionRequest
import com.transactionservice.dto.PatchTransactionRequest
import com.transactionservice.dto.UpdateTransactionRequest
import com.transactionservice.entity.Transaction
import com.transactionservice.entity.TransactionStatus
import com.transactionservice.exception.InvalidTransactionException
import com.transactionservice.exception.TransactionNotFoundException
import com.transactionservice.repository.TransactionRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

/** Unit tests for [TransactionService] using Mockito. */
@ExtendWith(MockitoExtension::class)
class TransactionServiceTest {

    @Mock
    lateinit var repository: TransactionRepository

    @InjectMocks
    lateinit var service: TransactionService

    private val sampleId = UUID.randomUUID()
    private val now = LocalDateTime.now()

    private fun sampleEntity() = Transaction(
        id = sampleId,
        transactionId = "TXN-100",
        amount = BigDecimal("250.00"),
        currency = "USD",
        description = "Sample",
        transactionDate = now,
        status = TransactionStatus.PENDING
    )

    @Test
    fun `create - should save and return response`() {
        val request = CreateTransactionRequest(
            transactionId = "TXN-100",
            amount = BigDecimal("250.00"),
            currency = "usd",
            description = "Sample"
        )
        whenever(repository.findByTransactionId("TXN-100")).thenReturn(null)
        whenever(repository.save(any<Transaction>())).thenReturn(sampleEntity())

        val result = service.create(request)

        assertEquals("TXN-100", result.transactionId)
        assertEquals(BigDecimal("250.00"), result.amount)
        assertEquals("USD", result.currency)
        verify(repository).save(any())
    }

    @Test
    fun `create - should throw on duplicate transactionId`() {
        val request = CreateTransactionRequest(
            transactionId = "TXN-100",
            amount = BigDecimal("250.00"),
            currency = "USD",
            description = "Dup"
        )
        whenever(repository.findByTransactionId("TXN-100")).thenReturn(sampleEntity())

        assertThrows<InvalidTransactionException> { service.create(request) }
    }

    @Test
    fun `findById - should return response when found`() {
        whenever(repository.findById(sampleId)).thenReturn(Optional.of(sampleEntity()))

        val result = service.findById(sampleId)

        assertEquals(sampleId, result.id)
    }

    @Test
    fun `findById - should throw when not found`() {
        whenever(repository.findById(sampleId)).thenReturn(Optional.empty())

        assertThrows<TransactionNotFoundException> { service.findById(sampleId) }
    }

    @Test
    fun `update - should update all fields`() {
        val entity = sampleEntity()
        whenever(repository.findById(sampleId)).thenReturn(Optional.of(entity))
        whenever(repository.save(any<Transaction>())).thenAnswer { it.arguments[0] as Transaction }

        val request = UpdateTransactionRequest(
            transactionId = "TXN-100",
            amount = BigDecimal("999.99"),
            currency = "EUR",
            description = "Updated",
            status = TransactionStatus.COMPLETED
        )
        val result = service.update(sampleId, request)

        assertEquals(BigDecimal("999.99"), result.amount)
        assertEquals("EUR", result.currency)
        assertEquals(TransactionStatus.COMPLETED, result.status)
    }

    @Test
    fun `patch - should update only provided fields`() {
        val entity = sampleEntity()
        whenever(repository.findById(sampleId)).thenReturn(Optional.of(entity))
        whenever(repository.save(any<Transaction>())).thenAnswer { it.arguments[0] as Transaction }

        val request = PatchTransactionRequest(status = TransactionStatus.FAILED)
        val result = service.patch(sampleId, request)

        assertEquals(TransactionStatus.FAILED, result.status)
        assertEquals(BigDecimal("250.00"), result.amount) // unchanged
    }

    @Test
    fun `delete - should call repository delete`() {
        val entity = sampleEntity()
        whenever(repository.findById(sampleId)).thenReturn(Optional.of(entity))

        service.delete(sampleId)

        verify(repository).delete(entity)
    }

    @Test
    fun `delete - should throw when not found`() {
        whenever(repository.findById(sampleId)).thenReturn(Optional.empty())

        assertThrows<TransactionNotFoundException> { service.delete(sampleId) }
    }
}
