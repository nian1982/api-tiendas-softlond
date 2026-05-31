package co.com.base.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.reactive.function.server.RouterFunctions;
import static org.springframework.web.reactive.function.server.RequestPredicates.DELETE;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RequestPredicates.PUT;

import co.com.base.api.dto.ProductRequest;
import co.com.base.api.dto.StoreRequest;
import co.com.base.model.Product;
import co.com.base.model.Store;
import co.com.base.model.gateways.ProductGateway;
import co.com.base.model.gateways.StoreGateway;
import co.com.base.usecase.product.CreateProductUseCase;
import co.com.base.usecase.product.DeleteProductUseCase;
import co.com.base.usecase.product.FindProductByNameUseCase;
import co.com.base.usecase.product.ListAllProductUseCase;
import co.com.base.usecase.product.ListProductUseCase;
import co.com.base.usecase.product.UpdateProductUseCase;
import co.com.base.usecase.store.CreateStoreUseCase;
import co.com.base.usecase.store.DeleteStoreUseCase;
import co.com.base.usecase.store.ListAllStoreUseCase;
import co.com.base.usecase.store.ListStoreUseCase;
import co.com.base.usecase.store.UpdateStoreUseCase;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@ExtendWith(MockitoExtension.class)
class ApiIntegrationTest {

    @Mock private ProductGateway productGateway;
    @Mock private StoreGateway storeGateway;

    private WebTestClient client;

    @BeforeEach
    void setUp() {
        var createProductUseCase = new CreateProductUseCase(productGateway);
        var listProductUseCase = new ListProductUseCase(productGateway);
        var listAllProductUseCase = new ListAllProductUseCase(productGateway);
        var updateProductUseCase = new UpdateProductUseCase(productGateway);
        var deleteProductUseCase = new DeleteProductUseCase(productGateway);
        var findProductByNameUseCase = new FindProductByNameUseCase(productGateway);

        var createStoreUseCase = new CreateStoreUseCase(storeGateway);
        var listStoreUseCase = new ListStoreUseCase(storeGateway);
        var listAllStoreUseCase = new ListAllStoreUseCase(storeGateway);
        var updateStoreUseCase = new UpdateStoreUseCase(storeGateway);
        var deleteStoreUseCase = new DeleteStoreUseCase(storeGateway);

        var productHandler = new ProductHandler(
                createProductUseCase, listProductUseCase, listAllProductUseCase,
                updateProductUseCase, deleteProductUseCase,
                findProductByNameUseCase, storeGateway, productGateway);

        var storeHandler = new StoreHandler(
                createStoreUseCase, listStoreUseCase, listAllStoreUseCase,
                updateStoreUseCase, deleteStoreUseCase,
                productGateway, storeGateway);

        RouterFunction<ServerResponse> router = RouterFunctions.route(GET("/products/search"), productHandler::search)
                .andRoute(GET("/products"), productHandler::list)
                .andRoute(GET("/products/all"), productHandler::listAll)
                .andRoute(POST("/products"), productHandler::create)
                .andRoute(GET("/products/{id}"), productHandler::get)
                .andRoute(PUT("/products/{id}"), productHandler::update)
                .andRoute(DELETE("/products/{id}"), productHandler::delete)
                .andRoute(GET("/stores"), storeHandler::list)
                .andRoute(GET("/stores/all"), storeHandler::listAll)
                .andRoute(POST("/stores"), storeHandler::create)
                .andRoute(GET("/stores/{id}"), storeHandler::get)
                .andRoute(PUT("/stores/{id}"), storeHandler::update)
                .andRoute(DELETE("/stores/{id}"), storeHandler::delete)
                .andRoute(GET("/stores/{id}/products"), storeHandler::findProductsByStore);

        client = WebTestClient.bindToRouterFunction(router).build();
    }

    // ===================== STORE TESTS =====================

