package co.com.base.usecase.store;

import co.com.base.model.Store;
import co.com.base.model.gateways.StoreGateway;
import co.com.base.usecase.BaseUseCase;
import reactor.core.publisher.Mono;

public class CreateStoreUseCase extends BaseUseCase {

    private final StoreGateway gateway;

    public CreateStoreUseCase(StoreGateway gateway){
        this.validateNotNull(gateway, "Gateway no puede ser nulo");
        this.gateway = gateway;
    }

    public Mono<Store> execute(Store store){
        this.validateNotNull(store, "Los datos de la tienda no pueden ser nulos");
        return gateway.create(store);
    }
     
}
