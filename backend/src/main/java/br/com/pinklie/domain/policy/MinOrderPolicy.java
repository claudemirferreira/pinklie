package br.com.pinklie.domain.policy;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class MinOrderPolicy {

    public Result evaluate(BigDecimal productSubtotal, int minOrderCents) {
        BigDecimal subtotal = productSubtotal == null ? BigDecimal.ZERO : productSubtotal;
        BigDecimal minOrder = BigDecimal.valueOf(minOrderCents).movePointLeft(2).setScale(2, RoundingMode.HALF_UP);
        BigDecimal missing = minOrder.subtract(subtotal).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        return new Result(subtotal.setScale(2, RoundingMode.HALF_UP), minOrder, missing, missing.signum() == 0);
    }

    public record Result(
            BigDecimal subtotal,
            BigDecimal minOrder,
            BigDecimal missingToMinOrder,
            boolean minOrderReached
    ) {
    }
}
