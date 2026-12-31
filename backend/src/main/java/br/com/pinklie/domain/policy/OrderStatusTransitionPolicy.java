package br.com.pinklie.domain.policy;

import java.util.Map;
import java.util.Set;

public class OrderStatusTransitionPolicy {

    private static final Map<String, Set<String>> ALLOWED = Map.of(
            "WHATSAPP_PENDING", Set.of("CANCELLED"),
            "AWAITING_PAYMENT", Set.of("PAID", "CANCELLED"),
            "PAID", Set.of("SEPARATING", "CANCELLED"),
            "SEPARATING", Set.of("OUT_FOR_DELIVERY", "CANCELLED"),
            "OUT_FOR_DELIVERY", Set.of("DELIVERED", "CANCELLED"),
            "DELIVERED", Set.of(),
            "CANCELLED", Set.of()
    );

    public boolean allowed(String current, String target) {
        return ALLOWED.getOrDefault(current, Set.of()).contains(target);
    }

    public boolean restoresStock(String current, String target) {
        return "CANCELLED".equals(target)
                && current != null
                && !"DELIVERED".equals(current)
                && !"CANCELLED".equals(current);
    }
}
