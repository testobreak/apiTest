package test;

import static org.assertj.core.api.Assertions.assertThat;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import core.client.SkuApiClient;
import core.logging.TestLogger;
import core.util.JsonComparisonUtil;

public class GetAllSkus extends BaseApiTest {
    
    private static final SkuApiClient skuApiClient = new SkuApiClient();
    private static final String EXPECTED_JSON_FILE = "Test-Data/getAllSkuResponse.json";
    
    @BeforeMethod
    public void setup() {
        if (tokens == null) {
            bootstrap();
        }
    }
    
    @Test(groups = {"smoke", "regression", "api"}, description = "Test get all SKUs API and compare with expected response")
    public void testGetAllSkus() {
        String actualResponse = skuApiClient.getAllSkusAsJson();
        JsonComparisonUtil.ComparisonResult result = JsonComparisonUtil.compareWithFile(actualResponse, EXPECTED_JSON_FILE);
        
        assertThat(result.isMatch())
            .as("JSON response should match expected data from file: " + EXPECTED_JSON_FILE)
            .isTrue();
        
        if (!result.isMatch()) {
            TestLogger.logInfo("Differences found:");
            result.getDifferences().forEach(diff -> TestLogger.logInfo("  - " + diff));
        }
    }
    
    @Test(groups = {"regression", "api"}, description = "Test get all SKUs API response structure validation")
    public void testGetAllSkusResponseStructure() {
        var skuResponse = skuApiClient.getAllSkus();
        
        assertThat(skuResponse).isNotEmpty();
        
        for (var siteSize : skuResponse) {
            assertThat(siteSize.site_size()).isNotBlank();
            assertThat(siteSize.pricing()).isNotEmpty();
            
            for (var pricing : siteSize.pricing()) {
                assertThat(pricing.id()).isNotBlank();
                assertThat(pricing.sku_code()).isNotBlank();
                assertThat(pricing.sku_name()).isNotBlank();
                assertThat(pricing.description()).isNotBlank();
                assertThat(pricing.features()).isNotEmpty();
                assertThat(pricing.display_price()).isNotBlank();
                assertThat(pricing.price()).isPositive();
            }
        }
    }
}
