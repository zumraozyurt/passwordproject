package loginapp;

import java.util.regex.Pattern;

public class CheckPasswordStrength {

    public static boolean isPasswordStrong(String password) {
        if (password == null || password.length() < 8) return false;

        Pattern upper = Pattern.compile("[A-Z]");
        Pattern lower = Pattern.compile("[a-z]");
        Pattern digit = Pattern.compile("[0-9]");
        Pattern special = Pattern.compile("[^A-Za-z0-9]");

        return upper.matcher(password).find() &&
               lower.matcher(password).find() &&
               digit.matcher(password).find() &&
               special.matcher(password).find();
    }

    public static String getPasswordStrengthMessage(String password) {
        if (password == null) return "Password cannot be null";

        if (password.length() < 8) return "Password must be at least 8 characters";
        if (!Pattern.compile("[A-Z]").matcher(password).find()) return "Password must contain at least one uppercase letter";
        if (!Pattern.compile("[a-z]").matcher(password).find()) return "Password must contain at least one lowercase letter";
        if (!Pattern.compile("[0-9]").matcher(password).find()) return "Password must contain at least one digit";
        if (!Pattern.compile("[^A-Za-z0-9]").matcher(password).find()) return "Password must contain at least one special character";

        return "Password is strong";
    }
}
