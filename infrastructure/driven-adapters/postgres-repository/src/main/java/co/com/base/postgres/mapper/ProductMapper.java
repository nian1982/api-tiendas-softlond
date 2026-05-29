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

        return new Product(
            entity.getId() != null ? String.valueOf(entity.getId()) : null,
            entity.getName(),
            entity.getPresentation(),
            entity.getDescription(),
            entity.getPrice(),
            entity.getBrandId() != null ? String.valueOf(entity.getBrandId()) : null,
            entity.getCategorieId() != null ? String.valueOf(entity.getCategorieId()) : null
        );
    }

    public ProductEntity toEntity(Product product) {
        if (product == null) return null;

        return new ProductEntity(
            product.id() != null ? Long.parseLong(product.id()) : null,
            product.name(),
            product.presentation(),
            product.desciption(),
            product.price(),
            product.brandId() != null ? Long.parseLong(product.brandId()) : null,
            product.categoryId() != null ? Long.parseLong(product.categoryId()) : null,
            getHostname(),
            true,
            LocalDateTime.now(),
            null,
            true
        );
    }

    public ProductEntity toEntityForUpdate(Product product) {
        if (product == null) return null;

        return new ProductEntity(
            product.id() != null ? Long.parseLong(product.id()) : null,
            product.name(),
            product.presentation(),
            product.desciption(),
            product.price(),
            product.brandId() != null ? Long.parseLong(product.brandId()) : null,
            product.categoryId() != null ? Long.parseLong(product.categoryId()) : null,
            null,
            false,
            null,
            LocalDateTime.now(),
            false
        );
    }

    private String getHostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            return "unknown";
        }
    }
}
