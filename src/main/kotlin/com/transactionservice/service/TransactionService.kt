package com.transactionservice.service

import com.transactionservice.dto.*
import com.transactionservice.entity.Transaction
import com.transactionservice.entity.TransactionStatus
import com.transactionservice.exception.InvalidTransactionException
import com.transactionservice.exception.TransactionNotFoundException
import com.transactionservice.repository.TransactionRepository
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/** Service encapsulating all transaction business logic. */
@Service
class TransactionService(private val repository: TransactionRepository) {

    private val log = LoggerFactory.getLogger(javaClass)

    /** Create a new transaction. Throws [InvalidTransactionException] if transactionId already exists. */
    @Transactional
    fun create(request: CreateTransactionRequest): TransactionResponse {
        repository.findByTransactionId(request.transactionId)?.let {
            throw InvalidTransactionException("Transaction with transactionId '${request.transactionId}' already exists")
        }
        val entity = Transaction(
            transactionId = request.transactionId,
            amount = request.amount,
            currency = request.currency.uppercase(),
            description = request.description,
            transactionDate = request.transactionDate,
            status = request.status
        )
        val saved = repository.save(entity)
        log.info("Created transaction id={} txId={}", saved.id, saved.transactionId)
        return saved.toResponse()
    }

    /** Return a paginated, optionally filtered list of transactions. */
    @Transactional(readOnly = true)
    fun findAll(status: TransactionStatus?, currency: String?, pageable: Pageable): Page<TransactionResponse> {
        return repository.findAllWithFilters(status, currency, pageable).map { it.toResponse() }
    }

    /** Find a single transaction by its primary key. */
    @Transactional(readOnly = true)
    fun findById(id: UUID): TransactionResponse {
        return getEntity(id).toResponse()
    }

    /** Full update — replaces all mutable fields. */
    @Transactional
    fun update(id: UUID, request: UpdateTransactionRequest): TransactionResponse {
        val entity = getEntity(id)
        if (entity.transactionId != request.transactionId) {
            repository.findByTransactionId(request.transactionId)?.let {
                throw InvalidTransactionException("transactionId '${request.transactionId}' is already in use")
            }
        }
        entity.apply {
            transactionId = request.transactionId
            amount = request.amount
            currency = request.currency.uppercase()
            description = request.description
            transactionDate = request.transactionDate
            status = request.status
        }
        log.info("Updated transaction id={}", id)
        return repository.save(entity).toResponse()
    }

    /** Partial update — only non-null fields in the request are applied. */
    @Transactional
    fun patch(id: UUID, request: PatchTransactionRequest): TransactionResponse {
        val entity = getEntity(id)
        request.transactionId?.let { newTxId ->
            if (entity.transactionId != newTxId) {
                repository.findByTransactionId(newTxId)?.let {
                    throw InvalidTransactionException("transactionId '$newTxId' is already in use")
                }
                entity.transactionId = newTxId
            }
        }
        request.amount?.let { entity.amount = it }
        request.currency?.let { entity.currency = it.uppercase() }
        request.description?.let { entity.description = it }
        request.transactionDate?.let { entity.transactionDate = it }
        request.status?.let { entity.status = it }
        log.info("Patched transaction id={}", id)
        return repository.save(entity).toResponse()
    }

    /** Soft-delete a transaction (sets deleted_at via @SQLDelete). */
    @Transactional
    fun delete(id: UUID) {
        val entity = getEntity(id)
        repository.delete(entity)
        log.info("Soft-deleted transaction id={}", id)
    }

    private fun getEntity(id: UUID): Transaction =
        repository.findById(id).orElseThrow { TransactionNotFoundException(id) }
}

/** Extension function to map a [Transaction] entity to a [TransactionResponse] DTO. */
fun Transaction.toResponse() = TransactionResponse(
    id = id!!,
    transactionId = transactionId,
    amount = amount,
    currency = currency,
    description = description,
    transactionDate = transactionDate,
    status = status,
    createdAt = createdAt,
    updatedAt = updatedAt
)
