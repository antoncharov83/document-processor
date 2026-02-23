package ru.antoncharov.processor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BatchRequest(
        @NotEmpty(message = "Список ID не может быть пустым")
        @Size(max = 1000, message = "Максимум 1000 ID за раз") List<Long> ids,
        @NotBlank(message = "Инициатор обязателен") String initiator
) {}
