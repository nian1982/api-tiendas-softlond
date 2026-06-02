package co.com.base.model.gateways;

import co.com.base.model.Store;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface StoreGateway extends BaseGateway<Store, Long> {
    Mono<Store> reactivate(Long id);
    Flux<Store> list(String name, Boolean activeOnly, int page, int size);
    Mono<Long> count(String name, Boolean activeOnly);
}
