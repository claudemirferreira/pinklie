package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.AuthResponse;
import br.com.pinklie.application.dto.AuthUserResponse;
import br.com.pinklie.application.dto.LoginRequest;
import br.com.pinklie.application.exception.InvalidCredentialsException;
import br.com.pinklie.domain.model.Customer;
import br.com.pinklie.domain.repository.CartRepository;
import br.com.pinklie.domain.repository.UserRepository;
import br.com.pinklie.domain.security.PasswordHasher;
import br.com.pinklie.domain.security.TokenIssuer;

public class LoginUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final TokenIssuer tokenIssuer;
    private final CartRepository cartRepository;

    public LoginUseCase(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            TokenIssuer tokenIssuer,
            CartRepository cartRepository
    ) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.tokenIssuer = tokenIssuer;
        this.cartRepository = cartRepository;
    }

    public AuthResponse execute(LoginRequest request, String anonymousCartToken) {
        Customer customer = userRepository.findByEmail(request.email().trim().toLowerCase())
                .filter(Customer::active)
                .orElseThrow(InvalidCredentialsException::new);
        if (!passwordHasher.matches(request.password(), customer.passwordHash())) {
            throw new InvalidCredentialsException();
        }
        if (anonymousCartToken != null && !anonymousCartToken.isBlank()) {
            cartRepository.mergeAnonymousIntoUser(anonymousCartToken, customer.id());
        }
        return new AuthResponse(
                tokenIssuer.issue(customer),
                new AuthUserResponse(customer.id(), customer.name(), customer.email(), customer.role())
        );
    }
}
