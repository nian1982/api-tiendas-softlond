package co.com.base.model.gateways;

import co.com.base.model.Product;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductGateway extends BaseGateway<Product, Long> {
    Flux<Product> findByNameContaining(String name);
    Flux<Product> findByActive();
    Flux<Product> listAll();
    Flux<Product> findByStoreId(Long storeId);
    Mono<Product> reactivate(Long id);
}
