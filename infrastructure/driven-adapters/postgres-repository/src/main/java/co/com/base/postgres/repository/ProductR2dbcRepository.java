package co.com.base.postgres.repository;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import co.com.base.postgres.entity.ProductEntity;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductR2dbcRepository extends ReactiveCrudRepository<ProductEntity, Long> {

    Flux<ProductEntity> findByActiveTrue();

    @Query("SELECT * FROM products WHERE " +
           "(:activeOnly IS NULL OR active = :activeOnly) " +
           "AND (:name IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
           "AND (:storeId IS NULL OR store_id = :storeId) " +
           "ORDER BY id LIMIT :size OFFSET :offset")
    Flux<ProductEntity> findFiltered(@Param("name") String name,
                                     @Param("storeId") Long storeId,
                                     @Param("activeOnly") Boolean activeOnly,
                                     @Param("size") int size,
                                     @Param("offset") int offset);

    @Query("SELECT COUNT(*) FROM products WHERE " +
           "(:activeOnly IS NULL OR active = :activeOnly) " +
           "AND (:name IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
           "AND (:storeId IS NULL OR store_id = :storeId)")
    Mono<Long> countFiltered(@Param("name") String name,
                              @Param("storeId") Long storeId,
                              @Param("activeOnly") Boolean activeOnly);
}
