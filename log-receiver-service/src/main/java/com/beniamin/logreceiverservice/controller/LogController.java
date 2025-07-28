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
@RequestMapping("/logs")
@RequiredArgsConstructor
@Slf4j
public class LogController {

    private final LogService logService;

    @PostMapping("/ingest")
    public ResponseEntity<String> ingestLog(@RequestBody LogEntry logEntry) {
        log.info("Received log entry: service={}, level={}, traceId={}", 
                logEntry.getService(), logEntry.getLevel(), logEntry.getTraceId());
        
        // Set timestamp if not provided
        if (logEntry.getTimestamp() == null) {
            logEntry.setTimestamp(LocalDateTime.now());
        }
        
        logService.saveLog(logEntry);
        return ResponseEntity.ok("Log ingested successfully");
    }

    @PostMapping("/ingest/batch")
    public ResponseEntity<String> ingestLogBatch(@RequestBody Map<String, Object> batchRequest) {
        log.info("Received batch request with keys: {}", batchRequest.keySet());
        
        try {
            List<LogEntry> logEntries = new ArrayList<>();
            
            // Handle the actual format from Logstash aggregate filter
            if (batchRequest.containsKey("batch_logs")) {
                // This is the format from Logstash aggregate filter
                Object batchLogsObj = batchRequest.get("batch_logs");
                log.info("batch_logs type: {}, value: {}", batchLogsObj.getClass().getSimpleName(), batchLogsObj);
                
                if (batchLogsObj instanceof String) {
                    // Parse the comma-separated string format from Logstash
                    String batchLogsStr = (String) batchLogsObj;
                    log.info("Parsing batch_logs string: {}", batchLogsStr);
                    
                    // Split by "},{traceId=" to separate individual log entries
                    String[] logEntriesStr = batchLogsStr.split("\\},\\{traceId=");
                    
                    for (int i = 0; i < logEntriesStr.length; i++) {
                        String logEntryStr = logEntriesStr[i];
                        
                        // Clean up the string format
                        if (i == 0) {
                            // First entry: remove leading "{"
                            logEntryStr = logEntryStr.substring(1);
                        } else {
                            // Add back the traceId that was removed by split
                            logEntryStr = "traceId=" + logEntryStr;
                        }
                        
                        if (i == logEntriesStr.length - 1) {
                            // Last entry: remove trailing "}"
                            if (logEntryStr.endsWith("}")) {
                                logEntryStr = logEntryStr.substring(0, logEntryStr.length() - 1);
                            }
                        }
                        
                        // Parse individual log entry
                        LogEntry logEntry = parseLogEntryFromString(logEntryStr);
                        if (logEntry != null) {
                            logEntries.add(logEntry);
                        }
                    }
                } else if (batchLogsObj instanceof List) {
                    List<Map<String, Object>> logsList = (List<Map<String, Object>>) batchLogsObj;
                    for (Map<String, Object> logMap : logsList) {
                        LogEntry logEntry = new LogEntry();
                        logEntry.setTimestamp(LocalDateTime.parse((String) logMap.get("timestamp")));
                        logEntry.setLevel((String) logMap.get("level"));
                        logEntry.setTraceId((String) logMap.get("traceId"));
                        logEntry.setService((String) logMap.get("service"));
                        logEntry.setMessage((String) logMap.get("message"));
                        logEntries.add(logEntry);
                    }
                }
            } else if (batchRequest.containsKey("logEntries")) {
                // Alternative format
                Object logEntriesObj = batchRequest.get("logEntries");
                if (logEntriesObj instanceof List) {
                    List<Map<String, Object>> logsList = (List<Map<String, Object>>) logEntriesObj;
                    for (Map<String, Object> logMap : logsList) {
                        LogEntry logEntry = new LogEntry();
                        logEntry.setTimestamp(LocalDateTime.parse((String) logMap.get("timestamp")));
                        logEntry.setLevel((String) logMap.get("level"));
                        logEntry.setTraceId((String) logMap.get("traceId"));
                        logEntry.setService((String) logMap.get("service"));
                        logEntry.setMessage((String) logMap.get("message"));
                        logEntries.add(logEntry);
                    }
                }
            } else {
                // Try to parse as direct List<LogEntry>
                ObjectMapper mapper = new ObjectMapper();
                mapper.registerModule(new JavaTimeModule());
                logEntries = mapper.convertValue(batchRequest, 
                    mapper.getTypeFactory().constructCollectionType(List.class, LogEntry.class));
            }
            
            log.info("Parsed {} log entries from batch", logEntries.size());
            
            // Set timestamp if not provided for each log entry
            logEntries.forEach(logEntry -> {
                if (logEntry.getTimestamp() == null) {
                    logEntry.setTimestamp(LocalDateTime.now());
                }
            });
            
            logService.saveLogBatch(logEntries);
            return ResponseEntity.ok("Batch of " + logEntries.size() + " logs ingested successfully");
            
        } catch (Exception e) {
            log.error("Error processing batch request: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body("Error processing batch: " + e.getMessage());
        }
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
     * Parse a single log entry from string format like:
     * "traceId=097d3f48-1d12-4b13-ac4f-bdb8ea6a6d8f, message=Product service business operation started, level=INFO, service=product-service, timestamp=2025-07-28T22:01:29.904Z"
     */
    private LogEntry parseLogEntryFromString(String logEntryStr) {
        try {
            LogEntry logEntry = new LogEntry();
            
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
                        case "message":
                            logEntry.setMessage(value);
                            break;
                        case "level":
                            logEntry.setLevel(value);
                            break;
                        case "service":
                            logEntry.setService(value);
                            break;
                        case "timestamp":
                            // Parse timestamp with proper formatter
                            String timestampStr = value.replace("Z", "");
                            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS");
                            logEntry.setTimestamp(LocalDateTime.parse(timestampStr, formatter));
                            break;
                    }
                }
            }
            
            return logEntry;
        } catch (Exception e) {
            log.error("Error parsing log entry from string: {}", logEntryStr, e);
            return null;
        }
    }
} 