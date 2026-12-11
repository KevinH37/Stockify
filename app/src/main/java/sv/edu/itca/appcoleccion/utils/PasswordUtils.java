package sv.edu.itca.appcoleccion.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

public final class PasswordUtils {

    private PasswordUtils() {
    }

    public static String hash(String password) {
        if (password == null) return "";
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                result.append(String.format(Locale.US, "%02x", b));
            }
            return result.toString();
        } catch (NoSuchAlgorithmException e) {
            return password;
        }
    }

    public static boolean isHashed(String value) {
        return value != null && value.matches("[0-9a-f]{64}");
    }

    public static boolean verify(String password, String stored) {
        if (password == null || stored == null) return false;
        if (isHashed(stored)) {
            return constantTimeEquals(hash(password), stored);
        }
        return constantTimeEquals(password, stored);
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) return false;
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }
}
