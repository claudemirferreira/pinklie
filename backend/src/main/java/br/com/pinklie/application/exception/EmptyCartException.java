package br.com.pinklie.application.exception;

public class EmptyCartException extends RuntimeException {

    public EmptyCartException() {
        super("Sacola vazia");
    }
}
