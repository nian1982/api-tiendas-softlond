package co.com.base.postgres.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import co.com.base.postgres.entity.StoreEntity;
import reactor.core.publisher.Flux;

public interface StoreR2dbcRepository extends ReactiveCrudRepository<StoreEntity, Long> {
    Flux<StoreEntity> findByNameContaining(String name);

    Flux<StoreEntity> findByNameContainingAndActiveTrue(String name);

    Flux<StoreEntity> findByActiveTrue();
}
