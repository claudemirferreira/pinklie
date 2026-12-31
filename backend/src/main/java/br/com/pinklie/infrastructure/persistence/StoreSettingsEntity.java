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

    @Column(name = "pix_enabled", nullable = false)
    private boolean pixEnabled;

    @Column(name = "card_enabled", nullable = false)
    private boolean cardEnabled;

    @Column(name = "boleto_enabled", nullable = false)
    private boolean boletoEnabled;

    @Column(name = "pix_expires_minutes", nullable = false)
    private int pixExpiresMinutes;

    @Column(name = "boleto_due_days", nullable = false)
    private int boletoDueDays;

    public boolean isPixEnabled() {
        return pixEnabled;
    }

    public boolean isCardEnabled() {
        return cardEnabled;
    }

    public boolean isBoletoEnabled() {
        return boletoEnabled;
    }

    public int getPixExpiresMinutes() {
        return pixExpiresMinutes;
    }

    public int getBoletoDueDays() {
        return boletoDueDays;
    }

    @Column(name = "whatsapp_number", nullable = false)
    private String whatsappNumber;

    public String getWhatsappNumber() {
        return whatsappNumber;
    }

    public void setMinOrderCents(int minOrderCents) {
        this.minOrderCents = minOrderCents;
    }

    public void setManausShippingCents(int manausShippingCents) {
        this.manausShippingCents = manausShippingCents;
    }

    public void setManausDeadlineDays(int manausDeadlineDays) {
        this.manausDeadlineDays = manausDeadlineDays;
    }

    public void setPixEnabled(boolean pixEnabled) {
        this.pixEnabled = pixEnabled;
    }

    public void setCardEnabled(boolean cardEnabled) {
        this.cardEnabled = cardEnabled;
    }

    public void setBoletoEnabled(boolean boletoEnabled) {
        this.boletoEnabled = boletoEnabled;
    }

    public void setWhatsappNumber(String whatsappNumber) {
        this.whatsappNumber = whatsappNumber;
    }
}
