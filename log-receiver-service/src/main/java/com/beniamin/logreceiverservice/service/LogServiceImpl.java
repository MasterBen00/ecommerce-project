package com.beniamin.logreceiverservice.service;

import com.beniamin.logreceiverservice.model.LogEntry;
import com.beniamin.logreceiverservice.repository.LogEntryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class LogServiceImpl implements LogService {
    
    private final LogEntryRepository logEntryRepository;
    
    @Override
    public LogEntry saveLog(LogEntry logEntry) {
        log.info("Saving log entry: service={}, level={}, traceId={}", 
                logEntry.getService(), logEntry.getLevel(), logEntry.getTraceId());
        return logEntryRepository.save(logEntry);
    }
    
    @Override
    public List<LogEntry> saveLogs(List<LogEntry> logEntries) {
        log.info("Saving {} log entries", logEntries.size());
        return logEntryRepository.saveAll(logEntries);
    }
    
    @Override
    public void saveLogBatch(List<LogEntry> logEntries) {
        log.info("Saving batch of {} log entries", logEntries.size());
        
        // Use batch processing for better performance
        int batchSize = 100;
        for (int i = 0; i < logEntries.size(); i += batchSize) {
            int endIndex = Math.min(i + batchSize, logEntries.size());
            List<LogEntry> batch = logEntries.subList(i, endIndex);
            logEntryRepository.saveAll(batch);
            log.debug("Saved batch {} of {} entries", (i / batchSize) + 1, batch.size());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LogEntry> getAllLogs() {
        return logEntryRepository.findAll();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LogEntry> getLogsByTraceId(String traceId) {
        return logEntryRepository.findByTraceIdOrderByTimestampDesc(traceId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LogEntry> getLogsByService(String service) {
        return logEntryRepository.findByServiceOrderByTimestampDesc(service);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LogEntry> getLogsByLevel(String level) {
        return logEntryRepository.findByLevelOrderByTimestampDesc(level);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LogEntry> getLogsByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return logEntryRepository.findByTimestampBetweenOrderByTimestampDesc(startTime, endTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LogEntry> getLogsByServiceAndTimeRange(String service, LocalDateTime startTime, LocalDateTime endTime) {
        return logEntryRepository.findByServiceAndTimestampBetweenOrderByTimestampDesc(service, startTime, endTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LogEntry> getRecentLogs(int minutes) {
        LocalDateTime since = LocalDateTime.now().minusMinutes(minutes);
        return logEntryRepository.findRecentLogs(since);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LogEntry> searchLogsByMessage(String searchText) {
        return logEntryRepository.findByMessageContaining(searchText);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getUniqueTraceIds() {
        return logEntryRepository.findDistinctTraceIds();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getUniqueServices() {
        return logEntryRepository.findDistinctServices();
    }
    
    @Override
    @Transactional(readOnly = true)
    public LogStatistics getLogStatistics() {
        List<LogEntry> allLogs = logEntryRepository.findAll();
        
        Map<String, Long> logsByService = allLogs.stream()
                .collect(Collectors.groupingBy(LogEntry::getService, Collectors.counting()));
        
        Map<String, Long> logsByLevel = allLogs.stream()
                .collect(Collectors.groupingBy(LogEntry::getLevel, Collectors.counting()));
        
        Map<String, Long> logsByTraceId = allLogs.stream()
                .collect(Collectors.groupingBy(LogEntry::getTraceId, Collectors.counting()));
        
        return new LogStatistics(
                allLogs.size(),
                logsByService,
                logsByLevel,
                logsByTraceId,
                getUniqueTraceIds().size(),
                getUniqueServices().size()
        );
    }
    
    @Override
    public void clearAllLogs() {
        log.info("Clearing all logs from database");
        logEntryRepository.deleteAll();
    }
    
    @Override
    @Transactional(readOnly = true)
    public long getTotalLogCount() {
        return logEntryRepository.count();
    }
} 