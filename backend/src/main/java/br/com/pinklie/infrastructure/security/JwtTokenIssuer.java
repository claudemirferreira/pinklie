package br.com.pinklie.infrastructure.security;

import br.com.pinklie.domain.model.Customer;
import br.com.pinklie.domain.security.TokenIssuer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Component
public class JwtTokenIssuer implements TokenIssuer {

    private final byte[] secret;

    public JwtTokenIssuer(@Value("${pinklie.jwt.secret}") String secret) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public String issue(Customer customer) {
        String header = encode("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
        long exp = Instant.now().plusSeconds(60L * 60L * 24L * 7L).getEpochSecond();
        String payload = encode("{\"sub\":\"" + customer.id() + "\",\"role\":\"" + customer.role()
                + "\",\"email\":\"" + customer.email() + "\",\"exp\":" + exp + "}");
        String unsigned = header + "." + payload;
        return unsigned + "." + sign(unsigned);
    }

    public JwtPrincipal parse(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Token inválido");
        }
        String unsigned = parts[0] + "." + parts[1];
        if (!sign(unsigned).equals(parts[2])) {
            throw new IllegalArgumentException("Token inválido");
        }
        String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        String subject = extract(payload, "sub");
        String role = extract(payload, "role");
        long exp = Long.parseLong(extractNumber(payload, "exp"));
        if (Instant.now().getEpochSecond() > exp) {
            throw new IllegalArgumentException("Token expirado");
        }
        return new JwtPrincipal(UUID.fromString(subject), role);
    }

    private String sign(String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException("Não foi possível assinar o token", exception);
        }
    }

    private String encode(String value) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private String extract(String payload, String field) {
        String marker = "\"" + field + "\":\"";
        int start = payload.indexOf(marker);
        if (start < 0) {
            throw new IllegalArgumentException("Token inválido");
        }
        int from = start + marker.length();
        int end = payload.indexOf('"', from);
        return payload.substring(from, end);
    }

    private String extractNumber(String payload, String field) {
        String marker = "\"" + field + "\":";
        int start = payload.indexOf(marker);
        if (start < 0) {
            throw new IllegalArgumentException("Token inválido");
        }
        int from = start + marker.length();
        int end = from;
        while (end < payload.length() && Character.isDigit(payload.charAt(end))) {
            end++;
        }
        return payload.substring(from, end);
    }

    public record JwtPrincipal(UUID userId, String role) {
    }
}
