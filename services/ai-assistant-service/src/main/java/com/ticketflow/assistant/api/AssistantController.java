package com.ticketflow.assistant.api;

import com.ticketflow.assistant.security.RateLimiter;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;
import java.util.Map;

@RestController
@RequestMapping("/api/assistant")
public class AssistantController {

    private static final Logger log = LoggerFactory.getLogger(AssistantController.class);

    private final AssistantService service;
    private final RateLimiter limiter;
    private final int maxLength;

    public AssistantController(
            AssistantService service,
            RateLimiter limiter,
            @Value("${ticketflow.assistant.max-message-length:500}") int maxLength) {
        this.service = service;
        this.limiter = limiter;
        this.maxLength = maxLength;
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ChatRequest request) {

        String subject = jwt.getSubject();
        if (!limiter.tryAcquire(subject)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Trop de requêtes. Réessayez dans une minute.");
        }

        String trimmed = request.message().trim();
        if (trimmed.length() > maxLength) {
            trimmed = trimmed.substring(0, maxLength);
        }

        String role = resolvePrimaryRole(jwt);
        try {
            String answer = service.reply(subject, role, jwt.getTokenValue(), trimmed);
            return ResponseEntity.ok(new ChatResponse(answer));
        } catch (RestClientException ex) {
            log.warn("assistant.downstream_error subject={} error={}", subject, ex.getMessage());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Service temporairement indisponible. Réessayez dans un instant.");
        }
    }

    @PostMapping("/recommendations")
    public ResponseEntity<Recommendations> recommendations(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody RecommendRequest request) {

        String subject = jwt.getSubject();
        if (!limiter.tryAcquire(subject)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Trop de requêtes. Réessayez dans une minute.");
        }

        String role = resolvePrimaryRole(jwt);
        try {
            Recommendations reco = service.recommend(subject, role, jwt.getTokenValue(), request.criteria().trim());
            return ResponseEntity.ok(reco);
        } catch (RestClientException ex) {
            log.warn("assistant.downstream_error subject={} error={}", subject, ex.getMessage());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Service temporairement indisponible. Réessayez dans un instant.");
        }
    }

    @DeleteMapping("/conversation")
    public ResponseEntity<Void> reset(@AuthenticationPrincipal Jwt jwt) {
        service.reset(jwt.getSubject());
        return ResponseEntity.noContent().build();
    }

    private static String resolvePrimaryRole(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess != null && realmAccess.get("roles") instanceof Collection<?> roles) {
            if (roles.contains("ADMIN")) {
                return "ADMIN";
            }
            if (roles.contains("ORGANIZER")) {
                return "ORGANIZER";
            }
        }
        return "CUSTOMER";
    }

    public record ChatRequest(@NotBlank @Size(max = 2000) String message) {}
    public record ChatResponse(String reply) {}
    public record RecommendRequest(@NotBlank @Size(max = 300) String criteria) {}
}
