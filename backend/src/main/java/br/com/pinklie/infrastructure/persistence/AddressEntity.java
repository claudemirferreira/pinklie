package br.com.pinklie.infrastructure.persistence;

import br.com.pinklie.domain.model.Address;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "addresses")
public class AddressEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private String cep;

    @Column(nullable = false)
    private String street;

    @Column(nullable = false)
    private String number;

    @Column(nullable = false)
    private String neighborhood;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String state;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public static AddressEntity fromDomain(Address address) {
        AddressEntity entity = new AddressEntity();
        entity.id = address.id();
        entity.userId = address.userId();
        entity.cep = address.cep();
        entity.street = address.street();
        entity.number = address.number();
        entity.neighborhood = address.neighborhood();
        entity.city = address.city();
        entity.state = address.state();
        entity.createdAt = OffsetDateTime.now();
        return entity;
    }

    public Address toDomain() {
        return new Address(id, userId, cep, street, number, neighborhood, city, state);
    }

    public UUID getUserId() {
        return userId;
    }
}
