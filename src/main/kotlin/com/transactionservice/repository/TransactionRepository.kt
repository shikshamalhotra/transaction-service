package com.transactionservice.repository

import com.transactionservice.entity.Transaction
import com.transactionservice.entity.TransactionStatus
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.util.UUID

/** Spring Data JPA repository for [Transaction] entities. Soft-deleted rows are automatically excluded. */
interface TransactionRepository : JpaRepository<Transaction, UUID> {

    fun findByTransactionId(transactionId: String): Transaction?

    /** Paginated search with optional status and currency filters. */
    @Query(
        """
        SELECT t FROM Transaction t
        WHERE (:status IS NULL OR t.status = :status)
          AND (:currency IS NULL OR t.currency = :currency)
        """
    )
    fun findAllWithFilters(status: TransactionStatus?, currency: String?, pageable: Pageable): Page<Transaction>
}
