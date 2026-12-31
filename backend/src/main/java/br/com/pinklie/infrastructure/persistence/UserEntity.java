package br.com.pinklie.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String whatsapp;

    @Column(name = "document_type", nullable = false)
    private String documentType;

    @Column(nullable = false, unique = true)
    private String document;

    @Column(nullable = false)
    private String role;

    @Column(nullable = false)
    private boolean active;

    public static UserEntity fromDomain(br.com.pinklie.domain.model.Customer customer) {
        UserEntity entity = new UserEntity();
        entity.id = customer.id();
        entity.name = customer.name();
        entity.email = customer.email();
        entity.passwordHash = customer.passwordHash();
        entity.whatsapp = customer.whatsapp();
        entity.documentType = customer.documentType();
        entity.document = customer.document();
        entity.role = customer.role();
        entity.active = customer.active();
        return entity;
    }

    public br.com.pinklie.domain.model.Customer toDomain() {
        return new br.com.pinklie.domain.model.Customer(
                id, name, email, passwordHash, whatsapp, documentType, document, role, active
        );
    }
}
