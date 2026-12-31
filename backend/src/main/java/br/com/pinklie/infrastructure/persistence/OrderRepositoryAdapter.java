package br.com.pinklie.infrastructure.persistence;

import br.com.pinklie.application.exception.InsufficientStockException;
import br.com.pinklie.application.exception.InvalidOrderException;
import br.com.pinklie.application.exception.OrderNotFoundException;
import br.com.pinklie.domain.model.Address;
import br.com.pinklie.domain.model.AdminOrder;
import br.com.pinklie.domain.model.Cart;
import br.com.pinklie.domain.model.CartItem;
import br.com.pinklie.domain.model.PlacedOrder;
import br.com.pinklie.domain.model.StoreOrder;
import br.com.pinklie.domain.model.WhatsAppOrderDraft;
import br.com.pinklie.domain.repository.CartRepository;
import br.com.pinklie.domain.repository.OrderRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class OrderRepositoryAdapter implements OrderRepository {

    private final SpringDataOrderRepository orderRepository;
    private final SpringDataVariantRepository variantRepository;
    private final CartRepository cartRepository;
    private final EntityManager entityManager;

    public OrderRepositoryAdapter(
            SpringDataOrderRepository orderRepository,
            SpringDataVariantRepository variantRepository,
            CartRepository cartRepository,
            EntityManager entityManager
    ) {
        this.orderRepository = orderRepository;
        this.variantRepository = variantRepository;
        this.cartRepository = cartRepository;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public PlacedOrder placeSiteOrder(Cart cart, Address address, int shippingCents, int deadlineDays) {
        reserveStock(cart);
        int subtotalCents = cart.subtotal().movePointRight(2).intValueExact();
        OrderEntity order = new OrderEntity();
        order.setId(UUID.randomUUID());
        order.setOrderNumber(nextOrderNumber());
        order.setUserId(address.userId());
        order.setStatus("AWAITING_PAYMENT");
        order.setChannel("SITE");
        order.setSubtotalCents(subtotalCents);
        order.setShippingCents(shippingCents);
        order.setTotalCents(subtotalCents + shippingCents);
        order.setDeadlineDays(deadlineDays);
        order.setCep(address.cep());
        order.setStreet(address.street());
        order.setNumber(address.number());
        order.setNeighborhood(address.neighborhood());
        order.setCity(address.city());
        order.setState(address.state());
        order.setCreatedAt(OffsetDateTime.now());
        order.setAwaitingPaymentAt(order.getCreatedAt());
        addItems(order, cart);
        orderRepository.save(order);
        cartRepository.clearItems(cart.id());
        return new PlacedOrder(
                order.getId(),
                order.getOrderNumber(),
                order.getStatus(),
                BigDecimal.valueOf(order.getSubtotalCents(), 2),
                BigDecimal.valueOf(order.getShippingCents(), 2),
                BigDecimal.valueOf(order.getTotalCents(), 2)
        );
    }

    @Override
    @Transactional
    public AdminOrder placeWhatsAppOrder(Cart cart, WhatsAppOrderDraft draft, int deadlineDays) {
        reserveStock(cart);
        int subtotalCents = cart.subtotal().movePointRight(2).intValueExact();
        OrderEntity order = new OrderEntity();
        order.setId(UUID.randomUUID());
        order.setOrderNumber(nextOrderNumber());
        order.setUserId(draft.userId());
        order.setStatus("WHATSAPP_PENDING");
        order.setChannel("WHATSAPP");
        order.setSubtotalCents(subtotalCents);
        order.setShippingCents(0);
        order.setTotalCents(subtotalCents);
        order.setDeadlineDays(deadlineDays);
        order.setCep(draft.cep());
        order.setStreet(draft.street());
        order.setNumber(draft.number());
        order.setNeighborhood(draft.neighborhood());
        order.setCity(draft.city());
        order.setState(draft.state());
        order.setCustomerName(draft.customerName());
        order.setCustomerWhatsapp(draft.customerWhatsapp());
        order.setCreatedAt(OffsetDateTime.now());
        addItems(order, cart);
        orderRepository.save(order);
        cartRepository.clearItems(cart.id());
        return toAdminOrder(order);
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.Optional<StoreOrder> findByOrderNumber(String orderNumber) {
        return orderRepository.findDetailedByOrderNumber(orderNumber).map(this::toStoreOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.Optional<StoreOrder> findByOrderNumberAndUserId(String orderNumber, UUID userId) {
        return orderRepository.findDetailedByOrderNumberAndUserId(orderNumber, userId).map(this::toStoreOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.Optional<AdminOrder> findAdminById(UUID id) {
        return orderRepository.findDetailedById(id).map(this::toAdminOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminOrder> findCustomerOrders(UUID userId) {
        return orderRepository.findDetailedByUserId(userId).stream().map(this::toAdminOrder).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.Optional<AdminOrder> findCustomerOrder(String orderNumber, UUID userId) {
        return orderRepository.findDetailedByOrderNumberAndUserId(orderNumber, userId).map(this::toAdminOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminOrder> findAdminOrders(String status, String channel) {
        String normalizedStatus = blankToNull(status);
        String normalizedChannel = blankToNull(channel);
        var orders = normalizedStatus != null && normalizedChannel != null
                ? orderRepository.findDetailedByStatusAndChannel(normalizedStatus, normalizedChannel)
                : normalizedStatus != null
                ? orderRepository.findDetailedByStatusOrdered(normalizedStatus)
                : normalizedChannel != null
                ? orderRepository.findDetailedByChannel(normalizedChannel)
                : orderRepository.findAllDetailed();
        return orders.stream().map(this::toAdminOrder).toList();
    }

    @Override
    @Transactional
    public AdminOrder updateWhatsAppOrder(UUID id, Integer shippingCents, String paymentMethod, List<ItemQuantity> items) {
        OrderEntity order = pendingWhatsApp(id);
        if (items != null) {
            Map<UUID, OrderItemEntity> current = order.getItems().stream()
                    .collect(Collectors.toMap(OrderItemEntity::getId, Function.identity()));
            for (ItemQuantity change : items) {
                OrderItemEntity item = current.get(change.itemId());
                if (item == null) {
                    throw new InvalidOrderException("Item do pedido não encontrado");
                }
                if (change.quantity() < 0) {
                    throw new InvalidOrderException("Quantidade inválida");
                }
                adjustReservedStock(item, change.quantity());
                if (change.quantity() == 0) {
                    order.getItems().remove(item);
                } else {
                    item.setQuantity(change.quantity());
                }
            }
            if (order.getItems().isEmpty()) {
                throw new InvalidOrderException("Pedido precisa ter ao menos um item");
            }
            recalculate(order);
        }
        if (shippingCents != null) {
            if (shippingCents < 0) {
                throw new InvalidOrderException("Frete inválido");
            }
            order.setShippingCents(shippingCents);
            order.setTotalCents(order.getSubtotalCents() + shippingCents);
        }
        if (paymentMethod != null && !paymentMethod.isBlank()) {
            order.setPaymentMethod(paymentMethod.trim().toUpperCase());
        }
        orderRepository.save(order);
        return toAdminOrder(order);
    }

    @Override
    @Transactional
    public AdminOrder confirmWhatsAppOrder(UUID id, boolean paymentAlreadyReceived, Integer shippingCents) {
        OrderEntity order = pendingWhatsApp(id);
        if (shippingCents != null) {
            if (shippingCents < 0) {
                throw new InvalidOrderException("Frete inválido");
            }
            order.setShippingCents(shippingCents);
            order.setTotalCents(order.getSubtotalCents() + shippingCents);
        }
        if (paymentAlreadyReceived) {
            order.setStatus("PAID");
        } else {
            if (order.getUserId() == null) {
                throw new InvalidOrderException("Pedido sem conta só pode ser confirmado com pagamento já recebido");
            }
            order.setStatus("AWAITING_PAYMENT");
            order.setAwaitingPaymentAt(OffsetDateTime.now());
        }
        orderRepository.save(order);
        return toAdminOrder(order);
    }

    @Override
    @Transactional
    public boolean cancelWhatsAppOrder(UUID id) {
        OrderEntity order = orderRepository.findDetailedById(id).orElseThrow(OrderNotFoundException::new);
        if (!"WHATSAPP_PENDING".equals(order.getStatus())) {
            return false;
        }
        restoreStock(order);
        order.setStatus("CANCELLED");
        orderRepository.save(order);
        return true;
    }

    @Override
    @Transactional
    public void markPaid(UUID orderId) {
        OrderEntity order = orderRepository.findById(orderId).orElseThrow();
        if ("PAID".equals(order.getStatus())) {
            return;
        }
        order.setStatus("PAID");
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public boolean cancelAndRestoreStock(UUID orderId) {
        OrderEntity order = orderRepository.findDetailedById(orderId).orElseThrow();
        if (!"AWAITING_PAYMENT".equals(order.getStatus())) {
            return false;
        }
        restoreStock(order);
        order.setStatus("CANCELLED");
        orderRepository.save(order);
        return true;
    }

    @Override
    @Transactional
    public AdminOrder changeStatus(UUID id, String status, boolean restoreStock) {
        OrderEntity order = orderRepository.findDetailedById(id).orElseThrow(OrderNotFoundException::new);
        if (restoreStock) {
            restoreStock(order);
        }
        if ("AWAITING_PAYMENT".equals(status) && order.getAwaitingPaymentAt() == null) {
            order.setAwaitingPaymentAt(OffsetDateTime.now());
        }
        order.setStatus(status);
        orderRepository.save(order);
        return toAdminOrder(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StoreOrder> findAwaitingPayment() {
        return orderRepository.findDetailedByStatus("AWAITING_PAYMENT").stream().map(this::toStoreOrder).toList();
    }

    private void reserveStock(Cart cart) {
        for (CartItem item : cart.items()) {
            ProductVariantEntity variant = variantRepository.findById(item.variantId())
                    .orElseThrow(() -> new InsufficientStockException(0));
            if (item.quantity() > variant.getStock()) {
                throw new InsufficientStockException(variant.getStock());
            }
            variant.setStock(variant.getStock() - item.quantity());
        }
    }

    private void addItems(OrderEntity order, Cart cart) {
        for (CartItem item : cart.items()) {
            order.getItems().add(OrderItemEntity.create(
                    order,
                    item.variantId(),
                    item.productName(),
                    item.color(),
                    item.size(),
                    item.quantity(),
                    item.unitPrice()
            ));
        }
    }

    private OrderEntity pendingWhatsApp(UUID id) {
        OrderEntity order = orderRepository.findDetailedById(id).orElseThrow(OrderNotFoundException::new);
        if (!"WHATSAPP_PENDING".equals(order.getStatus())) {
            throw new InvalidOrderException("Pedido não está pendente de confirmação");
        }
        return order;
    }

    private void adjustReservedStock(OrderItemEntity item, int newQuantity) {
        ProductVariantEntity variant = variantRepository.findById(item.getVariantId()).orElseThrow();
        int delta = newQuantity - item.getQuantity();
        if (delta > 0 && delta > variant.getStock()) {
            throw new InsufficientStockException(variant.getStock());
        }
        variant.setStock(variant.getStock() - delta);
    }

    private void restoreStock(OrderEntity order) {
        for (OrderItemEntity item : order.getItems()) {
            ProductVariantEntity variant = variantRepository.findById(item.getVariantId()).orElseThrow();
            variant.setStock(variant.getStock() + item.getQuantity());
        }
    }

    private void recalculate(OrderEntity order) {
        int subtotal = 0;
        for (OrderItemEntity item : order.getItems()) {
            subtotal += item.getUnitPrice().movePointRight(2).intValueExact() * item.getQuantity();
        }
        order.setSubtotalCents(subtotal);
        order.setTotalCents(subtotal + order.getShippingCents());
    }

    private StoreOrder toStoreOrder(OrderEntity order) {
        return new StoreOrder(
                order.getId(),
                order.getOrderNumber(),
                order.getUserId(),
                order.getStatus(),
                BigDecimal.valueOf(order.getTotalCents(), 2),
                order.getCreatedAt(),
                order.getCep(),
                order.getStreet(),
                order.getNumber(),
                order.getNeighborhood(),
                order.getCity(),
                order.getState(),
                order.getAwaitingPaymentAt(),
                order.getItems().stream()
                        .map(item -> new StoreOrder.OrderLine(item.getVariantId(), item.getQuantity()))
                        .toList()
        );
    }

    private AdminOrder toAdminOrder(OrderEntity order) {
        List<AdminOrder.Item> items = new ArrayList<>();
        for (OrderItemEntity item : order.getItems()) {
            int stock = variantRepository.findById(item.getVariantId()).map(ProductVariantEntity::getStock).orElse(0);
            items.add(new AdminOrder.Item(
                    item.getId(),
                    item.getVariantId(),
                    item.getProductName(),
                    item.getColor(),
                    item.getSize(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    stock
            ));
        }
        return new AdminOrder(
                order.getId(),
                order.getOrderNumber(),
                order.getUserId(),
                order.getStatus(),
                order.getChannel(),
                order.getCustomerName(),
                order.getCustomerWhatsapp(),
                BigDecimal.valueOf(order.getSubtotalCents(), 2),
                BigDecimal.valueOf(order.getShippingCents(), 2),
                BigDecimal.valueOf(order.getTotalCents(), 2),
                order.getPaymentMethod(),
                order.getCep(),
                order.getStreet(),
                order.getNumber(),
                order.getNeighborhood(),
                order.getCity(),
                order.getState(),
                order.getCreatedAt(),
                items
        );
    }

    private String nextOrderNumber() {
        Number sequence = (Number) entityManager
                .createNativeQuery("SELECT nextval('order_number_seq')")
                .getSingleResult();
        int year = OffsetDateTime.now(ZoneId.of("America/Manaus")).getYear();
        return "PK-%d-%04d".formatted(year, sequence.longValue());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
