package test;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import core.auth.FileTokenStore;
import core.auth.SeleniumAuth0LoginProvider;
import core.auth.TokenManager;
import core.auth.TokenProvider;
import core.auth.TokenStore;
import core.http.RefreshOn401Filter;
import core.http.RequestSpecFactory;
import core.logging.ApiLoggingFilter;
import core.logging.TestLogger;
import io.restassured.RestAssured;

public abstract class BaseApiTest {
    protected static TokenManager tokens;

    @BeforeSuite(alwaysRun = true)
    protected void bootstrap() {
        TestLogger.logInfo("Initializing test framework...");
        
        TokenStore store = new FileTokenStore();
        TokenProvider provider = new SeleniumAuth0LoginProvider(); // headless UI login via Selenium
        tokens = new TokenManager(store, provider);

        RestAssured.requestSpecification = RequestSpecFactory.create();
        RestAssured.filters(
            new RefreshOn401Filter(tokens), // auto auth + refresh on 401
            new ApiLoggingFilter() // API call logging
        );
        
        TestLogger.logInfo("Test framework initialized successfully");
    }
    
    @BeforeMethod
    public void beforeTest(org.testng.ITestResult result) {
        // Test setup - no logging needed
    }
    
    @AfterMethod
    public void afterTest(org.testng.ITestResult result) {
        // Test cleanup - no logging needed
    }
}
