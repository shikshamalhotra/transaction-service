package com.transactionservice.exception

import com.transactionservice.dto.ErrorResponse
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

/** Centralised exception handler that translates exceptions into consistent [ErrorResponse] payloads. */
@RestControllerAdvice
class GlobalExceptionHandler {

    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(TransactionNotFoundException::class)
    fun handleNotFound(ex: TransactionNotFoundException): ResponseEntity<ErrorResponse> {
        log.warn("Transaction not found: {}", ex.transactionId)
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
            ErrorResponse(404, "NOT_FOUND", ex.message ?: "Not found")
        )
    }

    @ExceptionHandler(InvalidTransactionException::class)
    fun handleInvalid(ex: InvalidTransactionException): ResponseEntity<ErrorResponse> {
        log.warn("Invalid transaction: {}", ex.message)
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            ErrorResponse(400, "BAD_REQUEST", ex.message ?: "Invalid request")
        )
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val details = ex.bindingResult.fieldErrors.map { "${it.field}: ${it.defaultMessage}" }
        log.warn("Validation failed: {}", details)
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            ErrorResponse(400, "VALIDATION_ERROR", "Validation failed", details = details)
        )
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleUnreadable(ex: HttpMessageNotReadableException): ResponseEntity<ErrorResponse> {
        log.warn("Malformed request body: {}", ex.message)
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            ErrorResponse(400, "BAD_REQUEST", "Malformed request body")
        )
    }

    @ExceptionHandler(Exception::class)
    fun handleGeneric(ex: Exception): ResponseEntity<ErrorResponse> {
        log.error("Unhandled exception", ex)
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
            ErrorResponse(500, "INTERNAL_SERVER_ERROR", "An unexpected error occurred")
        )
    }
}
