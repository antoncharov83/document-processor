package ru.antoncharov.processor.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.antoncharov.processor.entity.Document;
import ru.antoncharov.processor.enums.DocumentStatus;

import java.util.Collection;
import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long>, JpaSpecificationExecutor<Document> {
    Page<Document> findByIdIn(Collection<Long> ids, Pageable pageable);
    @Query("SELECT d.id FROM Document d WHERE d.status = :status")
    List<Long> findIdsByStatus(@Param("status") DocumentStatus status, Pageable pageable);
    long countByStatus(DocumentStatus status);
}
