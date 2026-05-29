package co.com.base.postgres.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import co.com.base.postgres.entity.ProductEntity;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductR2dbcRepository extends ReactiveCrudRepository<ProductEntity, Long> {

    Flux<ProductEntity> findByNameContaining(String name);

    Flux<ProductEntity> findByActiveTrue();

    Flux<ProductEntity> findByStoreId(Long storeId);
}
