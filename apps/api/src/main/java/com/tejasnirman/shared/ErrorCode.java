package com.tejasnirman.shared;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST),
    AUTHENTICATION_REQUIRED(HttpStatus.UNAUTHORIZED),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED),
    TENANT_ACCESS_DENIED(HttpStatus.FORBIDDEN),
    PERMISSION_DENIED(HttpStatus.FORBIDDEN),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND),
    RESOURCE_CONFLICT(HttpStatus.CONFLICT),
    CONFLICT_OPTIMISTIC_LOCK(HttpStatus.CONFLICT),
    RATE_LIMIT_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS),
    TOKEN_INVALID_OR_EXPIRED(HttpStatus.BAD_REQUEST),
    SUPPLIER_NOT_APPROVED(HttpStatus.FORBIDDEN),
    PO_APPROVAL_REQUIRED(HttpStatus.CONFLICT),
    INVALID_WORKFLOW_STATE(HttpStatus.CONFLICT),
    INVALID_FILE_UPLOAD(HttpStatus.BAD_REQUEST),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR);

    private final HttpStatus status;

    ErrorCode(HttpStatus status) {
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
