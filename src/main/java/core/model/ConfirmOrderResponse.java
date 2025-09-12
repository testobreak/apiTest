package core.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ConfirmOrderResponse(
    String orderId,
    String invoiceUrl,
    String checkoutUrl
) {}
