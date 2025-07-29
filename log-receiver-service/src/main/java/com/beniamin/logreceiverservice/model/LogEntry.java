package com.beniamin.logreceiverservice.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "log_entries")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogEntry {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "timestamp", nullable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime timestamp;
    
    @Column(name = "level", length = 100)
    private String level;
    
    @Column(name = "trace_id", length = 100, nullable = false)
    private String traceId;
    
    @Column(name = "service", length = 50)
    private String service;
    
    @Column(name = "message", columnDefinition = "TEXT", nullable = false)
    private String message;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    // Additional metadata fields (optional)
    @Column(name = "logger_name", length = 100)
    private String loggerName;
    
    // Raw log data for debugging/analysis
    @Column(name = "raw_data", columnDefinition = "TEXT")
    private String rawData;
    
    // Constructor for creating LogEntry without ID (for new entries)
    public LogEntry(LocalDateTime timestamp, String level, String traceId, String service, String message) {
        this.timestamp = timestamp;
        this.level = level;
        this.traceId = traceId;
        this.service = service;
        this.message = message;
    }
    
    // Constructor for creating LogEntry with additional fields
    public LogEntry(LocalDateTime timestamp, String level, String traceId, String service, String message,
                   String loggerName, String rawData) {
        this.timestamp = timestamp;
        this.level = level;
        this.traceId = traceId;
        this.service = service;
        this.message = message;
        this.loggerName = loggerName;
        this.rawData = rawData;
    }
} 