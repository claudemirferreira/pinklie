package br.com.pinklie.application.exception;

public class PaymentMethodsRequiredException extends RuntimeException {

    public PaymentMethodsRequiredException() {
        super("Pelo menos um meio de pagamento deve permanecer ativo");
    }
}
