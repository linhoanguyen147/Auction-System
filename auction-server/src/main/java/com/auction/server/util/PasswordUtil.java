package com.auction.server.util;

import java.security.MessageDigest; 
import java.security.NoSuchAlgorithmException; 
import java.security.SecureRandom; 
import java.util.Base64;           






























public final class PasswordUtil {

    
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {} 

    











    public static String hash(String plainText) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt); 
        return Base64.getEncoder().encodeToString(salt) + ":" + sha256Hex(salt, plainText);
    }

    










    public static boolean verify(String plainText, String stored) {
        if (stored == null) return false;

        
        if (!stored.contains(":")) {
            
            return sha256Hex(new byte[0], plainText).equalsIgnoreCase(stored);
        }

        
        String[] parts = stored.split(":", 2);
        byte[] salt = Base64.getDecoder().decode(parts[0]); 
        String expectedHash = parts[1];
        return expectedHash.equalsIgnoreCase(sha256Hex(salt, plainText));
    }

    






    private static String sha256Hex(byte[] salt, String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);                    
            byte[] digest = md.digest(text.getBytes()); 
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b)); 
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
