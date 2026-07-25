package com.ikea.range.catalog.common.pagination;

// A validated pagination request. Keeps all the "what's a sane page/size" rules in one spot
// so callers can pass raw query params and still get safe values back.
public record PageQuery(int page, int size) {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 20;
    private static final int MAX_SIZE = 100;

    // Falls back to defaults for missing values and caps the size so nobody can pull the whole table.
    public static PageQuery of(Integer page, Integer size) {
        int safePage = (page == null || page < 0) ? DEFAULT_PAGE : page;
        int safeSize = (size == null || size < 1) ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        return new PageQuery(safePage, safeSize);
    }

    public int offset() {
        return page * size;
    }
}
