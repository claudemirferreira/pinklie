package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.AddressRequest;
import br.com.pinklie.application.dto.AddressResponse;
import br.com.pinklie.domain.model.Address;
import br.com.pinklie.domain.model.ManausCep;
import br.com.pinklie.domain.repository.AddressRepository;

import java.util.UUID;

public class SaveAddressUseCase {

    private final ValidateManausAddressUseCase validateManausAddressUseCase;
    private final AddressRepository addressRepository;

    public SaveAddressUseCase(
            ValidateManausAddressUseCase validateManausAddressUseCase,
            AddressRepository addressRepository
    ) {
        this.validateManausAddressUseCase = validateManausAddressUseCase;
        this.addressRepository = addressRepository;
    }

    public AddressResponse execute(UUID userId, AddressRequest request) {
        ManausCep cep = validateManausAddressUseCase.execute(request.cep(), request.city(), request.state());
        Address saved = addressRepository.save(new Address(
                UUID.randomUUID(),
                userId,
                cep.value(),
                request.street().trim(),
                request.number().trim(),
                request.neighborhood().trim(),
                "Manaus",
                "AM"
        ));
        return new AddressResponse(
                saved.id(),
                saved.cep(),
                saved.street(),
                saved.number(),
                saved.neighborhood(),
                saved.city(),
                saved.state()
        );
    }
}
