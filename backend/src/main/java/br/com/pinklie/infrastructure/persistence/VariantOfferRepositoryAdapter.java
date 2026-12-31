package br.com.pinklie.infrastructure.persistence;

import br.com.pinklie.domain.model.VariantOffer;
import br.com.pinklie.domain.repository.VariantOfferRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
public class VariantOfferRepositoryAdapter implements VariantOfferRepository {

    private final SpringDataVariantRepository variantRepository;

    public VariantOfferRepositoryAdapter(SpringDataVariantRepository variantRepository) {
        this.variantRepository = variantRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<VariantOffer> findByVariantId(UUID variantId) {
        return variantRepository.findDetailedById(variantId).map(variant -> new VariantOffer(
                variant.getId(),
                variant.getProduct().getId(),
                variant.getProduct().getName(),
                variant.getProduct().getSlug(),
                variant.getColor(),
                variant.getSize(),
                variant.getStock(),
                variant.getProduct().getWholesalePrice(),
                variant.getProduct().isActive()
        ));
    }
}
