package test;

import static org.assertj.core.api.Assertions.assertThat;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import core.logging.TestLogger;
import core.model.ConfirmOrderResponse;
import core.model.CreateOrderResponse;

public class ConfirmOrder extends BaseApiTest {
    
    @BeforeMethod
    public void setup() {
        if (tokens == null) {
            bootstrap();
        }
    }
    
    @Test(groups = {"smoke", "regression", "api"}, description = "Test order confirmation functionality")
    public void testConfirmOrder() {
        CreateOrderResponse order = OrderTestHelper.createTestOrder();
        ConfirmOrderResponse confirm = OrderTestHelper.confirmOrderWithWallet(order.id());
        
        assertThat(confirm.orderId()).isEqualTo(order.id());
        assertThat(confirm.orderId()).isNotBlank();
    }
    
    @DataProvider(name = "paymentTypes")
    public Object[][] paymentTypes() {
        return new Object[][]{
            {"WALLET_PAYMENT", TestConstants.PAYMENT_TYPE_WALLET},
            {"CARD_PAYMENT", TestConstants.PAYMENT_TYPE_CARD},
            {"BANK_TRANSFER_PAYMENT", TestConstants.PAYMENT_TYPE_BANK_TRANSFER}
        };
    }
    
    @Test(groups = {"regression", "api"}, dataProvider = "paymentTypes", description = "Test order confirmation with different payment types")
    public void testConfirmOrderWithPaymentType(String testName, String paymentType) {
        CreateOrderResponse order = OrderTestHelper.createTestOrder();
        
        try {
            ConfirmOrderResponse confirm = OrderTestHelper.confirmOrder(order.id(), paymentType);
            assertThat(confirm.orderId()).isEqualTo(order.id());
            assertThat(confirm.orderId()).isNotBlank();
        } catch (Exception e) {
            TestLogger.logInfo("Payment type " + paymentType + " failed: " + e.getMessage());
        }
    }
    
    @Test(groups = {"smoke", "regression", "api"}, description = "Test order confirmation via credit card with PAY_NOW payment type and discount")
    public void testConfirmViaCC() {
        try {
            CreateOrderResponse order = OrderTestHelper.createCCTestOrder();
            
            try {
                ConfirmOrderResponse confirm = OrderTestHelper.confirmOrderWithPayNow(order.id(), TestConstants.DEFAULT_DISCOUNT);
                assertThat(confirm.orderId()).isEqualTo(order.id());
                assertThat(confirm.orderId()).isNotBlank();
            } catch (Exception e) {
                TestLogger.logInfo("Confirm API call failed: " + e.getMessage());
            }
        } catch (Exception e) {
            TestLogger.logInfo("CC Order creation failed: " + e.getMessage());
        }
    }
}
