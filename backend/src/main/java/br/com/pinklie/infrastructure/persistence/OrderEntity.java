package br.com.pinklie.infrastructure.persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class OrderEntity {

    @Id
    private UUID id;

    @Column(name = "order_number", nullable = false, unique = true)
    private String orderNumber;

    @Column(name = "user_id")
    private UUID userId;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private String channel;

    @Column(name = "subtotal_cents", nullable = false)
    private int subtotalCents;

    @Column(name = "shipping_cents", nullable = false)
    private int shippingCents;

    @Column(name = "total_cents", nullable = false)
    private int totalCents;

    @Column(name = "deadline_days", nullable = false)
    private int deadlineDays;

    private String cep;

    private String street;

    private String number;

    private String neighborhood;

    private String city;

    private String state;

    @Column(name = "customer_name")
    private String customerName;

    @Column(name = "customer_whatsapp")
    private String customerWhatsapp;

    @Column(name = "payment_method")
    private String paymentMethod;

    @Column(name = "awaiting_payment_at")
    private OffsetDateTime awaitingPaymentAt;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<OrderItemEntity> items = new LinkedHashSet<>();

    public UUID getId() {
        return id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public String getStatus() {
        return status;
    }

    public String getChannel() {
        return channel;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerWhatsapp() {
        return customerWhatsapp;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public OffsetDateTime getAwaitingPaymentAt() {
        return awaitingPaymentAt;
    }

    public UUID getUserId() {
        return userId;
    }

    public int getTotalCents() {
        return totalCents;
    }

    public java.time.OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public String getCep() {
        return cep;
    }

    public String getStreet() {
        return street;
    }

    public String getNumber() {
        return number;
    }

    public String getNeighborhood() {
        return neighborhood;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public int getSubtotalCents() {
        return subtotalCents;
    }

    public int getShippingCents() {
        return shippingCents;
    }

    public Set<OrderItemEntity> getItems() {
        return items;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public void setSubtotalCents(int subtotalCents) {
        this.subtotalCents = subtotalCents;
    }

    public void setShippingCents(int shippingCents) {
        this.shippingCents = shippingCents;
    }

    public void setTotalCents(int totalCents) {
        this.totalCents = totalCents;
    }

    public void setDeadlineDays(int deadlineDays) {
        this.deadlineDays = deadlineDays;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public void setNeighborhood(String neighborhood) {
        this.neighborhood = neighborhood;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setState(String state) {
        this.state = state;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public void setCustomerWhatsapp(String customerWhatsapp) {
        this.customerWhatsapp = customerWhatsapp;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public void setAwaitingPaymentAt(OffsetDateTime awaitingPaymentAt) {
        this.awaitingPaymentAt = awaitingPaymentAt;
    }
}
