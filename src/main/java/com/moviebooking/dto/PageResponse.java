
package com.moviebooking.dto;

import java.util.List;

public class PageResponse<T> {

    private final List<T> content;
    private final int currentPage;
    private final int pageSize;
    private final long totalElements;
    private final int totalPages;
    private final boolean first;
    private final boolean last;

    public PageResponse(
            List<T> content,
            int currentPage,
            int pageSize,
            long totalElements) {

        if (content == null) {
            throw new IllegalArgumentException("Content cannot be null");
        }

        if (currentPage < 0) {
            throw new IllegalArgumentException("Current page cannot be negative");
        }

        if (pageSize <= 0) {
            throw new IllegalArgumentException("Page size must be greater than zero");
        }

        if (totalElements < 0) {
            throw new IllegalArgumentException("Total elements cannot be negative");
        }

        this.content = List.copyOf(content);
        this.currentPage = currentPage;
        this.pageSize = pageSize;
        this.totalElements = totalElements;

        this.totalPages = (int) Math.ceil((double) totalElements / pageSize);

        this.first = currentPage == 0;
        this.last = currentPage >= totalPages - 1;
    }

    public List<T> getContent() {
        return content;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public int getPageSize() {
        return pageSize;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean isFirst() {
        return first;
    }

    public boolean isLast() {
        return last;
    }
}
