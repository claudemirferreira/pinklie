package br.com.pinklie.api;

import br.com.pinklie.application.dto.AddCartItemRequest;
import br.com.pinklie.application.dto.CartResponse;
import br.com.pinklie.application.dto.UpdateCartItemRequest;
import br.com.pinklie.application.usecase.AddCartItemUseCase;
import br.com.pinklie.application.usecase.GetCartUseCase;
import br.com.pinklie.application.usecase.RemoveCartItemUseCase;
import br.com.pinklie.application.usecase.UpdateCartItemUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final GetCartUseCase getCartUseCase;
    private final AddCartItemUseCase addCartItemUseCase;
    private final UpdateCartItemUseCase updateCartItemUseCase;
    private final RemoveCartItemUseCase removeCartItemUseCase;

    public CartController(
            GetCartUseCase getCartUseCase,
            AddCartItemUseCase addCartItemUseCase,
            UpdateCartItemUseCase updateCartItemUseCase,
            RemoveCartItemUseCase removeCartItemUseCase
    ) {
        this.getCartUseCase = getCartUseCase;
        this.addCartItemUseCase = addCartItemUseCase;
        this.updateCartItemUseCase = updateCartItemUseCase;
        this.removeCartItemUseCase = removeCartItemUseCase;
    }

    @GetMapping
    public ResponseEntity<CartResponse> getCart(
            @RequestHeader(value = "X-Cart-Token", required = false) String cartToken
    ) {
        String token = resolveToken(cartToken);
        return ResponseEntity.ok()
                .header("X-Cart-Token", token)
                .body(getCartUseCase.execute(token));
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(
            @RequestHeader(value = "X-Cart-Token", required = false) String cartToken,
            @Valid @RequestBody AddCartItemRequest request
    ) {
        String token = resolveToken(cartToken);
        return ResponseEntity.ok()
                .header("X-Cart-Token", token)
                .body(addCartItemUseCase.execute(token, request.variantId(), request.quantity()));
    }

    @PatchMapping("/items/{itemId}")
    public CartResponse updateItem(
            @RequestHeader("X-Cart-Token") String cartToken,
            @PathVariable UUID itemId,
            @Valid @RequestBody UpdateCartItemRequest request
    ) {
        return updateCartItemUseCase.execute(cartToken, itemId, request.quantity());
    }

    @DeleteMapping("/items/{itemId}")
    public CartResponse removeItem(
            @RequestHeader("X-Cart-Token") String cartToken,
            @PathVariable UUID itemId
    ) {
        return removeCartItemUseCase.execute(cartToken, itemId);
    }

    private String resolveToken(String cartToken) {
        return cartToken == null || cartToken.isBlank() ? UUID.randomUUID().toString() : cartToken.trim();
    }
}
