package core.auth;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import core.config.Config;
import io.github.bonigarcia.wdm.WebDriverManager;


public class SeleniumAuth0LoginProvider implements TokenProvider {

    @Override
    public String fetchFreshToken() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions opts = new ChromeOptions();
        boolean keepOpen = "true".equalsIgnoreCase(System.getenv("UI_LOGIN_DEBUG"));
        
        if (!keepOpen) {
            // Run in headless mode for normal test execution
            opts.addArguments("--headless", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1280,900");
        } else {
            // Debug mode - show browser with dev tools
            opts.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1280,900", "--auto-open-devtools-for-tabs");
            opts.setExperimentalOption("detach", true);
        }

        ChromeDriver driver = new ChromeDriver(opts);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
            
            // Step 1: Launch URL
            driver.get(Config.loginUrl());
            System.out.println("Launched URL: " + Config.loginUrl());
            
            // Inject JavaScript to monitor network requests and capture tokens
            ((JavascriptExecutor) driver).executeScript(
                "window.capturedTokens = [];" +
                "const originalFetch = window.fetch;" +
                "window.fetch = function(...args) {" +
                "  return originalFetch.apply(this, args).then(response => {" +
                "    if (response.url.includes('token') || response.url.includes('auth') || response.url.includes('login')) {" +
                "      console.log('Network request to:', response.url);" +
                "      response.clone().text().then(text => {" +
                "        if (text.includes('access_token') || text.includes('token')) {" +
                "          console.log('Found token in response:', text);" +
                "          try {" +
                "            const data = JSON.parse(text);" +
                "            if (data.access_token) window.capturedTokens.push(data.access_token);" +
                "            if (data.token) window.capturedTokens.push(data.token);" +
                "          } catch(e) {}" +
                "        }" +
                "      });" +
                "    }" +
                "    return response;" +
                "  });" +
                "};"
            );

            // Step 2: Enter username in username field
            By usernameSel = By.xpath("//input[@id = 'username']");
            WebElement username = wait.until(d -> d.findElement(usernameSel));
            username.clear();
            username.sendKeys(Config.username());
            System.out.println("Entered username");

            // Step 3: Click on continue button
            By continueBtn1 = By.xpath("//button[text()= 'Continue']");
            clickElementWithRetry(driver, continueBtn1, wait);
            System.out.println("Clicked first continue button");

            // Step 4: Enter password
            By passwordSel = By.xpath("//input[@id ='password']");
            WebElement password = wait.until(d -> d.findElement(passwordSel));
            password.clear();
            password.sendKeys(Config.password());
            System.out.println("Entered password");

            // Step 5: Click on continue button
            By continueBtn2 = By.xpath("//button[text()= 'Continue']");
            clickElementWithRetry(driver, continueBtn2, wait);
            System.out.println("Clicked second continue button");

            // Step 6: Wait for login to complete and token to be captured
            System.out.println("Waiting for token to be captured from network requests...");
            String token = null;
            for (int i = 0; i < 30; i++) { // Wait up to 30 seconds
                // Check if any tokens were captured from network requests
                token = (String) ((JavascriptExecutor) driver).executeScript(
                    "return window.capturedTokens && window.capturedTokens.length > 0 ? window.capturedTokens[0] : null;"
                );
                if (token != null && !token.isBlank()) {
                    System.out.println("Token captured from network request");
                    break;
                }
                
                // Also check localStorage/sessionStorage as fallback
                token = (String) ((JavascriptExecutor) driver).executeScript(
                        "for (let i=0;i<localStorage.length;i++){" +
                                "  const k=localStorage.key(i);" +
                                "  try{const v=JSON.parse(localStorage.getItem(k));" +
                                "    if(v && v.body && v.body.access_token) return v.body.access_token;" +
                                "    if(v && v.access_token) return v.access_token;" +
                                "  }catch(e){}" +
                                "}" +
                                "return null;"
                );
                if (token != null && !token.isBlank()) {
                    System.out.println("Token found in localStorage");
                    break;
                }

                token = (String) ((JavascriptExecutor) driver).executeScript(
                        "for (let i=0;i<sessionStorage.length;i++){" +
                                "  const k=sessionStorage.key(i);" +
                                "  try{const v=JSON.parse(sessionStorage.getItem(k));" +
                                "    if(v && v.access_token) return v.access_token;" +
                                "    if(v && v.token) return v.token;" +
                                "  }catch(e){}" +
                                "}" +
                                "return null;"
                );
                if (token != null && !token.isBlank()) {
                    System.out.println("Token found in sessionStorage");
                    break;
                }
                
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Login process interrupted", e);
                }
            }

            if (token == null || token.isBlank()) {
                throw new RuntimeException("Failed to capture access_token after UI login");
            }
            
            System.out.println("Successfully fetched token");
            return token;
        } finally {
            if (!keepOpen) {
                driver.quit();
            } else {
                System.out.println("UI_LOGIN_DEBUG=true -> leaving browser open for inspection.");
            }
        }
    }

    private static void waitFor(WebDriver d, By sel, int sec) {
        for (int i=0;i<sec*10;i++){
            try { if (!d.findElements(sel).isEmpty()) return; } catch (Exception ignored) {}
            sleep(100);
        }
        throw new TimeoutException("Timeout waiting for: " + sel);
    }

    private static void waitUntilUrlHostContains(WebDriver d, String host, int sec) {
        for (int i=0;i<sec*10;i++){
            try {
                String h = (String)((JavascriptExecutor)d).executeScript("return location.host;");
                if (h!=null && h.contains(host)) return;
            } catch (Exception ignored) {}
            sleep(100);
        }
        throw new TimeoutException("Timeout waiting for host: " + host);
    }

    private static void sleep(long ms){ try { Thread.sleep(ms); } catch (InterruptedException ignored) {} }
    
    private static void clickElementWithRetry(WebDriver driver, By selector, WebDriverWait wait) {
        for (int i = 0; i < 3; i++) {
            try {
                WebElement element = wait.until(d -> d.findElement(selector));
                element.click();
                return;
            } catch (org.openqa.selenium.StaleElementReferenceException e) {
                if (i == 2) throw e; // Last attempt, re-throw
                sleep(500); // Wait a bit before retry
            }
        }
    }
    
}
