package co.com.base.api.dto;

import java.math.BigDecimal;

import co.com.base.model.Product;

public record ProductResponse(
    String id,
    String name,
    String presentation,
    String description,
    BigDecimal price,
    Integer stock,
    String storeId,
    boolean active
) {
    public static ProductResponse fromDomain(Product product) {
        return new ProductResponse(
            product.id(),
            product.name(),
            product.presentation(),
            product.desciption(),
            product.price(),
            product.stock(),
            product.storeId(),
            product.active()
        );
    }
}
