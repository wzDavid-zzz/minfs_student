package com.ksyun.campus.client.util;


import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * @author Excelsior
 */
public class Md5Util {
    public static String getMd5(byte[] content) throws NoSuchAlgorithmException {
        try {
            MessageDigest digest = MessageDigest.getInstance("Md5");
            digest.update(content);
            byte[] bytes = digest.digest();
            StringBuilder builder = new StringBuilder();
            for (byte b : bytes) {
                builder.append(Integer.toString((b & 0xff) + 0x100, 16).substring(1));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Md5 计算失败");
        }
    }
}