package br.com.pinklie.domain.repository;

import br.com.pinklie.domain.model.StoreSettings;

public interface StoreSettingsRepository {

    StoreSettings get();

    void save(StoreSettings settings);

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
