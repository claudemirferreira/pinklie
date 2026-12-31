package br.com.pinklie.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "store_settings")
public class StoreSettingsEntity {

    @Id
    private UUID id;

    @Column(name = "min_order_cents", nullable = false)
    private int minOrderCents;

    @Column(name = "manaus_shipping_cents", nullable = false)
    private int manausShippingCents;

    @Column(name = "manaus_deadline_days", nullable = false)
    private int manausDeadlineDays;

    public int getMinOrderCents() {
        return minOrderCents;
    }

    public int getManausShippingCents() {
        return manausShippingCents;
    }

    public int getManausDeadlineDays() {
        return manausDeadlineDays;
    }
}
