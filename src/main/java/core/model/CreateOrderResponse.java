package core.model;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CreateOrderResponse(
    String id,
    BigDecimal totalAmount,
    BigDecimal vatAmount,
    BigDecimal subtotalAmount,
    String orderDate
) {}
