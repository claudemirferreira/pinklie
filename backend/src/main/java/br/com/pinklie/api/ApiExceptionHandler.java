package br.com.pinklie.api;

import br.com.pinklie.application.exception.AddressNotFoundException;
import br.com.pinklie.application.exception.CartItemNotFoundException;
import br.com.pinklie.application.exception.DeliveryOnlyManausException;
import br.com.pinklie.application.exception.EmptyCartException;
import br.com.pinklie.application.exception.IncompleteCepException;
import br.com.pinklie.application.exception.InsufficientStockException;
import br.com.pinklie.application.exception.InvalidCredentialsException;
import br.com.pinklie.application.exception.InvalidPaymentException;
import br.com.pinklie.application.exception.InvalidOrderException;
import br.com.pinklie.application.exception.InvalidWebhookException;
import br.com.pinklie.application.exception.OrderNotFoundException;
import br.com.pinklie.application.exception.PaymentGatewayException;
import br.com.pinklie.application.exception.PaymentMethodDisabledException;
import br.com.pinklie.application.exception.MinOrderNotReachedException;
import br.com.pinklie.application.exception.RegistrationRejectedException;
import br.com.pinklie.application.exception.VariantUnavailableException;
import br.com.pinklie.application.exception.CustomerNotFoundException;
import br.com.pinklie.application.exception.DuplicateProductException;
import br.com.pinklie.application.exception.InvalidImageException;
import br.com.pinklie.application.exception.InvalidProductException;
import br.com.pinklie.application.exception.InvalidSettingsException;
import br.com.pinklie.application.exception.PaymentMethodsRequiredException;
import br.com.pinklie.application.exception.ProductNotFoundException;
import br.com.pinklie.application.exception.WhatsAppNotConfiguredException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(InsufficientStockException.class)
    ResponseEntity<Map<String, Object>> stock(InsufficientStockException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler({CartItemNotFoundException.class, VariantUnavailableException.class, AddressNotFoundException.class, OrderNotFoundException.class, ProductNotFoundException.class, CustomerNotFoundException.class})
    ResponseEntity<Map<String, Object>> notFound(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(DuplicateProductException.class)
    ResponseEntity<Map<String, Object>> duplicate(DuplicateProductException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(DeliveryOnlyManausException.class)
    ResponseEntity<Map<String, Object>> delivery(DeliveryOnlyManausException exception) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(Map.of(
                "code", "DELIVERY_ONLY_MANAUS",
                "message", exception.getMessage()
        ));
    }

    @ExceptionHandler({IncompleteCepException.class, EmptyCartException.class, InvalidPaymentException.class, InvalidWebhookException.class, InvalidOrderException.class, InvalidProductException.class, InvalidSettingsException.class, InvalidImageException.class})
    ResponseEntity<Map<String, Object>> badRequest(RuntimeException exception) {
        return ResponseEntity.badRequest().body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(WhatsAppNotConfiguredException.class)
    ResponseEntity<Map<String, Object>> whatsapp(WhatsAppNotConfiguredException exception) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler({PaymentMethodDisabledException.class, PaymentMethodsRequiredException.class})
    ResponseEntity<Map<String, Object>> disabled(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(PaymentGatewayException.class)
    ResponseEntity<Map<String, Object>> gateway(PaymentGatewayException exception) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(MinOrderNotReachedException.class)
    ResponseEntity<Map<String, Object>> minOrder(MinOrderNotReachedException exception) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(Map.of(
                "message", exception.getMessage(),
                "missingToMinOrder", exception.missingToMinOrder()
        ));
    }

    @ExceptionHandler(RegistrationRejectedException.class)
    ResponseEntity<Map<String, Object>> registration(RegistrationRejectedException exception) {
        return ResponseEntity.badRequest().body(Map.of(
                "message", exception.getMessage(),
                "fields", exception.fields()
        ));
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    ResponseEntity<Map<String, Object>> credentials(InvalidCredentialsException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String, Object>> validation(MethodArgumentNotValidException exception) {
        return ResponseEntity.badRequest().body(Map.of("message", "Dados inválidos"));
    }
}
