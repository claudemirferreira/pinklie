package br.com.pinklie.application.exception;

public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Credencial inválida");
    }
}
