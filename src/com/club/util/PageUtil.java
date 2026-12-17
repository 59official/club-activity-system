package com.club.util;

/** 分页工具。 */
public class PageUtil {

    public static int pageOf(int pageNo, int total) {
        int totalPages = (total + 5) / 6;
        if (totalPages < 1) totalPages = 1;
        if (pageNo < 1) pageNo = 1;
        if (pageNo > totalPages) pageNo = totalPages;
        return pageNo;
    }

    public static int totalPagesOf(int total) {
        return (total + 5) / 6;
    }
}
