package ru.antoncharov.processor.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.antoncharov.processor.dto.BatchRequest;
import ru.antoncharov.processor.dto.BatchResponse;
import ru.antoncharov.processor.enums.DocumentStatus;
import ru.antoncharov.processor.enums.OperationResult;
import ru.antoncharov.processor.repository.DocumentRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
@Profile("!test")
public class DocumentWorkers {
    private final DocumentRepository repository;
    private final DocumentService documentService;

    @Value("${app.batch-size}")
    private int batchSize;

    @Scheduled(fixedDelayString = "${app.workers.submit-rate}")
    public void runSubmitWorker() {
        long totalPending = repository.countByStatus(DocumentStatus.DRAFT);
        if (totalPending == 0) return;

        log.info(">>> [SUBMIT-WORKER] Найдено документов в DRAFT: {}. Берем в обработку: {}", totalPending, Math.min(totalPending, batchSize));

        long start = System.currentTimeMillis();
        List<Long> ids = repository.findIdsByStatus(DocumentStatus.DRAFT, PageRequest.of(0, batchSize));

        BatchResponse response = documentService.processBatchSubmit(new BatchRequest(ids, "SUBMIT_WORKER"));

        long duration = System.currentTimeMillis() - start;
        log.info(">>> [SUBMIT-WORKER] Пачка обработана за {} мс. Результаты: {}. Осталось в очереди: {}",
                duration, getSummary(response), totalPending - ids.size());
    }

    @Scheduled(fixedDelayString = "${app.workers.approve-rate}")
    public void runApproveWorker() {
        long totalPending = repository.countByStatus(DocumentStatus.SUBMITTED);
        if (totalPending == 0) return;

        log.info(">>> [APPROVE-WORKER] Найдено документов в SUBMITTED: {}. Берем в обработку: {}", totalPending, Math.min(totalPending, batchSize));

        long start = System.currentTimeMillis();
        List<Long> ids = repository.findIdsByStatus(DocumentStatus.SUBMITTED, PageRequest.of(0, batchSize));

        BatchResponse response = documentService.processBatchApprove(new BatchRequest(ids, "APPROVE_WORKER"));

        long duration = System.currentTimeMillis() - start;
        log.info(">>> [APPROVE-WORKER] Пачка обработана за {} мс. Результаты: {}. Осталось в очереди: {}",
                duration, getSummary(response), totalPending - ids.size());
    }

    private String getSummary(BatchResponse response) {
        long success = response.results().stream().filter(r -> OperationResult.SUCCESS.equals(r.result())).count();
        return "Успешно: " + success + ", Ошибок/Конфликтов: " + (response.results().size() - success);
    }
}


