package ru.antoncharov.processor.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.antoncharov.processor.dto.BatchOperationResult;
import ru.antoncharov.processor.dto.ConcurrentApproveRequest;
import ru.antoncharov.processor.dto.ConcurrentSummary;
import ru.antoncharov.processor.enums.OperationResult;
import ru.antoncharov.processor.repository.DocumentRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
@RequiredArgsConstructor
public class ConcurrentApproveService {
    private final BatchProcessor batchProcessor; // Используем наш атомарный метод
    private final DocumentRepository repository;

    private BatchOperationResult processData(Long id, String initiator) {
        try {
            return batchProcessor.approveSingle(id, initiator);
        } catch (Exception e) {
            return new BatchOperationResult(id, OperationResult.REGISTRY_ERROR);
        }
    }

    public ConcurrentSummary runConcurrentTest(ConcurrentApproveRequest request) {
        ExecutorService executor = Executors.newFixedThreadPool(request.threads());

        List<CompletableFuture<BatchOperationResult>> futures = new ArrayList<>();

        for (int i = 0; i < request.attempts(); i++) {
            futures.add(CompletableFuture.supplyAsync(
                    () -> processData(request.documentId(), request.initiator()),
                    executor
            ));
        }

        // Ждем завершения всех задач
        List<BatchOperationResult> results = futures.stream()
                .map(CompletableFuture::join)
                .toList();

        executor.shutdown();

        // Собираем статистику
        long success = results.stream().filter(r -> OperationResult.SUCCESS.equals(r.result())).count();
        long conflict = results.stream().filter(r -> OperationResult.CONFLICT.equals(r.result())).count();
        long errors = results.size() - success - conflict;

        String finalStatus = repository.findById(request.documentId())
                .map(doc -> doc.getStatus().name())
                .orElse("NOT_FOUND");

        return new ConcurrentSummary(
                request.documentId(),
                finalStatus,
                success,
                conflict,
                errors,
                results.size()
        );
    }
}

