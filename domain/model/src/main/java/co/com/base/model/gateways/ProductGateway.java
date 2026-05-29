package co.com.base.model.gateways;

import co.com.base.model.Product;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductGateway extends BaseGateway<Product, Long> {
    Mono<Product> findByName(String name);
    Flux<Product> findByActive();
}
