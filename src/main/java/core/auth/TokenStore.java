package core.auth;

import java.util.Optional;

public interface TokenStore {
    Optional<AccessToken> load();
    void save(AccessToken token);
    void clear();
}
