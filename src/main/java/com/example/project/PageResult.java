package com.example.project;

import java.util.List;

public class PageResult<T> {

    private final List<T> items;
    private final int currentPage;
    private final int totalPages;

    public PageResult(List<T> items, long totalItems, int page, int size) {
        this.items = items;
        this.currentPage = page;
        this.totalPages = size > 0 ? (int) Math.ceil((double) totalItems / size) : 0;
    }

    public List<T> getItems() { return items; }
    public int getCurrentPage() { return currentPage; }
    public int getTotalPages() { return totalPages; }
}
