package com.club.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** PageUtil 单元测试：每页 6 条，页码越界自动纠正。 */
public class PageUtilTest {

    @Test
    public void totalPagesRoundsUpToSixPerPage() {
        assertEquals(0, PageUtil.totalPagesOf(0));
        assertEquals(1, PageUtil.totalPagesOf(1));
        assertEquals(1, PageUtil.totalPagesOf(6));
        assertEquals(2, PageUtil.totalPagesOf(7));
        assertEquals(2, PageUtil.totalPagesOf(12));
        assertEquals(3, PageUtil.totalPagesOf(13));
    }

    @Test
    public void pageNoBelowOneBecomesOne() {
        assertEquals(1, PageUtil.pageOf(0, 10));
        assertEquals(1, PageUtil.pageOf(-5, 10));
        assertEquals(1, PageUtil.pageOf(1, 0));   // 没有数据时也至少返回第 1 页
    }

    @Test
    public void pageNoAboveLastBecomesLast() {
        assertEquals(1, PageUtil.pageOf(99, 3));
        assertEquals(4, PageUtil.pageOf(99, 20)); // 20 条 → 4 页
        assertEquals(2, PageUtil.pageOf(99, 10)); // 10 条 → 2 页
    }

    @Test
    public void pageNoInsideRangeIsKept() {
        assertEquals(2, PageUtil.pageOf(2, 20));
        assertEquals(4, PageUtil.pageOf(4, 20));
        assertEquals(3, PageUtil.pageOf(3, 20));
    }
}
