package co.com.base.api;

import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import co.com.base.api.dto.ProductRequest;
import co.com.base.api.dto.ProductResponse;
import co.com.base.usecase.product.CreateProductUseCase;
import co.com.base.usecase.product.ListProductUseCase;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;


@Component
public class ProductHandler extends BaseHandler {

    private final CreateProductUseCase createProductUseCase;
    private final ListProductUseCase listProductUseCase;

    public ProductHandler(CreateProductUseCase createProductUseCase, ListProductUseCase listProductUseCase) {
        this.createProductUseCase = createProductUseCase;
        this.listProductUseCase = listProductUseCase;
    }

    public Mono<ServerResponse> create(ServerRequest request) {
        return request.bodyToMono(ProductRequest.class)
                .map(ProductRequest::toDomain)
                .flatMap(createProductUseCase::execute)
                .map(ProductResponse::fromDomain)
                .flatMap(this::handleCreated)
                .onErrorResume(this::handleErrorResponse);
    }

    public Mono<ServerResponse> list(ServerRequest request) {
        return listProductUseCase.list()
                .map(ProductResponse::fromDomain)
                .collectList()
                .flatMap(this::handleSuccess)
                .onErrorResume(this::handleErrorResponse);
    }

    private Mono<ServerResponse> handleErrorResponse(Throwable error) {
        if (error instanceof IllegalArgumentException) {
            return this.handleBadRequest(error.getMessage());
        }
        return this.handleInternalError(error);
    }

}
