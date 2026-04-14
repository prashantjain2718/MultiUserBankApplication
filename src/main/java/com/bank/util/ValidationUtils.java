package com.bank.util;

import io.github.cdimascio.dotenv.Dotenv;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class ValidationUtils {
    
    // Load environment variables from .env file at project root
    private static final Dotenv dotenv = Dotenv.load();

    public static boolean isValidPin(String pin) {
        String regex = dotenv.get("PIN_REGEX");
        if (regex == null) {
            throw new IllegalStateException("PIN_REGEX not found in .env file.");
        }
        return pin != null && pin.matches(regex);
    }

    public static boolean isValidMobile(String mobile) {
        String regex = dotenv.get("MOBILE_REGEX");
        if (regex == null) {
            throw new IllegalStateException("MOBILE_REGEX not found in .env file.");
        }
        return mobile != null && mobile.matches(regex);
    }

    public static String hashString(String input) {
        if (input == null) return null;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedhash = digest.digest(input.getBytes());
            StringBuilder hexString = new StringBuilder(2 * encodedhash.length);
            for (byte b : encodedhash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error executing hash algorithm", e);
        }
    }
}
