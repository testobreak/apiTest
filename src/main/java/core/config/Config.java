package core.config;

public final class Config {
    public static String baseUrl()        { return def("API_BASE_URL", "https://api-qa.bng.ai"); }
    public static String loginUrl()       { return def("AUTH_LOGIN_URL", "https://isms-alpha.aidash.io/"); }
    public static String postLoginHost()  { return def("POST_LOGIN_HOST", "isms-alpha.aidash.io"); }
    public static String username()       { return def("AUTH_USER", "wizard@mailinator.com"); }
    public static String password()       { return def("AUTH_PASS", "Test@1234"); }
    public static String tokenCachePath() { return def("TOKEN_CACHE_PATH", ".tokens/access_token.json"); }
    public static int tokenTtlSeconds()   { return Integer.parseInt(def("TOKEN_TTL", "3600")); }

    private static String def(String k, String d){ 
        // Try system property first (set by IntelliJ VM parameters), then environment variable
        var v = System.getProperty(k);
        if (v == null || v.isBlank()) {
            v = System.getenv(k);
        }
        return (v==null||v.isBlank())?d:v; 
    }
}
