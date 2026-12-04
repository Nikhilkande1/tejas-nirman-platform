package com.tejasnirman.shared;

import org.slf4j.MDC;

public record ApiResponse<T>(
        boolean success,
        T data,
        PageMeta meta,
        ApiError error,
        String traceId
) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null, null, MDC.get("traceId"));
    }

    public static <T> ApiResponse<T> ok(T data, PageMeta meta) {
        return new ApiResponse<>(true, data, meta, null, MDC.get("traceId"));
    }

    public static <T> ApiResponse<T> fail(ErrorCode code, String message) {
        return new ApiResponse<>(false, null, null, new ApiError(code.name(), message, java.util.List.of()), MDC.get("traceId"));
    }

    public static <T> ApiResponse<T> fail(ErrorCode code, String message, java.util.List<ApiFieldError> fieldErrors) {
        return new ApiResponse<>(false, null, null, new ApiError(code.name(), message, fieldErrors), MDC.get("traceId"));
    }
}
