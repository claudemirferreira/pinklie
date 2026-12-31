package br.com.pinklie.api;

import br.com.pinklie.application.dto.StoreRulesResponse;
import br.com.pinklie.application.usecase.GetStoreRulesUseCase;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StoreRulesController {

    private final GetStoreRulesUseCase getStoreRulesUseCase;

    public StoreRulesController(GetStoreRulesUseCase getStoreRulesUseCase) {
        this.getStoreRulesUseCase = getStoreRulesUseCase;
    }

    @GetMapping("/api/store/rules")
    public StoreRulesResponse rules() {
        return getStoreRulesUseCase.execute();
    }
}
