package br.com.pinklie.domain.model;

public final class Cpf {

    private final String value;

    private Cpf(String value) {
        this.value = value;
    }

    public static Cpf parse(String raw) {
        String digits = digits(raw);
        if (digits.length() != 11 || digits.chars().distinct().count() == 1 || !validDigits(digits)) {
            throw new IllegalArgumentException("CPF inválido");
        }
        return new Cpf(digits);
    }

    public String value() {
        return value;
    }

    static String digits(String raw) {
        return raw == null ? "" : raw.replaceAll("\\D", "");
    }

    private static boolean validDigits(String digits) {
        return checkDigit(digits, 9) == digits.charAt(9) - '0'
                && checkDigit(digits, 10) == digits.charAt(10) - '0';
    }

    private static int checkDigit(String digits, int length) {
        int sum = 0;
        for (int i = 0; i < length; i++) {
            sum += (digits.charAt(i) - '0') * (length + 1 - i);
        }
        int mod = sum % 11;
        return mod < 2 ? 0 : 11 - mod;
    }
}
