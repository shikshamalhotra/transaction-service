package com.transactionservice.dto

import com.transactionservice.entity.TransactionStatus
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.*
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

/** Request body for creating a new transaction. */
@Schema(description = "Payload for creating a transaction")
data class CreateTransactionRequest(
    @field:NotBlank(message = "transactionId is required")
    val transactionId: String,

    @field:NotNull(message = "amount is required")
    @field:Positive(message = "amount must be positive")
    val amount: BigDecimal,

    @field:NotBlank(message = "currency is required")
    @field:Size(min = 3, max = 3, message = "currency must be a 3-letter ISO code")
    val currency: String,

    @field:NotBlank(message = "description is required")
    val description: String,

    val transactionDate: LocalDateTime = LocalDateTime.now(),

    val status: TransactionStatus = TransactionStatus.PENDING
)

/** Request body for fully updating an existing transaction. */
@Schema(description = "Payload for fully updating a transaction")
data class UpdateTransactionRequest(
    @field:NotBlank(message = "transactionId is required")
    val transactionId: String,

    @field:NotNull(message = "amount is required")
    @field:Positive(message = "amount must be positive")
    val amount: BigDecimal,

    @field:NotBlank(message = "currency is required")
    @field:Size(min = 3, max = 3, message = "currency must be a 3-letter ISO code")
    val currency: String,

    @field:NotBlank(message = "description is required")
    val description: String,

    val transactionDate: LocalDateTime = LocalDateTime.now(),

    @field:NotNull(message = "status is required")
    val status: TransactionStatus
)

/** Request body for partially updating a transaction. All fields are optional. */
@Schema(description = "Payload for partially updating a transaction")
data class PatchTransactionRequest(
    val transactionId: String? = null,

    @field:Positive(message = "amount must be positive")
    val amount: BigDecimal? = null,

    @field:Size(min = 3, max = 3, message = "currency must be a 3-letter ISO code")
    val currency: String? = null,

    val description: String? = null,
    val transactionDate: LocalDateTime? = null,
    val status: TransactionStatus? = null
)

/** Standard API response wrapper for a single transaction. */
@Schema(description = "Transaction response")
data class TransactionResponse(
    val id: UUID,
    val transactionId: String,
    val amount: BigDecimal,
    val currency: String,
    val description: String,
    val transactionDate: LocalDateTime,
    val status: TransactionStatus,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

/** Standard error response returned by the global exception handler. */
@Schema(description = "Error response")
data class ErrorResponse(
    val status: Int,
    val error: String,
    val message: String,
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val details: List<String> = emptyList()
)
