package co.com.base.model.gateways;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface BaseGateway<T, ID> {

    Flux<T> list();

    Mono<T> create(T entity);

    Mono<T> read(ID id);

    Mono<T> update(T entity);

    Mono<Void> delete(ID id);

}
