package com.beniamin.projecttemplatewithauth.config;

import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.List;

@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        
        // Add interceptor to automatically propagate trace ID
        restTemplate.setInterceptors(List.of(new TraceIdInterceptor()));
        
        return restTemplate;
    }

    public static class TraceIdInterceptor implements ClientHttpRequestInterceptor {
        
        @Override
        public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) 
                throws IOException {
            
            // Get trace ID from MDC and add to request headers
            String traceId = MDC.get("traceId");
            if (traceId != null && !traceId.isEmpty()) {
                request.getHeaders().set("X-Trace-Id", traceId);
            }
            
            return execution.execute(request, body);
        }
    }
} 