package ru.antoncharov.processor.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.antoncharov.processor.dto.BatchRequest;
import ru.antoncharov.processor.dto.BatchResponse;
import ru.antoncharov.processor.dto.ConcurrentApproveRequest;
import ru.antoncharov.processor.dto.ConcurrentSummary;
import ru.antoncharov.processor.dto.DocumentCreateDto;
import ru.antoncharov.processor.dto.DocumentDto;
import ru.antoncharov.processor.dto.DocumentFilterDto;
import ru.antoncharov.processor.service.ConcurrentApproveService;
import ru.antoncharov.processor.service.DocumentService;
import org.jspecify.annotations.NonNull;

import java.util.List;

@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
public class DocumentController {
    private final DocumentService documentService;
    private final ConcurrentApproveService concurrentApproveService;

    @PostMapping
    public DocumentDto create(@RequestBody DocumentCreateDto dto) {
        return documentService.create(dto);
    }

    @GetMapping
    public Page<@NonNull DocumentDto> getDocuments(
            @RequestParam(required = false) List<Long> ids,
            @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return documentService.findAll(ids, pageable);
    }

    @GetMapping("/{id}")
    public DocumentDto getOne(@PathVariable Long id) {
        return documentService.findByIdWithHistory(id);
    }

    @PostMapping("/submit-batch")
    public BatchResponse submitBatch(@RequestBody BatchRequest request) {
        return documentService.processBatchSubmit(request);
    }

    @PostMapping("/approve-batch")
    public BatchResponse approveBatch(@RequestBody BatchRequest request) {
        return documentService.processBatchApprove(request);
    }

    @GetMapping("/search")
    public Page<@NonNull DocumentDto> search(
            DocumentFilterDto filter,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        return documentService.search(filter, pageable);
    }

    @PostMapping("/test-concurrency")
    public ConcurrentSummary testConcurrency(@RequestBody ConcurrentApproveRequest request) {
        return concurrentApproveService.runConcurrentTest(request);
    }

}
