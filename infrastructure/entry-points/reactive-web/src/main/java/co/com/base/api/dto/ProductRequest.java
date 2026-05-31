package co.com.base.api.dto;

import java.math.BigDecimal;

import co.com.base.model.Product;

public record ProductRequest(
    String name,
    String presentation,
    String description,
    BigDecimal price,
    Integer stock,
    String storeId
) {
    public Product toDomain() {
        return Product.builder()
                .name(name())
                .presentation(presentation())
                .desciption(description())
                .price(price())
                .stock(stock())
                .storeId(storeId())
                .active(true)
                .build();
    }
}
