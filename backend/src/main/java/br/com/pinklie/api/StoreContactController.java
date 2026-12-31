package br.com.pinklie.api;

import br.com.pinklie.application.dto.StoreContactResponse;
import br.com.pinklie.application.usecase.GetStoreContactUseCase;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StoreContactController {

    private final GetStoreContactUseCase getStoreContactUseCase;

    public StoreContactController(GetStoreContactUseCase getStoreContactUseCase) {
        this.getStoreContactUseCase = getStoreContactUseCase;
    }

    @GetMapping("/api/store/contact")
    public StoreContactResponse contact() {
        return getStoreContactUseCase.execute();
    }
}
