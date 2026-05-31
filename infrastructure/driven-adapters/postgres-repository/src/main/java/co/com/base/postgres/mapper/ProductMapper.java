package co.com.base.postgres.mapper;

import java.time.LocalDateTime;
import java.net.InetAddress;
import java.net.UnknownHostException;

import org.springframework.stereotype.Component;

import co.com.base.model.Product;
import co.com.base.postgres.entity.ProductEntity;

@Component
public class ProductMapper {

    public Product toDomain(ProductEntity entity) {
        if (entity == null) return null;

        return Product.builder()
            .id(entity.getId() != null ? String.valueOf(entity.getId()) : null)
            .name(entity.getName())
            .presentation(entity.getPresentation())
            .desciption(entity.getDescription())
            .price(entity.getPrice())
            .stock(entity.getStock())
            .brandId(entity.getBrandId() != null ? String.valueOf(entity.getBrandId()) : null)
            .categoryId(entity.getCategorieId() != null ? String.valueOf(entity.getCategorieId()) : null)
            .storeId(entity.getStoreId() != null ? String.valueOf(entity.getStoreId()) : null)
            .active(entity.isActive())
            .build();
    }

    public ProductEntity toEntity(Product product) {
        if (product == null) return null;

        return ProductEntity.builder()
            .id(product.id() != null ? Long.parseLong(product.id()) : null)
            .name(product.name())
            .presentation(product.presentation())
            .description(product.desciption())
            .price(product.price())
            .stock(product.stock())
            .storeId(product.storeId() != null ? Long.parseLong(product.storeId()) : null)
            .brandId(product.brandId() != null ? Long.parseLong(product.brandId()) : null)
            .categorieId(product.categoryId() != null ? Long.parseLong(product.categoryId()) : null)
            .createBy(getHostname())
            .active(true)
            .createAt(LocalDateTime.now())
            .build();
    }

    public ProductEntity toEntityForUpdate(Product product) {
        if (product == null) return null;

        return ProductEntity.builder()
            .id(product.id() != null ? Long.parseLong(product.id()) : null)
            .name(product.name())
            .presentation(product.presentation())
            .description(product.desciption())
            .price(product.price())
            .stock(product.stock())
            .storeId(product.storeId() != null ? Long.parseLong(product.storeId()) : null)
            .brandId(product.brandId() != null ? Long.parseLong(product.brandId()) : null)
            .categorieId(product.categoryId() != null ? Long.parseLong(product.categoryId()) : null)
            .active(product.active())
            .updateAt(LocalDateTime.now())
            .build();
    }

    private String getHostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            return "unknown";
        }
    }
}
