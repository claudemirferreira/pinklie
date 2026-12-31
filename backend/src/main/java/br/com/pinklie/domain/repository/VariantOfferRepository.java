package br.com.pinklie.domain.repository;

import br.com.pinklie.domain.model.VariantOffer;

import java.util.Optional;
import java.util.UUID;

public interface VariantOfferRepository {

    Optional<VariantOffer> findByVariantId(UUID variantId);
}
