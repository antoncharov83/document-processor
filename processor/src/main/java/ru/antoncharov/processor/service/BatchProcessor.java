package ru.antoncharov.processor.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.antoncharov.processor.dto.BatchOperationResult;
import ru.antoncharov.processor.entity.ApprovalRegistry;
import ru.antoncharov.processor.entity.Document;
import ru.antoncharov.processor.enums.Action;
import ru.antoncharov.processor.enums.DocumentStatus;
import ru.antoncharov.processor.enums.OperationResult;
import ru.antoncharov.processor.repository.ApprovalRegistryRepository;
import ru.antoncharov.processor.repository.DocumentRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BatchProcessor {
    private final DocumentRepository repository;
    private final ApprovalRegistryRepository registryRepository;

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public BatchOperationResult submitSingle(Long id, String user) {
        Optional<Document> docOpt = repository.findById(id);
        if (docOpt.isEmpty()) return new BatchOperationResult(id, OperationResult.NOT_FOUND);

        Document doc = docOpt.get();
        if (doc.getStatus() != DocumentStatus.DRAFT) return new BatchOperationResult(id, OperationResult.CONFLICT);

        doc.setStatus(DocumentStatus.SUBMITTED);
        doc.addHistory(user, Action.SUBMIT, "Submitted for approval");
        repository.save(doc);
        return new BatchOperationResult(id, OperationResult.SUCCESS);
    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public BatchOperationResult approveSingle(Long id, String user) {
        Optional<Document> docOpt = repository.findById(id);
        if (docOpt.isEmpty()) return new BatchOperationResult(id, OperationResult.NOT_FOUND);

        Document doc = docOpt.get();
        if (doc.getStatus() != DocumentStatus.SUBMITTED) return new BatchOperationResult(id, OperationResult.CONFLICT);

        doc.setStatus(DocumentStatus.APPROVED);
        doc.addHistory(user, Action.APPROVE, "Final approval");
        repository.save(doc);

        ApprovalRegistry registry = ApprovalRegistry.builder()
                .document(doc)
                .approvedBy(user)
                .build();
        registryRepository.save(registry);

        return new BatchOperationResult(id, OperationResult.SUCCESS);
    }
}

