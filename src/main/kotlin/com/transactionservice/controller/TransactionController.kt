package com.transactionservice.controller

import com.transactionservice.dto.*
import com.transactionservice.entity.TransactionStatus
import com.transactionservice.service.TransactionService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

/** REST controller exposing CRUD operations for transactions. */
@RestController
@RequestMapping("/api/v1/transactions")
@Tag(name = "Transactions", description = "Transaction management APIs")
class TransactionController(private val service: TransactionService) {

    @PostMapping
    @Operation(summary = "Create a new transaction")
    fun create(@Valid @RequestBody request: CreateTransactionRequest): ResponseEntity<TransactionResponse> {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request))
    }

    @GetMapping
    @Operation(summary = "List transactions with optional filters and pagination")
    fun findAll(
        @RequestParam(required = false) status: TransactionStatus?,
        @RequestParam(required = false) currency: String?,
        @PageableDefault(size = 20) pageable: Pageable
    ): ResponseEntity<Page<TransactionResponse>> {
        return ResponseEntity.ok(service.findAll(status, currency, pageable))
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a transaction by ID")
    fun findById(@PathVariable id: UUID): ResponseEntity<TransactionResponse> {
        return ResponseEntity.ok(service.findById(id))
    }

    @PutMapping("/{id}")
    @Operation(summary = "Fully update a transaction")
    fun update(
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateTransactionRequest
    ): ResponseEntity<TransactionResponse> {
        return ResponseEntity.ok(service.update(id, request))
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Partially update a transaction")
    fun patch(
        @PathVariable id: UUID,
        @Valid @RequestBody request: PatchTransactionRequest
    ): ResponseEntity<TransactionResponse> {
        return ResponseEntity.ok(service.patch(id, request))
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete a transaction")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: UUID) {
        service.delete(id)
    }
}
