package co.com.base.usecase.product;

import co.com.base.model.Product;
import co.com.base.model.gateways.ProductGateway;
import co.com.base.usecase.BaseUseCase;
import reactor.core.publisher.Flux;

public class ListProductUseCase extends BaseUseCase {

    private final ProductGateway productGateway;

    public ListProductUseCase(ProductGateway productGateway){
        this.validateNotNull(productGateway, "Gateway no puede ser nulo");
        this.productGateway = productGateway;
    }

    public Flux<Product> list(){
        return productGateway.list();
    }
}
