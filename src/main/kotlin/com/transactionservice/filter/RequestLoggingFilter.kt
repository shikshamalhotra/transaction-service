package com.transactionservice.filter

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.util.UUID

/**
 * Servlet filter that:
 * 1. Generates a correlation ID and stores it in MDC for structured logging.
 * 2. Logs every HTTP request and response at INFO level.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
class RequestLoggingFilter : OncePerRequestFilter() {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, chain: FilterChain) {
        val correlationId = request.getHeader("X-Correlation-ID") ?: UUID.randomUUID().toString()
        MDC.put("correlationId", correlationId)
        response.setHeader("X-Correlation-ID", correlationId)

        val start = System.currentTimeMillis()
        try {
            log.info(">>> {} {} ", request.method, request.requestURI)
            chain.doFilter(request, response)
        } finally {
            val duration = System.currentTimeMillis() - start
            log.info("<<< {} {} status={} duration={}ms", request.method, request.requestURI, response.status, duration)
            MDC.clear()
        }
    }
}
