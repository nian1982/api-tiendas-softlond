package co.com.base.model.gateways;

import co.com.base.model.Product;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductGateway extends BaseGateway<Product, Long> {
    Mono<Product> reactivate(Long id);
    Flux<Product> list(String name, Long storeId, Boolean activeOnly, int page, int size);
    Mono<Long> count(String name, Long storeId, Boolean activeOnly);
}
