package core.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SkuPricing(
    String id,
    String sku_code,
    String sku_name,
    String description,
    List<String> features,
    String display_price,
    Double price
) {}
