package co.com.base.usecase.product;

import co.com.base.model.Product;
import co.com.base.model.gateways.ProductGateway;
import co.com.base.usecase.BaseUseCase;
import reactor.core.publisher.Mono;

public class UpdateProductUseCase extends BaseUseCase {

    private final ProductGateway gateway;

    public UpdateProductUseCase(ProductGateway gateway){
        this.validateNotNull(gateway, "Gateway no puede ser nulo");
        this.gateway = gateway;
    }

    public Mono<Product> execute(Product product){
        this.validateNotNull(product, "Los datos del producto no pueden ser nulos");
        return gateway.update(product);
    }

}
