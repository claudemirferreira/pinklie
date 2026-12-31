package br.com.pinklie.api;

import br.com.pinklie.application.dto.AuthResponse;
import br.com.pinklie.application.dto.LoginRequest;
import br.com.pinklie.application.dto.RegisterRequest;
import br.com.pinklie.application.usecase.LoginUseCase;
import br.com.pinklie.application.usecase.RegisterCustomerUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final RegisterCustomerUseCase registerCustomerUseCase;
    private final LoginUseCase loginUseCase;

    public AuthController(RegisterCustomerUseCase registerCustomerUseCase, LoginUseCase loginUseCase) {
        this.registerCustomerUseCase = registerCustomerUseCase;
        this.loginUseCase = loginUseCase;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(
            @Valid @RequestBody RegisterRequest request,
            @RequestHeader(value = "X-Cart-Token", required = false) String cartToken
    ) {
        return registerCustomerUseCase.execute(request, cartToken);
    }

    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest request,
            @RequestHeader(value = "X-Cart-Token", required = false) String cartToken
    ) {
        return loginUseCase.execute(request, cartToken);
    }
}
