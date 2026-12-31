package br.com.pinklie.infrastructure.persistence;

import br.com.pinklie.application.exception.InsufficientStockException;
import br.com.pinklie.domain.model.Address;
import br.com.pinklie.domain.model.Cart;
import br.com.pinklie.domain.model.CartItem;
import br.com.pinklie.domain.model.PlacedOrder;
import br.com.pinklie.domain.repository.CartRepository;
import br.com.pinklie.domain.repository.OrderRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.UUID;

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
        for (CartItem item : cart.items()) {
            ProductVariantEntity variant = variantRepository.findById(item.variantId())
                    .orElseThrow(() -> new InsufficientStockException(0));
            if (item.quantity() > variant.getStock()) {
                throw new InsufficientStockException(variant.getStock());
            }
            variant.setStock(variant.getStock() - item.quantity());
        }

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

    private String nextOrderNumber() {
        Number sequence = (Number) entityManager
                .createNativeQuery("SELECT nextval('order_number_seq')")
                .getSingleResult();
        int year = OffsetDateTime.now(ZoneId.of("America/Manaus")).getYear();
        return "PK-%d-%04d".formatted(year, sequence.longValue());
    }
}
