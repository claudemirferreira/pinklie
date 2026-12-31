package br.com.pinklie.domain.model;

public final class Cnpj {

    private static final int[] FIRST = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] SECOND = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    private final String value;

    private Cnpj(String value) {
        this.value = value;
    }

    public static Cnpj parse(String raw) {
        String digits = Cpf.digits(raw);
        if (digits.length() != 14 || digits.chars().distinct().count() == 1 || !validDigits(digits)) {
            throw new IllegalArgumentException("CNPJ inválido");
        }
        return new Cnpj(digits);
    }

    public String value() {
        return value;
    }

    private static boolean validDigits(String digits) {
        return checkDigit(digits, FIRST) == digits.charAt(12) - '0'
                && checkDigit(digits, SECOND) == digits.charAt(13) - '0';
    }

    private static int checkDigit(String digits, int[] weights) {
        int sum = 0;
        for (int i = 0; i < weights.length; i++) {
            sum += (digits.charAt(i) - '0') * weights[i];
        }
        int mod = sum % 11;
        return mod < 2 ? 0 : 11 - mod;
    }
}
