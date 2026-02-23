package ru.antoncharov.processor.dto;

import java.time.LocalDateTime;
import java.util.List;

public record DocumentDto(
        Long id,
        String number,
        String title,
        String author,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<HistoryDto> history
) {
}
