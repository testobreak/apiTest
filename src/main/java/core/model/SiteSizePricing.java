package core.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SiteSizePricing(
    String site_size,
    List<SkuPricing> pricing
) {}
