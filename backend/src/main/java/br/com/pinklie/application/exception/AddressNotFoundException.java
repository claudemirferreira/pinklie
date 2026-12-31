package br.com.pinklie.application.exception;

public class AddressNotFoundException extends RuntimeException {

    public AddressNotFoundException() {
        super("Endereço não encontrado");
    }
}
