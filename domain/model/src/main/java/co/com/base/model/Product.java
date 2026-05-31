package co.com.base.model;

import java.math.BigDecimal;

import lombok.Builder;

@Builder
public record Product(
    String id,
    String name,
    String presentation,
    String desciption,
    BigDecimal price,
    Integer stock,
    String brandId,
    String categoryId,
    String storeId,
    boolean active
) {

}
