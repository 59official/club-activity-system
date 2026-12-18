package com.club.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/** MD5Util 单元测试：不依赖数据库。 */
public class MD5UtilTest {

    @Test
    public void md5OfKnownStrings() {
        // RFC 1321 的经典测试向量
        assertEquals("900150983cd24fb0d6963f7d28e17f72", MD5Util.md5("abc"));
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", MD5Util.md5(""));
    }

    @Test
    public void passwordHashMatchesUsernamePlusPassword() {
        // 本项目的约定：库里存的是 MD5(username + password)
        assertEquals("a66abb5684c45962d887564f08346e8d", MD5Util.md5("admin" + "123456"));
        assertEquals("7891f6366f574812dcdf0e18bded3ee2", MD5Util.md5("student1" + "123456"));
    }

    @Test
    public void md5Is32CharsLowercaseHex() {
        String h = MD5Util.md5("club-activity-system");
        assertEquals(32, h.length());
        assertTrue("应全部是小写十六进制字符", h.matches("[0-9a-f]{32}"));
    }

    @Test
    public void md5IsDeterministicAndCaseSensitive() {
        assertEquals(MD5Util.md5("student1" + "123456"), MD5Util.md5("student1" + "123456"));
        assertNotEquals(MD5Util.md5("Admin123456"), MD5Util.md5("admin123456"));
        assertNotEquals(MD5Util.md5("student1" + "123456"), MD5Util.md5("student1123456 "));
    }
}
