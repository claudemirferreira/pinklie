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

    public int getMinOrderCents() {
        return minOrderCents;
    }
}
