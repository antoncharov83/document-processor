package ru.antoncharov.processor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DocumentCreateDto(
        @NotBlank(message = "Автор не может быть пустым")
        @Size(max = 255) String author,
        @NotBlank(message = "Заголовок не может быть пустым")
        @Size(max = 255) String title
) {
}
