package com.beniamin.logreceiverservice.service;

import com.beniamin.logreceiverservice.model.LogEntry;

import java.time.LocalDateTime;
import java.util.List;

public interface LogService {
    
    // Save a single log entry
    LogEntry saveLog(LogEntry logEntry);
    
    // Save multiple log entries
    List<LogEntry> saveLogs(List<LogEntry> logEntries);
    
    // Save batch of log entries (optimized for bulk operations)
    void saveLogBatch(List<LogEntry> logEntries);
    
    // Get all logs
    List<LogEntry> getAllLogs();
    
    // Get logs by trace ID
    List<LogEntry> getLogsByTraceId(String traceId);
    
    // Get logs by service
    List<LogEntry> getLogsByService(String service);
    
    // Get logs by level
    List<LogEntry> getLogsByLevel(String level);
    
    // Get logs within time range
    List<LogEntry> getLogsByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    
    // Get logs by service and time range
    List<LogEntry> getLogsByServiceAndTimeRange(String service, LocalDateTime startTime, LocalDateTime endTime);
    
    // Get recent logs (last N minutes)
    List<LogEntry> getRecentLogs(int minutes);
    
    // Search logs by message content
    List<LogEntry> searchLogsByMessage(String searchText);
    
    // Get unique trace IDs
    List<String> getUniqueTraceIds();
    
    // Get unique services
    List<String> getUniqueServices();
    
    // Get log statistics
    LogStatistics getLogStatistics();
    
    // Clear all logs
    void clearAllLogs();
    
    // Get total log count
    long getTotalLogCount();
} 