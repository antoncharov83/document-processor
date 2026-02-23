package ru.antoncharov.processor.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.antoncharov.processor.dto.BatchRequest;
import ru.antoncharov.processor.dto.BatchResponse;
import ru.antoncharov.processor.dto.DocumentCreateDto;
import ru.antoncharov.processor.dto.DocumentDto;
import ru.antoncharov.processor.entity.Document;
import ru.antoncharov.processor.enums.DocumentStatus;
import ru.antoncharov.processor.enums.OperationResult;
import ru.antoncharov.processor.repository.ApprovalRegistryRepository;
import ru.antoncharov.processor.repository.DocumentRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@ActiveProfiles("test")
class DocumentServiceTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @Autowired
    private DocumentService documentService;

    @Autowired
    private DocumentRepository repository;

    @MockitoBean
    private ApprovalRegistryRepository registryRepository;

    @Test
    @DisplayName("Happy-path: создание одного документа")
    void createOneDocumentHappyPath() {
        DocumentCreateDto dto = new DocumentCreateDto("User 1", "Test Doc");

        DocumentDto saved = documentService.create(dto);

        assertThat(saved.id()).isNotNull();
        assertThat(saved.status()).isEqualTo(DocumentStatus.DRAFT.toString());
        assertThat(saved.title()).isEqualTo("Test Doc");
    }

    @Test
    @DisplayName("Пакетный submit: перевод нескольких DRAFT в SUBMITTED")
    void batchSubmitHappyPath() {
        Document doc1 = repository.save(
                Document.builder()
                        .title("Doc 1")
                        .author("Author")
                        .build());
        Document doc2 = repository.save(
                Document.builder()
                        .title("Doc Registry Fail")
                        .author("Author")
                        .status(DocumentStatus.SUBMITTED)
                        .build());
        BatchRequest request = new BatchRequest(List.of(doc1.getId(), doc2.getId()), "Submitter");

        BatchResponse response = documentService.processBatchSubmit(request);

        assertThat(response.results()).hasSize(2);
        assertThat(repository.findById(doc1.getId()).get().getStatus()).isEqualTo(DocumentStatus.SUBMITTED);
        assertThat(response.results().get(0).result()).isEqualTo(OperationResult.SUCCESS);
    }

    @Test
    @DisplayName("Пакетный approve: частичные результаты (успех + конфликт)")
    void batchApprovePartialResults() {
        // Один в нужном статусе, другой в DRAFT (ошибка перехода)
        Document docOk = repository.save(
                Document.builder()
                        .title("Doc Ok")
                        .author("Author")
                        .status(DocumentStatus.SUBMITTED)
                        .build());
        Document docFail = repository.save(
                Document.builder()
                        .title("Doc Fail")
                        .author("Author")
                        .status(DocumentStatus.DRAFT)
                        .build());

        BatchRequest request = new BatchRequest(List.of(docOk.getId(), docFail.getId()), "Approver");

        BatchResponse response = documentService.processBatchApprove(request);

        assertThat(response.results()).extracting("result")
                .containsExactlyInAnyOrder(OperationResult.SUCCESS, OperationResult.CONFLICT);
        assertThat(repository.findById(docOk.getId()).get().getStatus()).isEqualTo(DocumentStatus.APPROVED);
        assertThat(repository.findById(docFail.getId()).get().getStatus()).isEqualTo(DocumentStatus.DRAFT);
    }

    @Test
    @DisplayName("Откат approve: ошибка записи в реестр откатывает статус только одного документа")
    void rollbackApproveOnRegistryError() {
        Document doc = repository.save(
                Document.builder()
                        .title("Doc Registry Fail")
                        .author("Author")
                        .status(DocumentStatus.SUBMITTED)
                .build());

        // Имитируем падение БД при записи в реестр
        doThrow(new RuntimeException("DB Connection Fail"))
                .when(registryRepository).save(any());

        BatchRequest request = new BatchRequest(List.of(doc.getId()), "Approver");
        BatchResponse response = documentService.processBatchApprove(request);

        // Статус документа в основной таблице должен остаться SUBMITTED (откат REQUIRES_NEW)
        Document finalDoc = repository.findById(doc.getId()).get();
        assertThat(finalDoc.getStatus()).isEqualTo(DocumentStatus.SUBMITTED);
        assertThat(response.results().get(0).result()).isEqualTo(OperationResult.REGISTRY_ERROR);
    }
}
