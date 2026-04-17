package com.transactionservice.exception

import java.util.UUID

/** Thrown when a transaction cannot be found by its ID. */
class TransactionNotFoundException(val transactionId: UUID) :
    RuntimeException("Transaction not found with id: $transactionId")

/** Thrown when a transaction violates a business rule (e.g. duplicate transactionId). */
class InvalidTransactionException(override val message: String) :
    RuntimeException(message)
