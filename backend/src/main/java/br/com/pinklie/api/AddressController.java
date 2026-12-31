package br.com.pinklie.api;

import br.com.pinklie.application.dto.AddressRequest;
import br.com.pinklie.application.dto.AddressResponse;
import br.com.pinklie.application.usecase.SaveAddressUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final SaveAddressUseCase saveAddressUseCase;

    public AddressController(SaveAddressUseCase saveAddressUseCase) {
        this.saveAddressUseCase = saveAddressUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AddressResponse create(@Valid @RequestBody AddressRequest request, Authentication authentication) {
        return saveAddressUseCase.execute((UUID) authentication.getPrincipal(), request);
    }
}
