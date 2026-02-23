package ru.antoncharov.processor.dto;

import java.time.LocalDateTime;

public record HistoryDto(
        String initiator,
        String action,
        String comment,
        LocalDateTime timestamp
) {}
