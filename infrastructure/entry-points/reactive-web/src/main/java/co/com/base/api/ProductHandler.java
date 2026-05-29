package co.com.base.api;

import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import co.com.base.model.Product;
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

    

    @SuppressWarnings("unchecked")
    public Mono<ServerResponse> create(ServerRequest request) {
        return request.bodyToMono(Product.class)
                .flatMap(product -> this.createProductUseCase.execute(product))
                .flatMap(this::handleCreated)
                .onErrorResume(error -> handleErrorResponse((Throwable) error));
    }

    private Mono<ServerResponse> handleErrorResponse(Throwable throwable) {
        if (throwable instanceof IllegalArgumentException) {
            return this.handleBadRequest(throwable.getMessage());
        }
        return this.handleInternalError(throwable);
    }

    @SuppressWarnings("unchecked")
    public Mono<ServerResponse> list(ServerRequest request) {
        return listProductUseCase.list()
                .collectList()
                .flatMap(this::handleSuccess)
                .onErrorResume(error -> handleErrorResponse((Throwable) error));
    }

}