    @Test
    @DisplayName("POST /stores → 201 Created")
    void createStore_ShouldReturn201() {
        var store = Store.builder().id("1").name("Test Store").description("Desc").active(true).build();
        when(storeGateway.create(any())).thenReturn(Mono.just(store));

        client.post().uri("/stores")
                .bodyValue(new StoreRequest("Test Store", "Desc"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.code").isEqualTo(201)
                .jsonPath("$.data.id").isEqualTo("1")
                .jsonPath("$.data.name").isEqualTo("Test Store")
                .jsonPath("$.data.description").isEqualTo("Desc");
    }

    @Test
    @DisplayName("GET /stores → 200 OK")
    void listStores_ShouldReturn200() {
        when(storeGateway.list()).thenReturn(Flux.just(
                Store.builder().id("1").name("Store 1").description("Desc 1").active(true).build(),
                Store.builder().id("2").name("Store 2").description("Desc 2").active(true).build()
        ));

        client.get().uri("/stores")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.code").isEqualTo(200)
                .jsonPath("$.data.length()").isEqualTo(2)
                .jsonPath("$.data[0].name").isEqualTo("Store 1");
    }

    @Test
    @DisplayName("PUT /stores/{id} → 200 OK")
    void updateStore_ShouldReturn200() {
        var existing = Store.builder().id("1").name("Old Store").description("Old Desc").active(true).build();
        var updated = Store.builder().id("1").name("Updated Store").description("New Desc").active(true).build();
        when(storeGateway.read(any())).thenReturn(Mono.just(existing));
        when(storeGateway.update(any())).thenReturn(Mono.just(updated));

        client.put().uri("/stores/1")
                .bodyValue(new StoreRequest("Updated Store", "New Desc"))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.code").isEqualTo(200)
                .jsonPath("$.data.id").isEqualTo("1")
                .jsonPath("$.data.name").isEqualTo("Updated Store");
    }

    @Test
    @DisplayName("DELETE /stores/{id} → 200 OK (no content)")
    void deleteStore_ShouldReturn200() {
        when(storeGateway.delete(any())).thenReturn(Mono.empty());

        client.delete().uri("/stores/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.code").isEqualTo(200)
                .jsonPath("$.data").isEmpty();
    }

    @Test
    @DisplayName("GET /stores/{id}/products → 200 OK (empty)")
    void findProductsByStore_ShouldReturn200() {
        when(productGateway.findByStoreId(any())).thenReturn(Flux.empty());

        client.get().uri("/stores/1/products")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.code").isEqualTo(200)
                .jsonPath("$.data.length()").isEqualTo(0);
    }

    @Test
    @DisplayName("GET /stores/{id} → 200 OK")
    void getStore_ShouldReturn200() {
        var store = Store.builder().id("1").name("Test Store").description("Desc").active(true).build();
        when(storeGateway.read(any())).thenReturn(Mono.just(store));

        client.get().uri("/stores/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.code").isEqualTo(200)
                .jsonPath("$.data.id").isEqualTo("1")
                .jsonPath("$.data.name").isEqualTo("Test Store");
    }

    @Test
    @DisplayName("GET /stores/{id} (not found) → 404")
    void getStore_NotFound_ShouldReturn404() {
        when(storeGateway.read(any())).thenReturn(Mono.empty());

        client.get().uri("/stores/999")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.code").isEqualTo(404);
    }

    // ===================== PRODUCT TESTS =====================

    @Test
    @DisplayName("POST /products → 201 Created")
    void createProduct_ShouldReturn201() {
        var product = Product.builder()
                .id("1").name("Laptop").presentation("Unidad")
                .desciption("Gaming laptop").price(new BigDecimal("1500.00"))
                .stock(10).storeId("1").active(true).build();
        when(productGateway.create(any())).thenReturn(Mono.just(product));

        client.post().uri("/products")
                .bodyValue(new ProductRequest("Laptop", "Unidad", "Gaming laptop",
                        new BigDecimal("1500.00"), 10, "1"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.code").isEqualTo(201)
                .jsonPath("$.data.id").isEqualTo("1")
                .jsonPath("$.data.name").isEqualTo("Laptop")
                .jsonPath("$.data.storeId").isEqualTo("1");
    }

    @Test
    @DisplayName("GET /products → 200 OK")
    void listProducts_ShouldReturn200() {
        when(productGateway.list()).thenReturn(Flux.just(
                Product.builder().id("1").name("Product 1").price(new BigDecimal("100")).active(true).build(),
                Product.builder().id("2").name("Product 2").price(new BigDecimal("200")).active(true).build()
        ));

        client.get().uri("/products")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.code").isEqualTo(200)
                .jsonPath("$.data.length()").isEqualTo(2);
    }

    @Test
    @DisplayName("GET /products/{id} → 200 OK")
    void getProduct_ShouldReturn200() {
        var product = Product.builder()
                .id("1").name("Laptop").price(new BigDecimal("1500")).active(true).build();
        when(productGateway.read(any())).thenReturn(Mono.just(product));

        client.get().uri("/products/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.code").isEqualTo(200)
                .jsonPath("$.data.id").isEqualTo("1")
                .jsonPath("$.data.name").isEqualTo("Laptop");
    }

    @Test
    @DisplayName("GET /products/{id} (not found) → 404")
    void getProduct_NotFound_ShouldReturn404() {
        when(productGateway.read(any())).thenReturn(Mono.empty());

        client.get().uri("/products/999")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.code").isEqualTo(404);
    }

    @Test
    @DisplayName("PUT /products/{id} → 200 OK")
    void updateProduct_ShouldReturn200() {
        var existing = Product.builder()
                .id("1").name("Old Laptop").presentation("Unidad")
                .desciption("Old").price(new BigDecimal("1500.00"))
                .stock(3).storeId("1").active(true).build();
        var updated = Product.builder()
                .id("1").name("Updated Laptop").presentation("Unidad")
                .desciption("Updated").price(new BigDecimal("1800.00"))
                .stock(5).storeId("1").active(true).build();
        when(productGateway.read(any())).thenReturn(Mono.just(existing));
        when(productGateway.update(any())).thenReturn(Mono.just(updated));

        client.put().uri("/products/1")
                .bodyValue(new ProductRequest("Updated Laptop", "Unidad", "Updated",
                        new BigDecimal("1800.00"), 5, "1"))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.code").isEqualTo(200)
                .jsonPath("$.data.id").isEqualTo("1")
                .jsonPath("$.data.name").isEqualTo("Updated Laptop");
    }

    @Test
    @DisplayName("DELETE /products/{id} → 200 OK (no content)")
    void deleteProduct_ShouldReturn200() {
        when(productGateway.delete(any())).thenReturn(Mono.empty());

        client.delete().uri("/products/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.code").isEqualTo(200)
                .jsonPath("$.data").isEmpty();
    }

    @Test
    @DisplayName("GET /products/search?name=xxx → 200 OK")
    void searchByName_ShouldReturn200() {
        when(productGateway.findByNameContaining(any())).thenReturn(Flux.just(
                Product.builder().id("1").name("Laptop Pro").price(new BigDecimal("1500")).active(true).build()
        ));

        client.get().uri("/products/search?name=Laptop")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.code").isEqualTo(200)
                .jsonPath("$.data.length()").isEqualTo(1)
                .jsonPath("$.data[0].name").isEqualTo("Laptop Pro");
    }

    @Test
    @DisplayName("GET /products/search?store=xxx → 200 OK")
    void searchByStore_ShouldReturn200() {
        var store = Store.builder().id("1").name("My Store").active(true).build();
        when(storeGateway.findByNameContaining(any())).thenReturn(Flux.just(store));
        when(productGateway.findByStoreId(any())).thenReturn(Flux.just(
                Product.builder().id("1").name("Product 1").price(new BigDecimal("100")).storeId("1").active(true).build()
        ));

        client.get().uri("/products/search?store=My Store")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.code").isEqualTo(200)
                .jsonPath("$.data.length()").isEqualTo(1)
                .jsonPath("$.data[0].storeId").isEqualTo("1");
    }

    @Test
    @DisplayName("GET /products/search (sin params) → 400 Bad Request")
    void searchWithoutParams_ShouldReturn400() {
        client.get().uri("/products/search")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.code").isEqualTo(400);
    }

    // ===================== NULL GATEWAY TESTS =====================

    @Test
    @DisplayName("CreateStoreUseCase with null gateway throws IllegalArgumentException")
    void createStoreUseCase_NullGateway_ShouldThrow() {
        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new CreateStoreUseCase(null));
    }

    @Test
    @DisplayName("CreateProductUseCase with null gateway throws IllegalArgumentException")
    void createProductUseCase_NullGateway_ShouldThrow() {
        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new CreateProductUseCase(null));
    }
}
