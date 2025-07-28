package com.beniamin.logreceiverservice.repository;

import com.beniamin.logreceiverservice.model.LogEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LogEntryRepository extends JpaRepository<LogEntry, Long> {
    
    // Find logs by trace ID
    List<LogEntry> findByTraceIdOrderByTimestampDesc(String traceId);
    
    // Find logs by service name
    List<LogEntry> findByServiceOrderByTimestampDesc(String service);
    
    // Find logs by level
    List<LogEntry> findByLevelOrderByTimestampDesc(String level);
    
    // Find logs by service and level
    List<LogEntry> findByServiceAndLevelOrderByTimestampDesc(String service, String level);
    
    // Find logs within a time range
    List<LogEntry> findByTimestampBetweenOrderByTimestampDesc(LocalDateTime startTime, LocalDateTime endTime);
    
    // Find logs by service within a time range
    List<LogEntry> findByServiceAndTimestampBetweenOrderByTimestampDesc(String service, LocalDateTime startTime, LocalDateTime endTime);
    
    // Find logs by trace ID within a time range
    List<LogEntry> findByTraceIdAndTimestampBetweenOrderByTimestampDesc(String traceId, LocalDateTime startTime, LocalDateTime endTime);
    
    // Count logs by service
    long countByService(String service);
    
    // Count logs by trace ID
    long countByTraceId(String traceId);
    
    // Count logs by level
    long countByLevel(String level);
    
    // Custom query to find recent logs (last N minutes)
    @Query("SELECT l FROM LogEntry l WHERE l.timestamp >= :since ORDER BY l.timestamp DESC")
    List<LogEntry> findRecentLogs(@Param("since") LocalDateTime since);
    
    // Custom query to find logs with specific text in message
    @Query("SELECT l FROM LogEntry l WHERE l.message LIKE %:searchText% ORDER BY l.timestamp DESC")
    List<LogEntry> findByMessageContaining(@Param("searchText") String searchText);
    
    // Custom query to get unique trace IDs
    @Query("SELECT DISTINCT l.traceId FROM LogEntry l ORDER BY l.traceId")
    List<String> findDistinctTraceIds();
    
    // Custom query to get unique services
    @Query("SELECT DISTINCT l.service FROM LogEntry l ORDER BY l.service")
    List<String> findDistinctServices();
} 