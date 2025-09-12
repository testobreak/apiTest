package core.client;

import java.util.List;

import core.model.SiteSizePricing;
import static io.restassured.RestAssured.given;

public class SkuApiClient {
    
    public SkuApiClient() {
        // Use global RestAssured configuration set up in BaseApiTest
    }
    
    /**
     * Get all project SKUs and return the response as List of SiteSizePricing objects
     * @return List of SiteSizePricing objects
     */
    public List<SiteSizePricing> getAllSkus() {
        var response = given()
                .header("organization-id", "a27b6351-c716-4ea5-b2f5-ca0c23e36410")
                .when()
                .get("/bngai-web-service/alpha/v1/project-sku/all");
        
        return response
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getList("", SiteSizePricing.class);
    }
    
    /**
     * Get all project SKUs and return the raw JSON response as String
     * @return Raw JSON response as String
     */
    public String getAllSkusAsJson() {
        var response = given()
                .header("organization-id", "a27b6351-c716-4ea5-b2f5-ca0c23e36410")
                .when()
                .get("/bngai-web-service/alpha/v1/project-sku/all");
        
        return response
                .then()
                .statusCode(200)
                .extract()
                .body()
                .asString();
    }
}
