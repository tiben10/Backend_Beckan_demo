package com.cripto005.demo.util;

import java.security.MessageDigest;

public class HashUtil {

    private static final String SALT = "ARRIBA_ALIANZA";

    public static String sha256ConSalt(String password) {
        try {
            String passwordConSalt = SALT + password;

            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(passwordConSalt.getBytes("UTF-8"));

            StringBuilder hexString = new StringBuilder();

            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }

            return hexString.toString();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}