package co.com.base.api;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;
import static org.springframework.web.reactive.function.server.RequestPredicates.DELETE;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RequestPredicates.PUT;

@Configuration
public class ApiRouterConfig {

    private final ProductHandler productHandler;
    private final StoreHandler storeHandler;

    public ApiRouterConfig(ProductHandler productHandler, StoreHandler storeHandler){
        this.productHandler = productHandler;
        this.storeHandler = storeHandler;
    }

    @Bean
    public RouterFunction<ServerResponse> apiRoutes() {
        return RouterFunctions.route(GET("/products/search"), productHandler::search)
                .andRoute(GET("/products"), productHandler::list)
                .andRoute(POST("/products"), productHandler::create)
                .andRoute(GET("/products/{id}"), productHandler::get)
                .andRoute(PUT("/products/{id}"), productHandler::update)
                .andRoute(DELETE("/products/{id}"), productHandler::delete)
                .andRoute(GET("/stores"), storeHandler::list)
                .andRoute(POST("/stores"), storeHandler::create)
                .andRoute(GET("/stores/{id}"), storeHandler::get)
                .andRoute(PUT("/stores/{id}"), storeHandler::update)
                .andRoute(DELETE("/stores/{id}"), storeHandler::delete)
                .andRoute(GET("/stores/{id}/products"), storeHandler::findProductsByStore);
    }

}
