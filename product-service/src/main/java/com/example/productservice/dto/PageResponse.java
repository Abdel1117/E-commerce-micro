package com.example.productservice.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * A stable JSON shape for paginated results. Spring Data's own {@code Page} has a large,
 * implementation-specific JSON form, so we copy out just what clients need.
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
