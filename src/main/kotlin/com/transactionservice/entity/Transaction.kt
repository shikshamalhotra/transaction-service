package com.transactionservice.entity

import jakarta.persistence.*
import org.hibernate.annotations.SQLDelete
import org.hibernate.annotations.SQLRestriction
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

/** Enum representing the possible states of a transaction. */
enum class TransactionStatus {
    PENDING, COMPLETED, FAILED
}

/**
 * JPA entity representing a financial transaction.
 * Supports soft delete via [deletedAt] — rows with a non-null deletedAt are excluded by default.
 */
@Entity
@Table(name = "transactions")
@SQLDelete(sql = "UPDATE transactions SET deleted_at = NOW() WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
class Transaction(

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    val id: UUID? = null,

    @Column(name = "transaction_id", unique = true, nullable = false)
    var transactionId: String,

    @Column(nullable = false, precision = 19, scale = 4)
    var amount: BigDecimal,

    @Column(nullable = false, length = 3)
    var currency: String,

    @Column(nullable = false)
    var description: String,

    @Column(name = "transaction_date", nullable = false)
    var transactionDate: LocalDateTime,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: TransactionStatus = TransactionStatus.PENDING,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "deleted_at")
    var deletedAt: LocalDateTime? = null
) {
    /** Update the updatedAt timestamp before every persist/merge. */
    @PreUpdate
    fun onUpdate() {
        updatedAt = LocalDateTime.now()
    }
}
