package co.com.base.postgres.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import co.com.base.postgres.entity.StoreEntity;

public interface StoreR2dbcRepository extends ReactiveCrudRepository<StoreEntity, Long> {
}
