package co.com.base.api;

import java.util.List;

import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import co.com.base.api.dto.PageResponse;
import co.com.base.api.dto.ProductRequest;
import co.com.base.api.dto.ProductResponse;
import co.com.base.model.Product;
import co.com.base.model.gateways.ProductGateway;
import co.com.base.model.gateways.StoreGateway;
import co.com.base.usecase.product.CreateProductUseCase;
import co.com.base.usecase.product.DeleteProductUseCase;
import co.com.base.usecase.product.ListProductUseCase;
import co.com.base.usecase.product.UpdateProductUseCase;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class ProductHandler extends BaseHandler {

    private static final int MAX_PAGE_SIZE = 10000;

    private final CreateProductUseCase createProductUseCase;
    private final ListProductUseCase listProductUseCase;
    private final UpdateProductUseCase updateProductUseCase;
    private final DeleteProductUseCase deleteProductUseCase;
    private final StoreGateway storeGateway;
    private final ProductGateway productGateway;

    public ProductHandler(CreateProductUseCase createProductUseCase, ListProductUseCase listProductUseCase,
            UpdateProductUseCase updateProductUseCase,
            DeleteProductUseCase deleteProductUseCase,
            StoreGateway storeGateway, ProductGateway productGateway) {
        this.createProductUseCase = createProductUseCase;
        this.listProductUseCase = listProductUseCase;
        this.updateProductUseCase = updateProductUseCase;
        this.deleteProductUseCase = deleteProductUseCase;
        this.storeGateway = storeGateway;
        this.productGateway = productGateway;
    }

    public Mono<ServerResponse> create(ServerRequest request) {
        return request.bodyToMono(ProductRequest.class)
                .map(ProductRequest::toDomain)
                .flatMap(createProductUseCase::execute)
                .map(ProductResponse::fromDomain)
                .flatMap(data -> handleCreated(request, data))
                .onErrorResume(e -> handleErrorResponse(request, e));
    }

    public Mono<ServerResponse> list(ServerRequest request) {
        int page = request.queryParam("page").map(Integer::parseInt).orElse(0);
        int size = request.queryParam("size").map(Integer::parseInt).orElse(20);
        String name = request.queryParam("name").orElse(null);
        boolean hasPagination = request.queryParam("page").isPresent() || request.queryParam("size").isPresent();

        if (!hasPagination) {
            return listProductUseCase.list()
                    .map(ProductResponse::fromDomain)
                    .collectList()
                    .flatMap(data -> handleSuccess(request, data))
                    .onErrorResume(e -> handleErrorResponse(request, e));
        }

        Mono<List<ProductResponse>> content = listProductUseCase.list(page, size, name, null, true)
                .map(ProductResponse::fromDomain)
                .collectList();
        Mono<Long> total = listProductUseCase.count(name, null, true);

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
            return productGateway.list(null, null, null, 0, MAX_PAGE_SIZE)
                    .map(ProductResponse::fromDomain)
                    .collectList()
                    .flatMap(data -> handleSuccess(request, data))
                    .onErrorResume(e -> handleErrorResponse(request, e));
        }

        Mono<List<ProductResponse>> content = listProductUseCase.list(page, size, name, null, null)
                .map(ProductResponse::fromDomain)
                .collectList();
        Mono<Long> total = listProductUseCase.count(name, null, null);

        return Mono.zip(content, total)
                .map(tuple -> PageResponse.of(tuple.getT1(), page, size, tuple.getT2()))
                .flatMap(data -> handleSuccess(request, data))
                .onErrorResume(e -> handleErrorResponse(request, e));
    }

    public Mono<ServerResponse> update(ServerRequest request) {
        String id = request.pathVariable("id");
        return request.bodyToMono(ProductRequest.class)
                .flatMap(req -> productGateway.read(Long.parseLong(id))
                        .map(existing -> Product.builder()
                                .id(id)
                                .name(req.name())
                                .presentation(req.presentation())
                                .desciption(req.description())
                                .price(req.price())
                                .stock(req.stock())
                                .storeId(req.storeId())
                                .active(existing.active())
                                .build()))
                .flatMap(updateProductUseCase::execute)
                .map(ProductResponse::fromDomain)
                .flatMap(data -> handleSuccess(request, data))
                .onErrorResume(e -> handleErrorResponse(request, e));
    }

    public Mono<ServerResponse> get(ServerRequest request) {
        String id = request.pathVariable("id");
        return productGateway.read(Long.parseLong(id))
                .map(ProductResponse::fromDomain)
                .flatMap(data -> handleSuccess(request, data))
                .switchIfEmpty(handleNotFound(request, "Producto no encontrado con id: " + id))
                .onErrorResume(e -> handleErrorResponse(request, e));
    }

    public Mono<ServerResponse> delete(ServerRequest request) {
        String id = request.pathVariable("id");
        return deleteProductUseCase.execute(Long.parseLong(id))
                .then(handleNoContent(request))
                .onErrorResume(e -> handleErrorResponse(request, e));
    }

    public Mono<ServerResponse> reactivate(ServerRequest request) {
        String id = request.pathVariable("id");
        return productGateway.reactivate(Long.parseLong(id))
                .map(ProductResponse::fromDomain)
                .flatMap(data -> handleSuccess(request, data))
                .onErrorResume(e -> handleErrorResponse(request, e));
    }

    public Mono<ServerResponse> search(ServerRequest request) {
        String name = request.queryParam("name").orElse(null);
        String storeName = request.queryParam("store").orElse(null);

        if (name != null && !name.isBlank()) {
            return productGateway.list(name, null, true, 0, MAX_PAGE_SIZE)
                    .map(ProductResponse::fromDomain)
                    .collectList()
                    .flatMap(data -> handleSuccess(request, data))
                    .onErrorResume(e -> handleErrorResponse(request, e));
        }

        if (storeName != null && !storeName.isBlank()) {
            return storeGateway.list(storeName, true, 0, MAX_PAGE_SIZE)
                    .flatMap(store -> productGateway.list(null, Long.parseLong(store.id()), true, 0, MAX_PAGE_SIZE))
                    .map(ProductResponse::fromDomain)
                    .collectList()
                    .flatMap(data -> handleSuccess(request, data))
                    .onErrorResume(e -> handleErrorResponse(request, e));
        }

        return handleBadRequest(request, "Debe especificar 'name' o 'store' como parámetro de búsqueda");
    }

    private Mono<ServerResponse> handleErrorResponse(ServerRequest request, Throwable error) {
        if (error instanceof IllegalArgumentException) {
            return handleBadRequest(request, error.getMessage());
        }
        return handleInternalError(request, error);
    }
}
