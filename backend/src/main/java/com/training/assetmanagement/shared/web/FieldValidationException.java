package com.training.assetmanagement.shared.web;

import lombok.Getter;

import java.util.List;

// Lỗi theo trường phát hiện ở service -> 400 VALIDATION_FAILED kèm fieldErrors.
// message của từng lỗi là MÃ lý do, FE tra câu tiếng Việt theo m
@Getter
public class FieldValidationException extends RuntimeException {

    private final List<FieldErrorDetail> fieldErrors;

    public FieldValidationException(List<FieldErrorDetail> fieldErrors) {
        super(ErrorCode.VALIDATION_FAILED.getMessage());
        this.fieldErrors = List.copyOf(fieldErrors);
    }
}
