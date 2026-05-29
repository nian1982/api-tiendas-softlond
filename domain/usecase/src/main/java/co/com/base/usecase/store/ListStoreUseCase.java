package co.com.base.usecase.store;

import co.com.base.model.Store;
import co.com.base.model.gateways.StoreGateway;
import co.com.base.usecase.BaseUseCase;
import reactor.core.publisher.Flux;

public class ListStoreUseCase extends BaseUseCase {

    private final StoreGateway gateway;
    
    public ListStoreUseCase(StoreGateway gateway){
        this.validateNotNull(gateway, "Gateway no puede ser nulo");
        this.gateway = gateway;
    }

    public Flux<Store> list(){
        return gateway.list();
    }
}
