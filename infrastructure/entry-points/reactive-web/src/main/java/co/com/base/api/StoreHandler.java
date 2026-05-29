package co.com.base.api;

import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import co.com.base.api.dto.StoreRequest;
import co.com.base.api.dto.StoreResponse;
import co.com.base.model.Store;
import co.com.base.usecase.store.CreateStoreUseCase;
import co.com.base.usecase.store.DeleteStoreUseCase;
import co.com.base.usecase.store.ListStoreUseCase;
import co.com.base.usecase.store.UpdateStoreUseCase;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class StoreHandler extends BaseHandler {

    private final CreateStoreUseCase createStoreUseCase;
    private final ListStoreUseCase listStoreUseCase;
    private final UpdateStoreUseCase updateStoreUseCase;
    private final DeleteStoreUseCase deleteStoreUseCase;

    public StoreHandler(CreateStoreUseCase createStoreUseCase, ListStoreUseCase listStoreUseCase,
            UpdateStoreUseCase updateStoreUseCase, DeleteStoreUseCase deleteStoreUseCase) {
        this.createStoreUseCase = createStoreUseCase;
        this.listStoreUseCase = listStoreUseCase;
        this.updateStoreUseCase = updateStoreUseCase;
        this.deleteStoreUseCase = deleteStoreUseCase;
    }

    public Mono<ServerResponse> create(ServerRequest request) {
        return request.bodyToMono(StoreRequest.class)
                .map(StoreRequest::toDomain)
                .flatMap(createStoreUseCase::execute)
                .map(StoreResponse::fromDomain)
                .flatMap(this::handleCreated)
                .onErrorResume(this::handleErrorResponse);
    }

    public Mono<ServerResponse> list(ServerRequest request) {
        return listStoreUseCase.list()
                .map(StoreResponse::fromDomain)
                .collectList()
                .flatMap(this::handleSuccess)
                .onErrorResume(this::handleErrorResponse);
    }

    public Mono<ServerResponse> update(ServerRequest request) {
        String id = request.pathVariable("id");
        return request.bodyToMono(StoreRequest.class)
                .map(req -> Store.builder()
                        .id(id)
                        .name(req.name())
                        .description(req.description())
                        .build())
                .flatMap(updateStoreUseCase::execute)
                .map(StoreResponse::fromDomain)
                .flatMap(this::handleSuccess)
                .onErrorResume(this::handleErrorResponse);
    }

    public Mono<ServerResponse> delete(ServerRequest request) {
        String id = request.pathVariable("id");
        return deleteStoreUseCase.execute(Long.parseLong(id))
                .then(this.handleNoContent())
                .onErrorResume(this::handleErrorResponse);
    }

    private Mono<ServerResponse> handleErrorResponse(Throwable error) {
        if (error instanceof IllegalArgumentException) {
            return this.handleBadRequest(error.getMessage());
        }
        return this.handleInternalError(error);
    }
}
