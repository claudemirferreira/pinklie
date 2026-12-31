package br.com.pinklie.application.exception;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(int stock) {
        super("Estoque insuficiente. Disponível: " + stock);
    }
}
