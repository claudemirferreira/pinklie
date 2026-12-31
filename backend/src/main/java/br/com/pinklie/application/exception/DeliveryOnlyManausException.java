package br.com.pinklie.application.exception;

public class DeliveryOnlyManausException extends RuntimeException {

    public DeliveryOnlyManausException() {
        super("No MVP a entrega é somente em Manaus.");
    }
}
