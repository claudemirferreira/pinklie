package br.com.pinklie.application.exception;

public class CartItemNotFoundException extends RuntimeException {

    public CartItemNotFoundException() {
        super("Item da sacola não encontrado");
    }
}
