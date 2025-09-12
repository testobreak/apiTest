package core.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ConfirmOrderRequest(
    @JsonProperty("orderId") String orderId,
    @JsonProperty("paymentType") String paymentType,
    @JsonProperty("createdBy") String createdBy,
    @JsonProperty("discount") Integer discount
) {
    public static ConfirmOrderRequest wallet(String orderId, String createdBy) {
        return new ConfirmOrderRequest(orderId, "WALLET", createdBy, null);
    }
    
    public static ConfirmOrderRequest payNow(String orderId, String createdBy, Integer discount) {
        return new ConfirmOrderRequest(orderId, "PAY_NOW", createdBy, discount);
    }
}
