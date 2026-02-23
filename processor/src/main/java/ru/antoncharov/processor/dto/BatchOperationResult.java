package ru.antoncharov.processor.dto;

import ru.antoncharov.processor.enums.OperationResult;

public record BatchOperationResult(
        Long id,
        OperationResult result // SUCCESS, CONFLICT, NOT_FOUND, REGISTRY_ERROR
) {}
