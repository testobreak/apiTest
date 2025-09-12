package core.client;

import java.util.UUID;

import core.model.ConfirmOrderRequest;
import core.model.ConfirmOrderResponse;
import core.model.CreateOrderRequest;
import core.model.CreateOrderResponse;
import static io.restassured.RestAssured.given;

public class OrderApiClient {
    
    public OrderApiClient() {
        // Use global RestAssured configuration set up in BaseApiTest
    }
    
    /**
     * Create a new order and return the response as CreateOrderResponse object
     * @param createOrderRequest The order creation request
     * @return CreateOrderResponse object
     */
    public CreateOrderResponse createOrder(CreateOrderRequest createOrderRequest) {
        String idempotencyKey = UUID.randomUUID().toString();
        
        
        var response = given()
                .header("Idempotency-Key", idempotencyKey)
                .header("organization-id", "a27b6351-c716-4ea5-b2f5-ca0c23e36410")
                .body(createOrderRequest)
                .when()
                .post("/bngai-web-service/alpha/v1/order/create");
        
        
        return response
                .then()
                .statusCode(201)
                .extract()
                .as(CreateOrderResponse.class);
    }
    
    /**
     * Create a new order with CC organization ID and return the response as CreateOrderResponse object
     * @param createOrderRequest The order creation request
     * @return CreateOrderResponse object
     */
    public CreateOrderResponse createCCOrder(CreateOrderRequest createOrderRequest) {
        String idempotencyKey = UUID.randomUUID().toString();
        
        var response = given()
                .header("Idempotency-Key", idempotencyKey)
                .header("organization-id", "38176676-335c-4704-9425-f1d3daaad83a")
                .body(createOrderRequest)
                .when()
                .post("/bngai-web-service/alpha/v1/order/create");
        
        // Handle different status codes gracefully
        int statusCode = response.getStatusCode();
        if (statusCode == 201) {
            return response
                    .then()
                    .statusCode(201)
                    .extract()
                    .as(CreateOrderResponse.class);
        } else {
            // For other status codes, throw an exception with the response details
            throw new RuntimeException("API call failed with status code: " + statusCode + 
                    ", Response: " + response.getBody().asString());
        }
    }
    
    /**
     * Confirm an existing order and return the response as ConfirmOrderResponse object
     * @param confirmOrderRequest The order confirmation request
     * @return ConfirmOrderResponse object
     */
    public ConfirmOrderResponse confirmOrder(ConfirmOrderRequest confirmOrderRequest) {
        var response = given()
                .header("organization-id", "a27b6351-c716-4ea5-b2f5-ca0c23e36410")
                .body(confirmOrderRequest)
                .when()
                .post("/bngai-web-service/alpha/v1/order/confirm");
        
        return response
                .then()
                .statusCode(201)
                .extract()
                .as(ConfirmOrderResponse.class);
    }
}
