package br.com.pinklie.domain.repository;

import br.com.pinklie.domain.model.Address;
import br.com.pinklie.domain.model.Cart;
import br.com.pinklie.domain.model.PlacedOrder;

public interface OrderRepository {

    PlacedOrder placeSiteOrder(Cart cart, Address address, int shippingCents, int deadlineDays);
}
