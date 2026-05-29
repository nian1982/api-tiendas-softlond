package co.com.base.postgres.implementation;

import co.com.base.model.Product;
import co.com.base.model.gateways.ProductGateway;
import co.com.base.postgres.entity.ProductEntity;
import co.com.base.postgres.mapper.ProductMapper;
import co.com.base.postgres.repository.ProductR2dbcRepository;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class ProductGatewayImpl implements ProductGateway {

    private final ProductR2dbcRepository productR2dbcRepository;
    private final ProductMapper productMapper;

    public ProductGatewayImpl(ProductR2dbcRepository productR2dbcRepository, ProductMapper productMapper) {
        this.productR2dbcRepository = productR2dbcRepository;
        this.productMapper = productMapper;
    }

    @Override
    public Mono<Product> read(Long id) {
        return productR2dbcRepository.findById(id)
                .map(productMapper::toDomain);
    }

    @Override
    public Mono<Product> update(Product product) {
        return productR2dbcRepository.findById(Long.parseLong(product.id()))
                .flatMap(existing -> {
                    ProductEntity updated = productMapper.toEntityForUpdate(product);
                    updated.setId(existing.getId());
                    updated.setCreateBy(existing.getCreateBy());
                    updated.setCreateAt(existing.getCreateAt());
                    updated.setActive(existing.isActive());
                    updated.setNew(false);
                    return productR2dbcRepository.save(updated);
                })
                .map(productMapper::toDomain);
    }

    @Override
    public Mono<Void> delete(Long id) {
        return productR2dbcRepository.deleteById(id);
    }

    @Override
    public Flux<Product> list() {
        return productR2dbcRepository.findAll()
                .map(productMapper::toDomain);
    }

    @Override
    public Mono<Product> create(Product product) {
        ProductEntity entity = productMapper.toEntity(product);
        entity.setNew(true);
        return productR2dbcRepository.save(entity)
                .map(productMapper::toDomain);
    }

    @Override
    public Flux<Product> findByNameContaining(String name) {
        return productR2dbcRepository.findByNameContaining(name)
                .map(productMapper::toDomain);
    }

    @Override
    public Flux<Product> findByActive() {
        return productR2dbcRepository.findByActiveTrue()
                .map(productMapper::toDomain);
    }

    @Override
    public Flux<Product> findByStoreId(Long storeId) {
        return productR2dbcRepository.findByStoreId(storeId)
                .map(productMapper::toDomain);
    }
}
