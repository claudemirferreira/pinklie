package br.com.pinklie.application.exception;

import java.math.BigDecimal;

public class MinOrderNotReachedException extends RuntimeException {

    private final BigDecimal missingToMinOrder;

    public MinOrderNotReachedException(BigDecimal missingToMinOrder) {
        super("Pedido abaixo do mínimo");
        this.missingToMinOrder = missingToMinOrder;
    }

    public BigDecimal missingToMinOrder() {
        return missingToMinOrder;
    }
}
