package co.com.base.api;

import java.util.List;

import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import co.com.base.api.dto.PageResponse;
import co.com.base.api.dto.ProductResponse;
import co.com.base.api.dto.StoreRequest;
import co.com.base.api.dto.StoreResponse;
import co.com.base.model.Store;
import co.com.base.model.gateways.ProductGateway;
import co.com.base.model.gateways.StoreGateway;
import co.com.base.usecase.store.CreateStoreUseCase;
import co.com.base.usecase.store.DeleteStoreUseCase;
import co.com.base.usecase.store.ListStoreUseCase;
import co.com.base.usecase.store.UpdateStoreUseCase;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class StoreHandler extends BaseHandler {

    private static final int MAX_PAGE_SIZE = 10000;

    private final CreateStoreUseCase createStoreUseCase;
    private final ListStoreUseCase listStoreUseCase;
    private final UpdateStoreUseCase updateStoreUseCase;
    private final DeleteStoreUseCase deleteStoreUseCase;
    private final ProductGateway productGateway;
    private final StoreGateway storeGateway;

    public StoreHandler(CreateStoreUseCase createStoreUseCase, ListStoreUseCase listStoreUseCase,
            UpdateStoreUseCase updateStoreUseCase, DeleteStoreUseCase deleteStoreUseCase,
            ProductGateway productGateway, StoreGateway storeGateway) {
        this.createStoreUseCase = createStoreUseCase;
        this.listStoreUseCase = listStoreUseCase;
        this.updateStoreUseCase = updateStoreUseCase;
        this.deleteStoreUseCase = deleteStoreUseCase;
        this.productGateway = productGateway;
        this.storeGateway = storeGateway;
    }

    public Mono<ServerResponse> create(ServerRequest request) {
        return request.bodyToMono(StoreRequest.class)
                .map(StoreRequest::toDomain)
                .flatMap(createStoreUseCase::execute)
                .map(StoreResponse::fromDomain)
                .flatMap(data -> handleCreated(request, data))
                .onErrorResume(e -> handleErrorResponse(request, e));
    }

    public Mono<ServerResponse> list(ServerRequest request) {
        int page = request.queryParam("page").map(Integer::parseInt).orElse(0);
        int size = request.queryParam("size").map(Integer::parseInt).orElse(20);
        String name = request.queryParam("name").orElse(null);
        boolean hasPagination = request.queryParam("page").isPresent() || request.queryParam("size").isPresent();

        if (!hasPagination) {
            return listStoreUseCase.list()
                    .map(StoreResponse::fromDomain)
                    .collectList()
                    .flatMap(data -> handleSuccess(request, data))
                    .onErrorResume(e -> handleErrorResponse(request, e));
        }

        Mono<List<StoreResponse>> content = listStoreUseCase.list(page, size, name, true)
                .map(StoreResponse::fromDomain)
                .collectList();
        Mono<Long> total = listStoreUseCase.count(name, true);

        return Mono.zip(content, total)
                .map(tuple -> PageResponse.of(tuple.getT1(), page, size, tuple.getT2()))
                .flatMap(data -> handleSuccess(request, data))
                .onErrorResume(e -> handleErrorResponse(request, e));
    }

    public Mono<ServerResponse> listAll(ServerRequest request) {
        int page = request.queryParam("page").map(Integer::parseInt).orElse(0);
        int size = request.queryParam("size").map(Integer::parseInt).orElse(20);
        String name = request.queryParam("name").orElse(null);
        boolean hasPagination = request.queryParam("page").isPresent() || request.queryParam("size").isPresent();

        if (!hasPagination) {
            return storeGateway.list(null, null, 0, MAX_PAGE_SIZE)
                    .map(StoreResponse::fromDomain)
                    .collectList()
                    .flatMap(data -> handleSuccess(request, data))
                    .onErrorResume(e -> handleErrorResponse(request, e));
        }

        Mono<List<StoreResponse>> content = listStoreUseCase.list(page, size, name, null)
                .map(StoreResponse::fromDomain)
                .collectList();
        Mono<Long> total = listStoreUseCase.count(name, null);

        return Mono.zip(content, total)
                .map(tuple -> PageResponse.of(tuple.getT1(), page, size, tuple.getT2()))
                .flatMap(data -> handleSuccess(request, data))
                .onErrorResume(e -> handleErrorResponse(request, e));
    }

    public Mono<ServerResponse> update(ServerRequest request) {
        String id = request.pathVariable("id");
        return request.bodyToMono(StoreRequest.class)
                .flatMap(req -> storeGateway.read(Long.parseLong(id))
                        .map(existing -> Store.builder()
                                .id(id)
                                .name(req.name())
                                .description(req.description())
                                .active(existing.active())
                                .build()))
                .flatMap(updateStoreUseCase::execute)
                .map(StoreResponse::fromDomain)
                .flatMap(data -> handleSuccess(request, data))
                .onErrorResume(e -> handleErrorResponse(request, e));
    }

    public Mono<ServerResponse> delete(ServerRequest request) {
        String id = request.pathVariable("id");
        return deleteStoreUseCase.execute(Long.parseLong(id))
                .then(handleNoContent(request))
                .onErrorResume(e -> handleErrorResponse(request, e));
    }

    public Mono<ServerResponse> get(ServerRequest request) {
        String id = request.pathVariable("id");
        return storeGateway.read(Long.parseLong(id))
                .map(StoreResponse::fromDomain)
                .flatMap(data -> handleSuccess(request, data))
                .switchIfEmpty(handleNotFound(request, "Tienda no encontrada con id: " + id))
                .onErrorResume(e -> handleErrorResponse(request, e));
    }

    public Mono<ServerResponse> reactivate(ServerRequest request) {
        String id = request.pathVariable("id");
        return storeGateway.reactivate(Long.parseLong(id))
                .map(StoreResponse::fromDomain)
                .flatMap(data -> handleSuccess(request, data))
                .onErrorResume(e -> handleErrorResponse(request, e));
    }

    public Mono<ServerResponse> findProductsByStore(ServerRequest request) {
        Long storeId = Long.parseLong(request.pathVariable("id"));
        int page = request.queryParam("page").map(Integer::parseInt).orElse(0);
        int size = request.queryParam("size").map(Integer::parseInt).orElse(20);
        String name = request.queryParam("name").orElse(null);
        boolean hasPagination = request.queryParam("page").isPresent() || request.queryParam("size").isPresent();

        if (!hasPagination) {
            return productGateway.list(null, storeId, true, 0, MAX_PAGE_SIZE)
                    .map(ProductResponse::fromDomain)
                    .collectList()
                    .flatMap(data -> handleSuccess(request, data))
                    .onErrorResume(e -> handleErrorResponse(request, e));
        }

        Mono<List<ProductResponse>> content = productGateway.list(name, storeId, true, page, size)
                .map(ProductResponse::fromDomain)
                .collectList();
        Mono<Long> total = productGateway.count(name, storeId, true);

        return Mono.zip(content, total)
                .map(tuple -> PageResponse.of(tuple.getT1(), page, size, tuple.getT2()))
                .flatMap(data -> handleSuccess(request, data))
                .onErrorResume(e -> handleErrorResponse(request, e));
    }

    private Mono<ServerResponse> handleErrorResponse(ServerRequest request, Throwable error) {
        if (error instanceof IllegalArgumentException) {
            return handleBadRequest(request, error.getMessage());
        }
        return handleInternalError(request, error);
    }
}
