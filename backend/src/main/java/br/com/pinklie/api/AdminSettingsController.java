package br.com.pinklie.api;

import br.com.pinklie.application.dto.StoreSettingsRequest;
import br.com.pinklie.application.dto.StoreSettingsResponse;
import br.com.pinklie.application.usecase.GetStoreSettingsUseCase;
import br.com.pinklie.application.usecase.UpdateStoreSettingsUseCase;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/settings")
public class AdminSettingsController {

    private final GetStoreSettingsUseCase getStoreSettingsUseCase;
    private final UpdateStoreSettingsUseCase updateStoreSettingsUseCase;

    public AdminSettingsController(
            GetStoreSettingsUseCase getStoreSettingsUseCase,
            UpdateStoreSettingsUseCase updateStoreSettingsUseCase
    ) {
        this.getStoreSettingsUseCase = getStoreSettingsUseCase;
        this.updateStoreSettingsUseCase = updateStoreSettingsUseCase;
    }

    @GetMapping
    public StoreSettingsResponse get() {
        return getStoreSettingsUseCase.execute();
    }

    @PutMapping
    public StoreSettingsResponse update(@RequestBody StoreSettingsRequest request) {
        return updateStoreSettingsUseCase.execute(request);
    }
}
