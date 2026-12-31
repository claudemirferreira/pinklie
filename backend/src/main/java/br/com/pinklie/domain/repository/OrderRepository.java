package br.com.pinklie.domain.repository;

import br.com.pinklie.domain.model.Address;
import br.com.pinklie.domain.model.Cart;
import br.com.pinklie.domain.model.PlacedOrder;
import br.com.pinklie.domain.model.StoreOrder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {

    PlacedOrder placeSiteOrder(Cart cart, Address address, int shippingCents, int deadlineDays);

    Optional<StoreOrder> findByOrderNumber(String orderNumber);

    Optional<StoreOrder> findByOrderNumberAndUserId(String orderNumber, UUID userId);

    void markPaid(UUID orderId);

    boolean cancelAndRestoreStock(UUID orderId);

    List<StoreOrder> findAwaitingPayment();
}
