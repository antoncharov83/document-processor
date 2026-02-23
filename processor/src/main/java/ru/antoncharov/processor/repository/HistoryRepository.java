package ru.antoncharov.processor.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.antoncharov.processor.entity.History;

@Repository
public interface HistoryRepository extends JpaRepository<History, Long> {
}
