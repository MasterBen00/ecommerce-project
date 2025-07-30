package com.beniamin.apigateway.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class TraceIdFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(TraceIdFilter.class);

    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final String TRACE_ID_MDC_KEY = "traceId";
    private static final String SERVICE_NAME = "api-gateway";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String traceId = request.getHeader(TRACE_ID_HEADER);
        
        // Generate new trace ID if not present
        if (traceId == null || traceId.isEmpty()) {
            traceId = UUID.randomUUID().toString();
        }
        
        // Set trace ID in MDC for logging
        MDC.put(TRACE_ID_MDC_KEY, traceId);
        MDC.put("service", SERVICE_NAME);
        
        // Add trace ID to response headers
        response.addHeader(TRACE_ID_HEADER, traceId);

        logger.info("request started: {} {}", request.getMethod(), request.getRequestURI());
        
        try {
            filterChain.doFilter(request, response);
        } finally {
            logger.info("request completed: {} {}", request.getMethod(), request.getRequestURI());
            // Clean up MDC
            MDC.clear();
        }
    }
} 