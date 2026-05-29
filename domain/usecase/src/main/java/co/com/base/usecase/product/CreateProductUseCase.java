package co.com.base.usecase.product;

import co.com.base.model.Product;
import co.com.base.usecase.BaseUseCase;
import reactor.core.publisher.Mono;
import co.com.base.model.gateways.ProductGateway;

public class CreateProductUseCase extends BaseUseCase {

    private final ProductGateway productGateway;

    public CreateProductUseCase(ProductGateway productGateway){
        this.validateNotNull(productGateway, "Gateway no puede ser nulo");
        this.productGateway = productGateway;
    }

    public Mono<Product> execute(Product product) {
        this.validateNotNull(product, "Datos del producto no pueden ser nulos");
        return this.productGateway.create(product);
    }
}
