package ru.antoncharov.processor.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.antoncharov.processor.entity.ApprovalRegistry;

public interface ApprovalRegistryRepository extends JpaRepository<ApprovalRegistry, Long> {
}
