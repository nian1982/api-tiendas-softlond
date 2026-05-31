package co.com.base.api;

import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import co.com.base.api.dto.ProductRequest;
import co.com.base.api.dto.ProductResponse;
import co.com.base.model.Product;
import co.com.base.model.gateways.ProductGateway;
import co.com.base.model.gateways.StoreGateway;
import co.com.base.usecase.product.CreateProductUseCase;
import co.com.base.usecase.product.DeleteProductUseCase;
import co.com.base.usecase.product.FindProductByNameUseCase;
import co.com.base.usecase.product.ListAllProductUseCase;
import co.com.base.usecase.product.ListProductUseCase;
import co.com.base.usecase.product.UpdateProductUseCase;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class ProductHandler extends BaseHandler {

    private final CreateProductUseCase createProductUseCase;
    private final ListProductUseCase listProductUseCase;
    private final ListAllProductUseCase listAllProductUseCase;
    private final UpdateProductUseCase updateProductUseCase;
    private final DeleteProductUseCase deleteProductUseCase;
    private final FindProductByNameUseCase findProductByNameUseCase;
    private final StoreGateway storeGateway;
    private final ProductGateway productGateway;

    public ProductHandler(CreateProductUseCase createProductUseCase, ListProductUseCase listProductUseCase,
            ListAllProductUseCase listAllProductUseCase, UpdateProductUseCase updateProductUseCase,
            DeleteProductUseCase deleteProductUseCase,
            FindProductByNameUseCase findProductByNameUseCase, StoreGateway storeGateway,
            ProductGateway productGateway) {
        this.createProductUseCase = createProductUseCase;
        this.listProductUseCase = listProductUseCase;
        this.listAllProductUseCase = listAllProductUseCase;
        this.updateProductUseCase = updateProductUseCase;
        this.deleteProductUseCase = deleteProductUseCase;
        this.findProductByNameUseCase = findProductByNameUseCase;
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
        return listProductUseCase.list()
                .map(ProductResponse::fromDomain)
                .collectList()
                .flatMap(data -> handleSuccess(request, data))
                .onErrorResume(e -> handleErrorResponse(request, e));
    }

    public Mono<ServerResponse> listAll(ServerRequest request) {
        return listAllProductUseCase.listAll()
                .map(ProductResponse::fromDomain)
                .collectList()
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

        Flux<ProductResponse> result;

        if (name != null && !name.isBlank()) {
            result = findProductByNameUseCase.findByName(name)
                    .map(ProductResponse::fromDomain);
        } else if (storeName != null && !storeName.isBlank()) {
            result = storeGateway.findByNameContaining(storeName)
                    .flatMap(store -> productGateway.findByStoreId(Long.parseLong(store.id())))
                    .map(ProductResponse::fromDomain);
        } else {
            return handleBadRequest(request, "Debe especificar 'name' o 'store' como parámetro de búsqueda");
        }

        return result.collectList()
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
