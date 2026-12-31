package br.com.pinklie.application.exception;

public class InvalidWebhookException extends RuntimeException {

    public InvalidWebhookException() {
        super("Webhook inválido");
    }
}
