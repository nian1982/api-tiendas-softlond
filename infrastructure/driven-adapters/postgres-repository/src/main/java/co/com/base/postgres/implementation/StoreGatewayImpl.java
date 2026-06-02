package co.com.base.postgres.implementation;

import java.time.LocalDateTime;


import org.springframework.stereotype.Service;

import co.com.base.model.Store;
import co.com.base.model.gateways.StoreGateway;
import co.com.base.postgres.entity.StoreEntity;
import co.com.base.postgres.mapper.StoreMapper;
import co.com.base.postgres.repository.StoreR2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class StoreGatewayImpl implements StoreGateway {

    private final StoreR2dbcRepository storeR2dbcRepository;
    private final StoreMapper storeMapper;

    public StoreGatewayImpl(StoreR2dbcRepository storeR2dbcRepository, StoreMapper storeMapper) {
        this.storeR2dbcRepository = storeR2dbcRepository;
        this.storeMapper = storeMapper;
    }

    @Override
    public Mono<Store> read(Long id) {
        return storeR2dbcRepository.findById(id)
                .filter(StoreEntity::isActive)
                .map(storeMapper::toDomain);
    }

    @Override
    public Mono<Store> update(Store store) {
        return storeR2dbcRepository.findById(Long.parseLong(store.id()))
                .flatMap(existing -> {
                    StoreEntity updated = storeMapper.toEntityForUpdate(store);
                    updated.setId(existing.getId());
                    updated.setCreateBy(existing.getCreateBy());
                    updated.setCreateAt(existing.getCreateAt());
                    updated.setNew(false);
                    return storeR2dbcRepository.save(updated);
                })
                .map(storeMapper::toDomain);
    }

    @Override
    public Mono<Void> delete(Long id) {
        return storeR2dbcRepository.findById(id)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Tienda no encontrada con id: " + id)))
                .flatMap(entity -> {
                    entity.setActive(false);
                    entity.setUpdateAt(LocalDateTime.now());
                    entity.setNew(false);
                    return storeR2dbcRepository.save(entity);
                })
                .then();
    }

    @Override
    public Flux<Store> list() {
        return storeR2dbcRepository.findByActiveTrue()
                .map(storeMapper::toDomain);
    }

    @Override
    public Mono<Store> reactivate(Long id) {
        return storeR2dbcRepository.findById(id)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Tienda no encontrada con id: " + id)))
                .flatMap(entity -> {
                    entity.setActive(true);
                    entity.setUpdateAt(LocalDateTime.now());
                    entity.setNew(false);
                    return storeR2dbcRepository.save(entity);
                })
                .map(storeMapper::toDomain);
    }

    @Override
    public Mono<Store> create(Store store) {
        StoreEntity entity = storeMapper.toEntity(store);
        entity.setNew(true);
        return storeR2dbcRepository.save(entity)
                .map(storeMapper::toDomain);
    }

    @Override
    public Flux<Store> list(String name, Boolean activeOnly, int page, int size) {
        int offset = page * size;
        return storeR2dbcRepository.findFiltered(name, activeOnly, size, offset)
                .map(storeMapper::toDomain);
    }

    @Override
    public Mono<Long> count(String name, Boolean activeOnly) {
        return storeR2dbcRepository.countFiltered(name, activeOnly);
    }
}
