package com.transactionservice.controller

import com.fasterxml.jackson.databind.ObjectMapper
import com.transactionservice.AbstractIntegrationTest
import com.transactionservice.dto.CreateTransactionRequest
import com.transactionservice.dto.PatchTransactionRequest
import com.transactionservice.dto.UpdateTransactionRequest
import com.transactionservice.entity.TransactionStatus
import com.transactionservice.repository.TransactionRepository
import org.junit.jupiter.api.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.*
import java.math.BigDecimal

/** Integration tests for [TransactionController] covering all CRUD operations and error scenarios. */
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation::class)
class TransactionControllerTest : AbstractIntegrationTest() {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var objectMapper: ObjectMapper

    @Autowired
    lateinit var repository: TransactionRepository

    private val basePath = "/api/v1/transactions"

    @BeforeEach
    fun cleanDb() {
        // Hard-delete everything so each test starts clean
        // Flyway sample data is present; tests use unique transactionIds to avoid conflicts
    }

    @Test
    @Order(1)
    fun `POST - should create a transaction`() {
        val request = CreateTransactionRequest(
            transactionId = "TEST-001",
            amount = BigDecimal("100.00"),
            currency = "USD",
            description = "Test transaction"
        )
        mockMvc.post(basePath) {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isCreated() }
            jsonPath("$.transactionId") { value("TEST-001") }
            jsonPath("$.amount") { value(100.00) }
            jsonPath("$.currency") { value("USD") }
            jsonPath("$.status") { value("PENDING") }
        }
    }

    @Test
    @Order(2)
    fun `POST - should return 400 for duplicate transactionId`() {
        val request = CreateTransactionRequest(
            transactionId = "DUP-001",
            amount = BigDecimal("50.00"),
            currency = "EUR",
            description = "First"
        )
        // Create first
        mockMvc.post(basePath) {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect { status { isCreated() } }

        // Duplicate
        mockMvc.post(basePath) {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.error") { value("BAD_REQUEST") }
        }
    }

    @Test
    @Order(3)
    fun `POST - should return 400 for invalid request body`() {
        val invalid = mapOf("amount" to -10, "currency" to "TOOLONG")
        mockMvc.post(basePath) {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(invalid)
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    @Order(4)
    fun `GET - should return paginated transactions`() {
        mockMvc.get(basePath) {
            param("page", "0")
            param("size", "10")
        }.andExpect {
            status { isOk() }
            jsonPath("$.content") { isArray() }
            jsonPath("$.totalElements") { isNumber() }
        }
    }

    @Test
    @Order(5)
    fun `GET by ID - should return a transaction`() {
        // Create one first
        val request = CreateTransactionRequest(
            transactionId = "GET-001",
            amount = BigDecimal("200.00"),
            currency = "GBP",
            description = "Get test"
        )
        val result = mockMvc.post(basePath) {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andReturn()

        val id = objectMapper.readTree(result.response.contentAsString)["id"].asText()

        mockMvc.get("$basePath/$id")
            .andExpect {
                status { isOk() }
                jsonPath("$.transactionId") { value("GET-001") }
            }
    }

    @Test
    @Order(6)
    fun `GET by ID - should return 404 for non-existent ID`() {
        mockMvc.get("$basePath/00000000-0000-0000-0000-000000000000")
            .andExpect { status { isNotFound() } }
    }

    @Test
    @Order(7)
    fun `PUT - should fully update a transaction`() {
        val create = CreateTransactionRequest(
            transactionId = "PUT-001",
            amount = BigDecimal("300.00"),
            currency = "USD",
            description = "Before update"
        )
        val createResult = mockMvc.post(basePath) {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(create)
        }.andReturn()
        val id = objectMapper.readTree(createResult.response.contentAsString)["id"].asText()

        val update = UpdateTransactionRequest(
            transactionId = "PUT-001",
            amount = BigDecimal("999.99"),
            currency = "EUR",
            description = "After update",
            status = TransactionStatus.COMPLETED
        )
        mockMvc.put("$basePath/$id") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(update)
        }.andExpect {
            status { isOk() }
            jsonPath("$.amount") { value(999.99) }
            jsonPath("$.currency") { value("EUR") }
            jsonPath("$.status") { value("COMPLETED") }
        }
    }

    @Test
    @Order(8)
    fun `PATCH - should partially update a transaction`() {
        val create = CreateTransactionRequest(
            transactionId = "PATCH-001",
            amount = BigDecimal("100.00"),
            currency = "USD",
            description = "Before patch"
        )
        val createResult = mockMvc.post(basePath) {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(create)
        }.andReturn()
        val id = objectMapper.readTree(createResult.response.contentAsString)["id"].asText()

        val patch = PatchTransactionRequest(status = TransactionStatus.FAILED)
        mockMvc.patch("$basePath/$id") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(patch)
        }.andExpect {
            status { isOk() }
            jsonPath("$.status") { value("FAILED") }
            jsonPath("$.amount") { value(100.00) } // unchanged
        }
    }

    @Test
    @Order(9)
    fun `DELETE - should soft-delete a transaction`() {
        val create = CreateTransactionRequest(
            transactionId = "DEL-001",
            amount = BigDecimal("50.00"),
            currency = "USD",
            description = "To be deleted"
        )
        val createResult = mockMvc.post(basePath) {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(create)
        }.andReturn()
        val id = objectMapper.readTree(createResult.response.contentAsString)["id"].asText()

        // Delete
        mockMvc.delete("$basePath/$id")
            .andExpect { status { isNoContent() } }

        // Should not be found anymore (soft-deleted)
        mockMvc.get("$basePath/$id")
            .andExpect { status { isNotFound() } }
    }

    @Test
    @Order(10)
    fun `DELETE - should return 404 for non-existent ID`() {
        mockMvc.delete("$basePath/00000000-0000-0000-0000-000000000000")
            .andExpect { status { isNotFound() } }
    }
}
