package ru.antoncharov.processor.dto;

public record ConcurrentSummary(
        Long documentId,
        String finalStatus,
        long successCount,
        long conflictCount,
        long errorCount,
        long totalProcessed
) {}
