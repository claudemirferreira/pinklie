package br.com.pinklie.domain.repository;

import br.com.pinklie.domain.model.Address;
import br.com.pinklie.domain.model.AdminOrder;
import br.com.pinklie.domain.model.Cart;
import br.com.pinklie.domain.model.PlacedOrder;
import br.com.pinklie.domain.model.StoreOrder;
import br.com.pinklie.domain.model.WhatsAppOrderDraft;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {

    PlacedOrder placeSiteOrder(Cart cart, Address address, int shippingCents, int deadlineDays);

    AdminOrder placeWhatsAppOrder(Cart cart, WhatsAppOrderDraft draft, int deadlineDays);

    Optional<StoreOrder> findByOrderNumber(String orderNumber);

    Optional<StoreOrder> findByOrderNumberAndUserId(String orderNumber, UUID userId);

    Optional<AdminOrder> findAdminById(UUID id);

    List<AdminOrder> findAdminOrders(String status, String channel);

    List<AdminOrder> findCustomerOrders(UUID userId);

    Optional<AdminOrder> findCustomerOrder(String orderNumber, UUID userId);

    AdminOrder updateWhatsAppOrder(UUID id, Integer shippingCents, String paymentMethod, List<ItemQuantity> items);

    AdminOrder confirmWhatsAppOrder(UUID id, boolean paymentAlreadyReceived, Integer shippingCents);

    boolean cancelWhatsAppOrder(UUID id);

    void markPaid(UUID orderId);

    boolean cancelAndRestoreStock(UUID orderId);

    AdminOrder changeStatus(UUID id, String status, boolean restoreStock);

    List<StoreOrder> findAwaitingPayment();

    record ItemQuantity(UUID itemId, int quantity) {
    }
}
