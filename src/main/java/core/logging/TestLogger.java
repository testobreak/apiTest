package core.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TestLogger {
    private static final Logger logger = LoggerFactory.getLogger("TEST");
    
    public static void logTestStart(String testName) {
        logger.info("=".repeat(80));
        logger.info("TEST STARTED: {}", testName);
        logger.info("=".repeat(80));
    }
    
    public static void logTestEnd(String testName, boolean passed) {
        String status = passed ? "PASSED" : "FAILED";
        logger.info("=".repeat(80));
        logger.info("TEST ENDED: {} - {}", testName, status);
        logger.info("=".repeat(80));
    }
    
    public static void logApiCall(String method, String url) {
        logger.info("API CALL: {} {}", method, url);
    }
    
    public static void logPayload(String payload) {
        logger.info("PAYLOAD:");
        logger.info("{}", payload);
    }
    
    public static void logResponse(int statusCode, String responseBody) {
        logger.info("RESPONSE:");
        logger.info("Status Code: {}", statusCode);
        logger.info("Response Body: {}", responseBody);
    }
    
    public static void logBeforeTest(String testName) {
        logger.info("BEFORE TEST: {}", testName);
    }
    
    public static void logAfterTest(String testName) {
        logger.info("AFTER TEST: {}", testName);
    }
    
    public static void logInfo(String message) {
        logger.info("{}", message);
    }
    
    public static void logError(String message, Throwable throwable) {
        logger.error("ERROR: {}", message, throwable);
    }
    
    public static void logWarning(String message) {
        logger.warn("{}", message);
    }
}
