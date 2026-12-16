package br.edu.catolica.customer_ms.utils;

public final class Redactor {

    private static final String MASK = "***";

    private Redactor() {
    }

    public static String cpf(String value) {
        if (value == null || value.isBlank()) {
            return MASK;
        }
        String digits = value.replaceAll("\\D", "");
        if (digits.length() != 11) {
            return MASK;
        }
        return "***.***.***-" + digits.substring(9);
    }

    public static String email(String value) {
        if (value == null || value.isBlank()) {
            return MASK;
        }
        String trimmed = value.trim();
        int at = trimmed.indexOf('@');
        if (at <= 0 || at != trimmed.lastIndexOf('@') || at == trimmed.length() - 1
                || trimmed.chars().anyMatch(Character::isWhitespace)) {
            return MASK;
        }
        return trimmed.charAt(0) + "***@" + trimmed.substring(at + 1);
    }

    public static String phone(String value) {
        if (value == null || value.isBlank()) {
            return MASK;
        }
        String digits = value.replaceAll("\\D", "");
        if (digits.length() < 10 || digits.length() > 11) {
            return MASK;
        }
        return "*******" + digits.substring(digits.length() - 4);
    }
}
