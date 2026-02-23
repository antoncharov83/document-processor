package ru.antoncharov.processor.dto;

import org.springframework.format.annotation.DateTimeFormat;
import ru.antoncharov.processor.enums.DocumentStatus;

import java.time.LocalDateTime;

public record DocumentFilterDto(
        DocumentStatus status,
        String author,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFrom,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateTo
) {}

