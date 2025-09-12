package core.auth;

import java.time.Instant;

import core.config.Config;

public class TokenManager {
    private final TokenStore store;
    private final TokenProvider provider;

    public TokenManager(TokenStore store, TokenProvider provider) {
        this.store = store; this.provider = provider;
    }

    public synchronized String getToken() {
        var cached = store.load();
        if (cached.isPresent() && !cached.get().isExpired()) {
            return cached.get().token();
        }
        String fresh = provider.fetchFreshToken();
        var exp = Instant.now().plusSeconds(Config.tokenTtlSeconds());
        store.save(new AccessToken(fresh, exp));
        return fresh;
    }

    public synchronized void forceRefresh() {
        store.clear();
        String fresh = provider.fetchFreshToken();
        var exp = Instant.now().plusSeconds(Config.tokenTtlSeconds());
        store.save(new AccessToken(fresh, exp));
    }
}
