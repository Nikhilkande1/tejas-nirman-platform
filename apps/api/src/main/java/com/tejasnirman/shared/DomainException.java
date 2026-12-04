package com.tejasnirman.shared;

import java.util.List;

public class DomainException extends RuntimeException {
    private final ErrorCode code;
    private final List<ApiFieldError> fieldErrors;

    public DomainException(ErrorCode code, String message) {
        super(message);
        this.code = code;
        this.fieldErrors = List.of();
    }

    public DomainException(ErrorCode code, String message, List<ApiFieldError> fieldErrors) {
        super(message);
        this.code = code;
        this.fieldErrors = fieldErrors;
    }

    public ErrorCode getCode() {
        return code;
    }

    public List<ApiFieldError> getFieldErrors() {
        return fieldErrors;
    }
}
