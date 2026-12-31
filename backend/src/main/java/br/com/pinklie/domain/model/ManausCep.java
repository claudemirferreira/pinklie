package br.com.pinklie.domain.model;

public final class ManausCep {

    private static final int MIN = 69_000_000;
    private static final int MAX = 69_099_999;

    private final String value;

    private ManausCep(String value) {
        this.value = value;
    }

    public static ManausCep parse(String raw) {
        String digits = raw == null ? "" : raw.replaceAll("\\D", "");
        if (digits.length() != 8) {
            throw new IllegalArgumentException("CEP incompleto");
        }
        int numeric = Integer.parseInt(digits);
        if (numeric < MIN || numeric > MAX) {
            throw new IllegalArgumentException("CEP fora de Manaus");
        }
        return new ManausCep(digits.substring(0, 5) + "-" + digits.substring(5));
    }

    public String value() {
        return value;
    }
}
