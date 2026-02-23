package ru.antoncharov.processor.mapper;

import org.mapstruct.Mapper;
import ru.antoncharov.processor.dto.DocumentDto;
import ru.antoncharov.processor.entity.Document;

@Mapper(componentModel = "spring")
public interface DocumentMapper {
    Document fromDto(DocumentDto dto);
    DocumentDto toDto(Document document);
}
