package com.tejasnirman.shared;

public record PageMeta(
        int page,
        int size,
        long totalElements,
        int totalPages
) {}
