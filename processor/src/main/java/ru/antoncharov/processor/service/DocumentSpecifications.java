package ru.antoncharov.processor.service;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import ru.antoncharov.processor.dto.DocumentFilterDto;
import ru.antoncharov.processor.entity.Document;

import java.util.ArrayList;
import java.util.List;

public class DocumentSpecifications {
    public static Specification<Document> build(DocumentFilterDto filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.status() != null) {
                predicates.add(cb.equal(root.get("status"), filter.status()));
            }
            if (filter.author() != null && !filter.author().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("author")), "%" + filter.author().toLowerCase() + "%"));
            }
            if (filter.dateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), filter.dateFrom()));
            }
            if (filter.dateTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), filter.dateTo()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

