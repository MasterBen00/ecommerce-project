package com.beniamin.logreceiverservice.service;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogStatistics {
    private long totalLogs;
    private Map<String, Long> logsByService;
    private Map<String, Long> logsByLevel;
    private Map<String, Long> logsByTraceId;
    private long uniqueTraceIds;
    private long uniqueServices;
} 