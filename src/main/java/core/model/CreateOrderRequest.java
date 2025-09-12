package core.model;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CreateOrderRequest(
    @JsonProperty("status") String status,
    @JsonProperty("orderItems") List<Map<String, String>> orderItems,
    @JsonProperty("vat") Integer vat
) {
    public static CreateOrderRequest draft(String itemId, String itemType, Integer vat) {
        return new CreateOrderRequest(
            "DRAFT",
            List.of(Map.of("itemId", itemId, "itemType", itemType)),
            vat
        );
    }
}
