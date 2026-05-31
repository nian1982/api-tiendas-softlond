package co.com.base.usecase.product;

import co.com.base.model.Product;
import co.com.base.model.gateways.ProductGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListProductUseCaseTest {

    @Mock
    private ProductGateway productGateway;

    private ListProductUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ListProductUseCase(productGateway);
    }

    @Test
    @DisplayName("Should return empty flux when no products exist")
    void list_ShouldReturnEmptyFlux_WhenNoProducts() {
        when(productGateway.list()).thenReturn(Flux.empty());
        
        StepVerifier.create(useCase.list())
            .verifyComplete();
    }

    @Test
    @DisplayName("Should return products when they exist")
    void list_ShouldReturnProducts_WhenProductsExist() {
        Product product1 = new Product("1", "Product 1", "Box", "Desc", new BigDecimal("100"), 10, "1", "1", null, true);
        Product product2 = new Product("2", "Product 2", "Box", "Desc", new BigDecimal("200"), 10, "2", "2", null, true);
        
        when(productGateway.list()).thenReturn(Flux.just(product1, product2));
        
        StepVerifier.create(useCase.list())
            .expectNext(product1)
            .expectNext(product2)
            .verifyComplete();
    }
}
