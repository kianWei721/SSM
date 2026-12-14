package com.util;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
public class PageTest {
    @Test public void boundsParameters() {
        Page p = new Page();
        p.setSize(0); p.setCurrentPage(-5);
        assertEquals(1, p.getSize()); assertEquals(1, p.getCurrentPage());
        p.setSize(Integer.MAX_VALUE); p.setCurrentPage(Integer.MAX_VALUE);
        assertEquals(Page.MAX_SIZE, p.getSize()); assertEquals(Page.MAX_PAGE, p.getCurrentPage());
    }
    @Test public void recalculatesAfterSizeChange() {
        Page p = new Page(); p.setTotalCount(21);
        assertEquals(3, p.getTotalPage());
        p.setSize(20); assertEquals(2, p.getTotalPage());
    }
    @Test public void handlesEmptyAndLargeCounts() {
        Page p = new Page(); assertEquals(1, p.getNextPage());
        p.setSize(100); p.setTotalCount(Integer.MAX_VALUE);
        assertEquals(21474837, p.getTotalPage());
        p.setTotalCount(-1); assertEquals(0, p.getTotalCount());
    }
}
