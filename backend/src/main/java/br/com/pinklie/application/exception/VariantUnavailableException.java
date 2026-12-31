package br.com.pinklie.application.exception;

public class VariantUnavailableException extends RuntimeException {

    public VariantUnavailableException() {
        super("Variante indisponível");
    }
}
