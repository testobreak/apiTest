package core.auth;

import java.time.Instant;



public record AccessToken(String token, Instant expiresAt) {
    public boolean isExpired() { return Instant.now().isAfter(expiresAt.minusSeconds(30)); }
}
