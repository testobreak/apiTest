package core.auth;

/**
 * Simple token provider for testing purposes
 * In a real scenario, you would implement proper authentication
 */
public class SimpleTokenProvider implements TokenProvider {
    
    @Override
    public String fetchFreshToken() {
        // For testing purposes, return a mock token
        // In real implementation, this would authenticate and get a real token
        return "mock-token-for-testing";
    }
}
