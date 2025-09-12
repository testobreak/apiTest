package core.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import core.config.Config;
import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;

public class FileTokenStore implements TokenStore {
    private final Path path = Paths.get(Config.tokenCachePath());
    private final ObjectMapper om = new ObjectMapper();

    @Override public Optional<AccessToken> load() {
        try {
            if (!Files.exists(path)) return Optional.empty();
            var map = om.readValue(Files.readAllBytes(path), Map.class);
            var t = (String) map.get("token");
            var exp = (String) map.get("expiresAt");
            if (t==null || exp==null) return Optional.empty();
            return Optional.of(new AccessToken(t, Instant.parse(exp)));
        } catch (IOException e) { return Optional.empty(); }
    }

    @Override public void save(AccessToken token) {
        try {
            Files.createDirectories(path.getParent());
            var map = Map.of("token", token.token(), "expiresAt", token.expiresAt().toString());
            om.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), map);
        } catch (IOException e) { throw new RuntimeException(e); }
    }

    @Override public void clear() { try { Files.deleteIfExists(path); } catch (IOException ignored) {} }
}
