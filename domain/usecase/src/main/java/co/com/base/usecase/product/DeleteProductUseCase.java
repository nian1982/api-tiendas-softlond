package co.com.base.usecase.product;

import co.com.base.model.gateways.ProductGateway;
import co.com.base.usecase.BaseUseCase;
import reactor.core.publisher.Mono;

public class DeleteProductUseCase extends BaseUseCase {

    private final ProductGateway gateway;

    public DeleteProductUseCase(ProductGateway gateway){
        this.validateNotNull(gateway, "Gateway no puede ser nulo");
        this.gateway = gateway;
    }

    public Mono<Void> execute(Long id){
        this.validateNotNull(id, "Id no puede ser nulo");
        return gateway.delete(id);
    }

}
