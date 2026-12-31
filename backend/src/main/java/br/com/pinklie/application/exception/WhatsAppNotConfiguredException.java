package br.com.pinklie.application.exception;

public class WhatsAppNotConfiguredException extends RuntimeException {

    public WhatsAppNotConfiguredException() {
        super("WhatsApp da loja não configurado");
    }
}
