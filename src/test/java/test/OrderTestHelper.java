package test;

import core.client.OrderApiClient;
import core.model.ConfirmOrderRequest;
import core.model.ConfirmOrderResponse;
import core.model.CreateOrderRequest;
import core.model.CreateOrderResponse;

public class OrderTestHelper {
    
    private static final OrderApiClient orderApiClient = new OrderApiClient();
    
    // Create Order Helpers
    public static CreateOrderResponse createTestOrder() {
        return createTestOrder(TestConstants.DEFAULT_VAT_RATE);
    }
    
    public static CreateOrderResponse createTestOrder(int vatRate) {
        CreateOrderRequest req = CreateOrderRequest.draft(
            TestConstants.TEST_ITEM_ID,
            TestConstants.ITEM_TYPE,
            vatRate
        );
        return orderApiClient.createOrder(req);
    }
    
    public static CreateOrderResponse createCCTestOrder() {
        CreateOrderRequest req = CreateOrderRequest.draft(
            TestConstants.TEST_ITEM_ID,
            TestConstants.ITEM_TYPE,
            TestConstants.DEFAULT_VAT_RATE
        );
        return orderApiClient.createCCOrder(req);
    }
    
    // Confirm Order Helpers
    public static ConfirmOrderResponse confirmOrder(String orderId, String paymentType) {
        return confirmOrder(orderId, paymentType, TestConstants.DEFAULT_USER_ID, null);
    }
    
    public static ConfirmOrderResponse confirmOrder(String orderId, String paymentType, String userId, Integer discount) {
        ConfirmOrderRequest req = new ConfirmOrderRequest(orderId, paymentType, userId, discount);
        return orderApiClient.confirmOrder(req);
    }
    
    public static ConfirmOrderResponse confirmOrderWithWallet(String orderId) {
        return confirmOrder(orderId, TestConstants.PAYMENT_TYPE_WALLET);
    }
    
    public static ConfirmOrderResponse confirmOrderWithPayNow(String orderId, Integer discount) {
        return confirmOrder(orderId, TestConstants.PAYMENT_TYPE_PAY_NOW, TestConstants.CC_USER_ID, discount);
    }
}
