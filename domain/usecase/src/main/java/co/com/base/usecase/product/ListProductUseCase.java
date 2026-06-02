package co.com.base.usecase.product;

import co.com.base.model.Product;
import co.com.base.model.gateways.ProductGateway;
import co.com.base.usecase.BaseUseCase;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class ListProductUseCase extends BaseUseCase {

    private final ProductGateway productGateway;

    public ListProductUseCase(ProductGateway productGateway){
        this.validateNotNull(productGateway, "Gateway no puede ser nulo");
        this.productGateway = productGateway;
    }

    public Flux<Product> list(){
        return productGateway.list();
    }

    public Flux<Product> list(int page, int size, String name, Long storeId, Boolean activeOnly){
        return productGateway.list(name, storeId, activeOnly, page, size);
    }

    public Mono<Long> count(String name, Long storeId, Boolean activeOnly){
        return productGateway.count(name, storeId, activeOnly);
    }
}
