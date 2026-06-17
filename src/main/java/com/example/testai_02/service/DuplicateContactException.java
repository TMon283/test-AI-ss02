package com.example.testai_02.service;

import lombok.Getter;

@Getter
public class DuplicateContactException extends RuntimeException {

    private final String field;

    public DuplicateContactException(String field, String message) {
        super(message);
        this.field = field;
    }
}
