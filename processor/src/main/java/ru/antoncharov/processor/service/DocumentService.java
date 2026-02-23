package ru.antoncharov.processor.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import ru.antoncharov.processor.dto.BatchOperationResult;
import ru.antoncharov.processor.dto.BatchRequest;
import ru.antoncharov.processor.dto.BatchResponse;
import ru.antoncharov.processor.dto.DocumentCreateDto;
import ru.antoncharov.processor.dto.DocumentDto;
import ru.antoncharov.processor.dto.DocumentFilterDto;
import ru.antoncharov.processor.entity.Document;
import ru.antoncharov.processor.enums.DocumentStatus;
import ru.antoncharov.processor.enums.OperationResult;
import ru.antoncharov.processor.exception.DocumentException;
import ru.antoncharov.processor.mapper.DocumentMapper;
import ru.antoncharov.processor.repository.DocumentRepository;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentService {
    private final DocumentRepository repository;
    private final BatchProcessor batchProcessor;
    private final DocumentMapper mapper;

    @Transactional
    public DocumentDto create(final DocumentCreateDto dto) {
        final Document doc = Document.builder()
                .author(dto.author())
                .title(dto.title())
                .status(DocumentStatus.DRAFT)
                .build();

        return mapper.toDto(repository.save(doc));
    }

    @Transactional
    public Page<@NonNull DocumentDto> findAll(List<Long> ids, Pageable pageable) {
        if (ids != null && !ids.isEmpty()) {
            return repository.findByIdIn(ids, pageable).map(mapper::toDto);
        }
        return repository.findAll(pageable).map(mapper::toDto);
    }

    @Transactional
    public DocumentDto findByIdWithHistory(Long id) {
        return mapper.toDto(repository.findById(id)
                .orElseThrow(() -> new DocumentException(HttpStatus.NOT_FOUND.toString(), "Документ не найден")));
    }

    public Page<@NonNull DocumentDto> search(DocumentFilterDto filter, Pageable pageable) {
        Specification<@NonNull Document> spec = DocumentSpecifications.build(filter);
        return repository.findAll(spec, pageable)
                .map(mapper::toDto);
    }


    public BatchResponse processBatchSubmit(BatchRequest request) {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<BatchOperationResult>> results = request.ids().stream()
                    .map(id ->
                             executor.submit(() -> batchProcessor.submitSingle(id, request.initiator())))
                    .toList();

            return new BatchResponse(
                    results.stream().map(f -> {
                        try {
                            return f.get();
                        }
                        catch (InterruptedException | ExecutionException e) {
                            log.error("Error when approve", e);
                            throw new RuntimeException(e);
                        }
                    }
            ).toList());
        }
    }

    private BatchOperationResult processData(Long id, String initiator) {
        try {
            return batchProcessor.approveSingle(id, initiator);
        } catch (Exception e) {
            return new BatchOperationResult(id, OperationResult.REGISTRY_ERROR);
        }
    }

    public BatchResponse processBatchApprove(BatchRequest request) {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<BatchOperationResult>> results = request.ids().stream()
                    .map(id ->
                            executor.submit(() -> processData(id, request.initiator())))
                    .toList();

            return new BatchResponse(
                    results.stream().map(f -> {
                                try {
                                    return f.get();
                                }
                                catch (InterruptedException | ExecutionException e) {
                                    log.error("Error when approve", e);
                                    throw new RuntimeException(e);
                                }
                            }
                    ).toList());
        }
    }
}

