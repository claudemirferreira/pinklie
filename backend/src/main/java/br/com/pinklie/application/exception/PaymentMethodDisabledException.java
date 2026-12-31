package br.com.pinklie.application.exception;

public class PaymentMethodDisabledException extends RuntimeException {

    public PaymentMethodDisabledException() {
        super("Meio de pagamento indisponível");
    }
}
