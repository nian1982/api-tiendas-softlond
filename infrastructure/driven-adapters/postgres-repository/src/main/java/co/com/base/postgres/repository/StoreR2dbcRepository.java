package co.com.base.postgres.repository;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import co.com.base.postgres.entity.StoreEntity;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface StoreR2dbcRepository extends ReactiveCrudRepository<StoreEntity, Long> {

    Flux<StoreEntity> findByActiveTrue();

    @Query("SELECT * FROM stores WHERE " +
           "(:activeOnly IS NULL OR active = :activeOnly) " +
           "AND (:name IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
           "ORDER BY id LIMIT :size OFFSET :offset")
    Flux<StoreEntity> findFiltered(@Param("name") String name,
                                   @Param("activeOnly") Boolean activeOnly,
                                   @Param("size") int size,
                                   @Param("offset") int offset);

    @Query("SELECT COUNT(*) FROM stores WHERE " +
           "(:activeOnly IS NULL OR active = :activeOnly) " +
           "AND (:name IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :name, '%')))")
    Mono<Long> countFiltered(@Param("name") String name,
                              @Param("activeOnly") Boolean activeOnly);
}
