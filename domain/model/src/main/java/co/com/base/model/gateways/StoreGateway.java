package co.com.base.model.gateways;

import co.com.base.model.Store;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface StoreGateway extends BaseGateway<Store, Long> {
    Flux<Store> findByNameContaining(String name);
    Flux<Store> listAll();
    Mono<Store> reactivate(Long id);
}
