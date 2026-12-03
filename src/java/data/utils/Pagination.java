package data.utils;

public final class Pagination {
    private final int page;
    private final int pageSize;
    private final int totalPages;
    private final long totalRows;

    public Pagination(String rawPage, long totalRows, int pageSize) {
        this.totalRows = Math.max(0, totalRows);
        this.pageSize = Math.max(1, pageSize);
        this.totalPages = (int) Math.max(1, (this.totalRows + this.pageSize - 1) / this.pageSize);
        int requested = Validator.parseInt(rawPage, 1);
        this.page = Math.min(Math.max(1, requested), totalPages);
    }

    public int getPage() {
        return page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public long getTotalRows() {
        return totalRows;
    }

    public int getOffset() {
        return (page - 1) * pageSize;
    }

    public boolean isHasPrevious() {
        return page > 1;
    }

    public boolean isHasNext() {
        return page < totalPages;
    }
}
