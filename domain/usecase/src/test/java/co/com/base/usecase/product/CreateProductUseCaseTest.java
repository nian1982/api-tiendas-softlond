package co.com.base.usecase.product;

import co.com.base.model.Product;
import co.com.base.model.gateways.ProductGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateProductUseCaseTest {

    @Mock
    private ProductGateway productGateway;

    private CreateProductUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CreateProductUseCase(productGateway);
    }

    @Test
    @DisplayName("Should throw exception when product is null")
    void execute_ShouldThrowException_WhenProductIsNull() {
        try {
            useCase.execute(null);
            fail("Should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("Datos del producto no pueden ser nulos", e.getMessage());
        }
    }

    @Test
    @DisplayName("Should create product successfully when data is valid")
    void execute_ShouldCreateProduct_WhenDataIsValid() {
        Product product = new Product("123", "Test Product", "Box", "Description", 
                new BigDecimal("320.00"), 5, "1", "2", null, true);
        
        Product createdProduct = new Product("123", "Test Product", "Box", "Description", 
                new BigDecimal("320.00"), 10, "1", "2", null, true);
        
        when(productGateway.create(any(Product.class))).thenReturn(Mono.just(createdProduct));
        
        StepVerifier.create(useCase.execute(product))
            .expectNextMatches(p -> "123".equals(p.id()))
            .verifyComplete();
    }
}
