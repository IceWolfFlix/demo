package com.example.demo.advice;

import com.example.demo.dto.FieldErrorDetail;

import java.util.List;

public class MultipleFieldConflictException extends RuntimeException {
    private final List<FieldErrorDetail> errors;

    public MultipleFieldConflictException(List<FieldErrorDetail> errors) {
        super("Multiple field conflicts");
        this.errors = errors;
    }

    public List<FieldErrorDetail> getErrors() {
        return errors;
    }
}
