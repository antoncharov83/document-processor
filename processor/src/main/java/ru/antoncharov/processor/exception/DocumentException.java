package ru.antoncharov.processor.exception;

import lombok.Getter;

@Getter
public class DocumentException extends RuntimeException {
    private final String code;
    public DocumentException(String code, String message) {
        super(message);
        this.code = code;
    }
}
