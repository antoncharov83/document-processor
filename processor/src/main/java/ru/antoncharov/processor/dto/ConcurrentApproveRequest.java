package ru.antoncharov.processor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ConcurrentApproveRequest(
        @NotNull Long documentId,
        @NotBlank String initiator,
        int threads,
        int attempts
) {}
