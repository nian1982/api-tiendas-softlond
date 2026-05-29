package co.com.base.usecase.store;

import co.com.base.model.gateways.StoreGateway;
import co.com.base.usecase.BaseUseCase;
import reactor.core.publisher.Mono;

public class DeleteStoreUseCase extends BaseUseCase {

    private final StoreGateway gateway;

    public DeleteStoreUseCase(StoreGateway gateway){
        this.validateNotNull(gateway, "Gateway no puede ser nulo");
        this.gateway = gateway;
    }

    public Mono<Void> execute(Long id){
        this.validateNotNull(id, "Id no puede ser nulo");
        return gateway.delete(id);
    }

}
