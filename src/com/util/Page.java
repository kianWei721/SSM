package com.util;

/** Bounded pagination for legacy list views. */
public class Page {
    public static final int MAX_SIZE = 100;
    public static final int MAX_PAGE = 1000000;
    private int size = 10;
    private int currentPage = 1;
    private int totalCount;
    private int totalPage;

    public int getPrePage() { return Math.max(1, currentPage - 1); }
    public int getNextPage() { return Math.max(1, Math.min(currentPage + 1, totalPage)); }
    public int getSize() { return size; }
    public void setSize(int size) {
        this.size = Math.max(1, Math.min(size, MAX_SIZE));
        recalculate();
    }
    public int getCurrentPage() { return currentPage; }
    public void setCurrentPage(int currentPage) {
        this.currentPage = Math.max(1, Math.min(currentPage, MAX_PAGE));
    }
    public int getTotalCount() { return totalCount; }
    public void setTotalCount(int totalCount) {
        this.totalCount = Math.max(0, totalCount);
        recalculate();
    }
    public int getTotalPage() { return totalPage; }
    public void setTotalPage(int totalPage) { this.totalPage = Math.max(0, totalPage); }
    private void recalculate() { totalPage = (int) ((totalCount + (long) size - 1) / size); }
}
