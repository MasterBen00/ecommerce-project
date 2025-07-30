package com.beniamin.logreceiverservice.controller;

import com.beniamin.logreceiverservice.model.LogEntry;
import com.beniamin.logreceiverservice.service.LogService;
import com.beniamin.logreceiverservice.service.LogStatistics;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
@Slf4j
public class LogController {

    private final LogService logService;
    private final ObjectMapper objectMapper;

    @PostMapping("/ingest")
    public ResponseEntity<String> ingestLog(@RequestBody Map<String, Object> logData) {
        log.info("Received log entry: service={}, level={}, traceId={}", 
                logData.get("service"), logData.get("level"), logData.get("traceId"));
        
        try {
            LogEntry logEntry = parseLogEntryFromMap(logData);
            logService.saveLog(logEntry);
            return ResponseEntity.ok("Log ingested successfully");
        } catch (Exception e) {
            log.error("Error parsing log entry: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body("Error parsing log: " + e.getMessage());
        }
    }

    @PostMapping("/ingest/batch")
    public void ingestLogBatch(@RequestBody Map<String, Object> batchRequest) {
        log.info("Received batch request with keys: {}, values: {}", batchRequest.keySet(), batchRequest.values());
//
//        try {
//            List<LogEntry> logEntries = new ArrayList<>();
//            int failedLogs = 0;
//
//            // Always expect 'batch_logs' key
//            if (!batchRequest.containsKey("batch_logs")) {
//                return ResponseEntity.badRequest().body("Missing required 'batch_logs' key in request");
//            }
//
//            Object batchLogsObj = batchRequest.get("batch_logs");
//            log.info("batch_logs type: {}, value: {}", batchLogsObj.getClass().getSimpleName(), batchLogsObj);
//
//            if (batchLogsObj instanceof String) {
//                // Parse the JSON string format from Logstash
//                String batchLogsStr = (String) batchLogsObj;
//                log.info("Parsing batch_logs string: {}", batchLogsStr);
//
//                // Split by "},{traceId=" to separate individual log entries
//                String[] logEntriesStr = batchLogsStr.split("\\},\\{traceId=");
//
//                for (int i = 0; i < logEntriesStr.length; i++) {
//                    try {
//                        String logEntryStr = logEntriesStr[i];
//
//                        // Clean up the string format
//                        if (i == 0) {
//                            // First entry: remove leading "{"
//                            logEntryStr = logEntryStr.substring(1);
//                        } else {
//                            // Add back the traceId that was removed by split
//                            logEntryStr = "traceId=" + logEntryStr;
//                        }
//
//                        if (i == logEntriesStr.length - 1) {
//                            // Last entry: remove trailing "}"
//                            if (logEntryStr.endsWith("}")) {
//                                logEntryStr = logEntryStr.substring(0, logEntryStr.length() - 1);
//                            }
//                        }
//
//                        // Parse individual log entry
//                        LogEntry logEntry = parseLogEntryFromString(logEntryStr);
//                        if (logEntry != null) {
//                            logEntries.add(logEntry);
//                        } else {
//                            failedLogs++;
//                        }
//                    } catch (Exception e) {
//                        log.warn("Failed to parse log entry string: {}", e.getMessage());
//                        failedLogs++;
//                    }
//                }
//            } else if (batchLogsObj instanceof List) {
//                // Direct array format
//                List<Map<String, Object>> logsList = (List<Map<String, Object>>) batchLogsObj;
//                for (Map<String, Object> logMap : logsList) {
//                    try {
//                        LogEntry logEntry = parseLogEntryFromMap(logMap);
//                        if (logEntry != null) {
//                            logEntries.add(logEntry);
//                        } else {
//                            failedLogs++;
//                        }
//                    } catch (Exception e) {
//                        log.warn("Failed to parse log entry: {}", e.getMessage());
//                        failedLogs++;
//                    }
//                }
//            } else {
//                return ResponseEntity.badRequest().body("'batch_logs' must be either a JSON string or an array");
//            }
//
//            log.info("Parsed {} log entries from batch, {} failed", logEntries.size(), failedLogs);
//
//            // Set timestamp if not provided for each log entry
//            logEntries.forEach(logEntry -> {
//                if (logEntry.getTimestamp() == null) {
//                    logEntry.setTimestamp(LocalDateTime.now());
//                }
//            });
//
//            if (!logEntries.isEmpty()) {
//                logService.saveLogBatch(logEntries);
//                String responseMessage = String.format("Batch of %d logs ingested successfully", logEntries.size());
//                if (failedLogs > 0) {
//                    responseMessage += String.format(", %d logs failed to parse", failedLogs);
//                }
//                return ResponseEntity.ok(responseMessage);
//            } else {
//                return ResponseEntity.badRequest().body("No valid logs found in batch");
//            }
//
//        } catch (Exception e) {
//            log.error("Error processing batch request: {}", e.getMessage(), e);
//            return ResponseEntity.badRequest().body("Error processing batch: " + e.getMessage());
//        }
    }

    @GetMapping("/trace/{traceId}")
    public ResponseEntity<List<LogEntry>> getLogsByTraceId(@PathVariable String traceId) {
        List<LogEntry> logs = logService.getLogsByTraceId(traceId);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/all")
    public ResponseEntity<List<LogEntry>> getAllLogs() {
        List<LogEntry> logs = logService.getAllLogs();
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/service/{serviceName}")
    public ResponseEntity<List<LogEntry>> getLogsByService(@PathVariable String serviceName) {
        List<LogEntry> logs = logService.getLogsByService(serviceName);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/level/{level}")
    public ResponseEntity<List<LogEntry>> getLogsByLevel(@PathVariable String level) {
        List<LogEntry> logs = logService.getLogsByLevel(level);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/recent/{minutes}")
    public ResponseEntity<List<LogEntry>> getRecentLogs(@PathVariable int minutes) {
        List<LogEntry> logs = logService.getRecentLogs(minutes);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/search")
    public ResponseEntity<List<LogEntry>> searchLogs(@RequestParam String q) {
        List<LogEntry> logs = logService.searchLogsByMessage(q);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/statistics")
    public ResponseEntity<LogStatistics> getStatistics() {
        LogStatistics statistics = logService.getLogStatistics();
        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/trace-ids")
    public ResponseEntity<List<String>> getUniqueTraceIds() {
        List<String> traceIds = logService.getUniqueTraceIds();
        return ResponseEntity.ok(traceIds);
    }

    @GetMapping("/services")
    public ResponseEntity<List<String>> getUniqueServices() {
        List<String> services = logService.getUniqueServices();
        return ResponseEntity.ok(services);
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getTotalCount() {
        long count = logService.getTotalLogCount();
        return ResponseEntity.ok(count);
    }

    @DeleteMapping("/clear")
    public ResponseEntity<String> clearLogs() {
        logService.clearAllLogs();
        return ResponseEntity.ok("All logs cleared from database");
    }
    
    /**
     * Parse log entry from string format (from Logstash aggregate filter)
     */
    private LogEntry parseLogEntryFromString(String logEntryStr) {
        try {
            LogEntry logEntry = new LogEntry();

            logEntry.setRawData(logEntryStr);
            
            // Extract timestamp first using flexible parsing
            logEntry.setTimestamp(extractTimestampFromString(logEntryStr));
            
            // Split by comma and space to get key-value pairs
            String[] pairs = logEntryStr.split(", ");
            
            for (String pair : pairs) {
                if (pair.contains("=")) {
                    String[] keyValue = pair.split("=", 2);
                    String key = keyValue[0].trim();
                    String value = keyValue[1].trim();
                    
                    switch (key) {
                        case "traceId":
                            logEntry.setTraceId(value);
                            break;
                        case "level":
                            logEntry.setLevel(value);
                            break;
                        case "message":
                            logEntry.setMessage(value);
                            break;
                        case "service":
                            logEntry.setService(value);
                            break;
                        case "loggerName":
                            logEntry.setLoggerName(value);
                            break;
                        // timestamp is already handled above
                    }
                }
            }
            
            // Validate required fields
            if (logEntry.getTraceId() == null || logEntry.getMessage() == null) {
                log.warn("Missing required fields (traceId or message) in log entry: {}", logEntryStr);
                return null;
            }
            
            return logEntry;
            
        } catch (Exception e) {
            log.warn("Failed to parse log entry string: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * Extract timestamp from string format using flexible parsing
     */
    private LocalDateTime extractTimestampFromString(String logEntryStr) {
        // Look for timestamp patterns in the string
        String[] timestampPatterns = {
            "timestamp=([^,]+)",
            "time=([^,]+)", 
            "created_at=([^,]+)",
            "createdAt=([^,]+)",
            "date=([^,]+)",
            "datetime=([^,]+)"
        };
        
        for (String pattern : timestampPatterns) {
            java.util.regex.Pattern regex = java.util.regex.Pattern.compile(pattern);
            java.util.regex.Matcher matcher = regex.matcher(logEntryStr);
            
            if (matcher.find()) {
                String timestampStr = matcher.group(1);
                try {
                    // Remove timezone indicators
                    timestampStr = timestampStr.replace("Z", "").replace("+00:00", "");
                    
                    // Try different timestamp formats
                    DateTimeFormatter[] formatters = {
                        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSS"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSS"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSSSSS"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd"),
                        DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"),
                        DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm"),
                        DateTimeFormatter.ofPattern("yyyy/MM/dd"),
                        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"),
                        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"),
                        DateTimeFormatter.ofPattern("dd/MM/yyyy"),
                        DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss"),
                        DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm"),
                        DateTimeFormatter.ofPattern("MM/dd/yyyy")
                    };
                    
                    for (DateTimeFormatter formatter : formatters) {
                        try {
                            return LocalDateTime.parse(timestampStr, formatter);
                        } catch (Exception e) {
                            // Continue to next formatter
                        }
                    }
                    
                    // If all formatters fail, try to parse as Instant and convert
                    try {
                        return LocalDateTime.ofInstant(java.time.Instant.parse(timestampStr), java.time.ZoneOffset.UTC);
                    } catch (Exception e) {
                        // Continue to next pattern
                    }
                    
                } catch (Exception e) {
                    log.warn("Could not parse timestamp from string: {}", timestampStr);
                }
            }
        }
        
        return null;
    }
    
    /**
     * Parse a log entry from a Map containing log data from any service
     * This method is flexible and tries to extract common fields regardless of format
     */
    private LogEntry parseLogEntryFromMap(Map<String, Object> logData) {
        LogEntry logEntry = new LogEntry();
        
        // Store raw data for debugging
        try {
            logEntry.setRawData(objectMapper.writeValueAsString(logData));
        } catch (Exception e) {
            logEntry.setRawData(logData.toString());
        }
        
        // Set timestamp - try multiple possible field names
        LocalDateTime timestamp = extractTimestamp(logData);
        logEntry.setTimestamp(timestamp);
        
        // Set level - try multiple possible field names
        logEntry.setLevel(extractStringField(logData, "level", "log_level", "severity", "priority"));
        
        // Set traceId - try multiple possible field names
        String traceId = extractStringField(logData, "traceId", "trace_id", "traceid", "correlation_id", "request_id");
        logEntry.setTraceId(traceId != null ? traceId : "unknown");
        
        // Set service - try multiple possible field names
        logEntry.setService(extractStringField(logData, "service", "service_name", "serviceName", "app", "application"));
        
        // Set message - try multiple possible field names
        String message = extractStringField(logData, "message", "msg", "log_message", "text", "content");
        logEntry.setMessage(message != null ? message : "No message provided");
        
        // Set additional metadata fields
        logEntry.setLoggerName(extractStringField(logData, "loggerName", "logger_name", "logger", "log_name"));
        
        return logEntry;
    }
    
    /**
     * Extract timestamp from various possible field names and formats
     */
    private LocalDateTime extractTimestamp(Map<String, Object> logData) {
        String[] timestampFields = {"timestamp", "time", "created_at", "createdAt", "date", "datetime"};
        
        for (String field : timestampFields) {
            Object value = logData.get(field);
            if (value != null) {
                try {
                    String timestampStr = value.toString();
                    
                    // Remove timezone indicators
                    timestampStr = timestampStr.replace("Z", "").replace("+00:00", "");
                    
                    // Try different timestamp formats
                    DateTimeFormatter[] formatters = {
                        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSS"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSS"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSSSSS"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd"),
                        DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"),
                        DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm"),
                        DateTimeFormatter.ofPattern("yyyy/MM/dd"),
                        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"),
                        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"),
                        DateTimeFormatter.ofPattern("dd/MM/yyyy"),
                        DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss"),
                        DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm"),
                        DateTimeFormatter.ofPattern("MM/dd/yyyy")
                    };
                    
                    for (DateTimeFormatter formatter : formatters) {
                        try {
                            return LocalDateTime.parse(timestampStr, formatter);
                        } catch (Exception e) {
                            // Continue to next formatter
                        }
                    }
                    
                    // If all formatters fail, try to parse as Instant and convert
                    try {
                        return LocalDateTime.ofInstant(java.time.Instant.parse(value.toString()), java.time.ZoneOffset.UTC);
                    } catch (Exception e) {
                        // Continue to next field
                    }
                    
                } catch (Exception e) {
                    log.warn("Could not parse timestamp from field {}: {}", field, value);
                }
            }
        }
        
        return null;
    }
    
    /**
     * Extract string field from multiple possible field names with null handling
     */
    private String extractStringField(Map<String, Object> logData, String... fieldNames) {
        for (String fieldName : fieldNames) {
            Object value = logData.get(fieldName);
            if (value != null && !value.toString().trim().isEmpty()) {
                String strValue = value.toString().trim();
                // Check if it's not a placeholder like %{[field]}
                if (!strValue.startsWith("%{") && !strValue.endsWith("}")) {
                    return strValue;
                }
            }
        }
        return null; // Return null instead of empty string for missing fields
    }
} 