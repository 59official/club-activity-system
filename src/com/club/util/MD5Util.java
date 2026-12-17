package com.club.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** MD5 摘要工具：密码 = MD5(用户名 + 明文密码)。 */
public class MD5Util {

    public static String md5(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(32);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
