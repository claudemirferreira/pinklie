package br.com.pinklie.domain.repository;

public interface StoreSettingsRepository {

    int minOrderCents();

    int manausShippingCents();

    int manausDeadlineDays();

    boolean pixEnabled();

    boolean cardEnabled();

    boolean boletoEnabled();

    int pixExpiresMinutes();

    int boletoDueDays();

    String whatsappNumber();
}
