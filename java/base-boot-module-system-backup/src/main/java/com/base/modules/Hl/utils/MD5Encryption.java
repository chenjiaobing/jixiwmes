package com.base.modules.Hl.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MD5Encryption {
    public static String generateMD5(String str) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("MD5");
        md.update(str.getBytes());
        byte[] digest = md.digest();

        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b & 0xff));
        }

        return sb.toString();
    }

    public static void main(String[] args) {
        try {
            String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
            String concatenatedStr = "ba4f8600bdc84dc29f488ba54aea6ecd" + "NDc2YmFlODY5MzhiNzNiNw" + timestamp;
            String md5Hash = generateMD5(concatenatedStr);

            System.out.println(md5Hash);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
    }
}
