package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PasswordUtil {
    private PasswordUtil(){}
    public static String hash(String plainText) {
        try{
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = messageDigest.digest(plainText.getBytes(StandardCharsets.UTF_8));
            StringBuilder stringBuilder = new StringBuilder();
            for (byte currentByte : bytes) {
                stringBuilder.append(String.format("%02X", currentByte));
            }
            return stringBuilder.toString();
        }catch(NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available.", exception);
        }
    }
    public static boolean matches(String plainText, String hashedValue) {
        return hashedValue != null && hash(plainText).equalsIgnoreCase(hashedValue.trim());
    }
}
