package ru.antoncharov.processor.dto;

import java.util.List;

public record BatchResponse(
        List<BatchOperationResult> results
) {}
