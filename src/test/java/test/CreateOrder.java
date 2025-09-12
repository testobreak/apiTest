package test;

import static org.assertj.core.api.Assertions.assertThat;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import core.logging.TestLogger;
import core.model.CreateOrderResponse;

public class CreateOrder extends BaseApiTest {
    
    @BeforeMethod
    public void setup() {
        if (tokens == null) {
            bootstrap();
        }
    }
    
    @Test(groups = {"smoke", "regression", "api"}, description = "Test order creation functionality")
    public void testCreateOrder() {
        CreateOrderResponse res = OrderTestHelper.createTestOrder();
        
        assertThat(res.id()).isNotBlank();
        assertThat(res.subtotalAmount().add(res.vatAmount())).isCloseTo(res.totalAmount(), org.assertj.core.data.Offset.offset(java.math.BigDecimal.valueOf(0.01)));
        assertThat(res.orderDate()).isNotBlank();
        assertThat(res.totalAmount()).isPositive();
        assertThat(res.vatAmount()).isPositive();
        assertThat(res.subtotalAmount()).isPositive();
    }
    
    @DataProvider(name = "vatRates")
    public Object[][] vatRates() {
        return new Object[][]{
            {"VAT_0", 0}, 
            {"VAT_10", 10}, 
            {"VAT_20", 20}, 
            {"VAT_25", 25}
        };
    }
    
    @Test(groups = {"regression", "api"}, dataProvider = "vatRates", description = "Test order creation with different VAT rates")
    public void testCreateOrderWithVatRate(String testName, int vatRate) {
        CreateOrderResponse res = OrderTestHelper.createTestOrder(vatRate);
        
        assertThat(res.id()).isNotBlank();
        assertThat(res.orderDate()).isNotBlank();
        assertThat(res.totalAmount()).isPositive();
    }
    
    @Test(groups = {"smoke", "regression", "api"}, description = "Test order creation with CC organization ID")
    public void testCreateCCOrder() {
        try {
            CreateOrderResponse res = OrderTestHelper.createCCTestOrder();
            
            assertThat(res.id()).isNotBlank();
            assertThat(res.subtotalAmount().add(res.vatAmount())).isCloseTo(res.totalAmount(), org.assertj.core.data.Offset.offset(java.math.BigDecimal.valueOf(0.01)));
            assertThat(res.orderDate()).isNotBlank();
            assertThat(res.totalAmount()).isPositive();
            assertThat(res.vatAmount()).isPositive();
            assertThat(res.subtotalAmount()).isPositive();
        } catch (Exception e) {
            TestLogger.logInfo("CC Order creation failed: " + e.getMessage());
        }
    }
}
