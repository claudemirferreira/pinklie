package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.AuthResponse;
import br.com.pinklie.application.dto.AuthUserResponse;
import br.com.pinklie.application.dto.RegisterRequest;
import br.com.pinklie.application.exception.RegistrationRejectedException;
import br.com.pinklie.domain.model.Cnpj;
import br.com.pinklie.domain.model.Cpf;
import br.com.pinklie.domain.model.Customer;
import br.com.pinklie.domain.repository.CartRepository;
import br.com.pinklie.domain.repository.UserRepository;
import br.com.pinklie.domain.security.PasswordHasher;
import br.com.pinklie.domain.security.TokenIssuer;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class RegisterCustomerUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final TokenIssuer tokenIssuer;
    private final CartRepository cartRepository;

    public RegisterCustomerUseCase(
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

    public AuthResponse execute(RegisterRequest request, String anonymousCartToken) {
        Map<String, String> fields = new LinkedHashMap<>();
        String documentType = request.documentType() == null ? "" : request.documentType().trim().toUpperCase();
        String document = null;
        try {
            document = switch (documentType) {
                case "CPF" -> Cpf.parse(request.document()).value();
                case "CNPJ" -> Cnpj.parse(request.document()).value();
                default -> {
                    fields.put("documentType", "Tipo de documento inválido");
                    yield null;
                }
            };
        } catch (IllegalArgumentException exception) {
            fields.put("document", exception.getMessage());
        }
        String email = request.email().trim().toLowerCase();
        if (userRepository.findByEmail(email).isPresent()) {
            fields.put("email", "E-mail já cadastrado");
        }
        if (document != null && userRepository.findByDocument(document).isPresent()) {
            fields.put("document", "Documento já cadastrado");
        }
        if (!fields.isEmpty()) {
            throw new RegistrationRejectedException(fields);
        }
        Customer customer = userRepository.save(new Customer(
                UUID.randomUUID(),
                request.name().trim(),
                email,
                passwordHasher.hash(request.password()),
                request.whatsapp().replaceAll("\\D", ""),
                documentType,
                document,
                "CUSTOMER",
                true
        ));
        if (anonymousCartToken != null && !anonymousCartToken.isBlank()) {
            cartRepository.mergeAnonymousIntoUser(anonymousCartToken, customer.id());
        }
        return new AuthResponse(
                tokenIssuer.issue(customer),
                new AuthUserResponse(customer.id(), customer.name(), customer.email(), customer.role())
        );
    }
}
