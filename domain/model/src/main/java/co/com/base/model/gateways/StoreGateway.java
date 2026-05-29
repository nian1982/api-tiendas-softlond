package co.com.base.model.gateways;

import co.com.base.model.Store;
import reactor.core.publisher.Flux;

public interface StoreGateway extends BaseGateway<Store, Long> {
    Flux<Store> findByNameContaining(String name);
}
