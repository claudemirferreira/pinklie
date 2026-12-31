package br.com.pinklie.application.exception;

public class IncompleteCepException extends RuntimeException {

    public IncompleteCepException() {
        super("CEP incompleto");
    }
}
