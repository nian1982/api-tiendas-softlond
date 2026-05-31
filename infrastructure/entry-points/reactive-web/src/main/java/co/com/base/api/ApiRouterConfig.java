package co.com.base.api;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;
import static org.springframework.web.reactive.function.server.RequestPredicates.DELETE;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.PATCH;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RequestPredicates.PUT;

@Configuration
public class ApiRouterConfig {

    private final ProductHandler productHandler;
    private final StoreHandler storeHandler;
    private final AuthHandler authHandler;

    public ApiRouterConfig(ProductHandler productHandler, StoreHandler storeHandler, AuthHandler authHandler){
        this.productHandler = productHandler;
        this.storeHandler = storeHandler;
        this.authHandler = authHandler;
    }

    @Bean
    public RouterFunction<ServerResponse> apiRoutes() {
        return RouterFunctions.route(GET("/auth/me"), authHandler::me)
                .andRoute(GET("/products/search"), productHandler::search)
                .andRoute(GET("/products"), productHandler::list)
                .andRoute(GET("/products/all"), productHandler::listAll)
                .andRoute(POST("/products"), productHandler::create)
                .andRoute(GET("/products/{id}"), productHandler::get)
                .andRoute(PUT("/products/{id}"), productHandler::update)
                .andRoute(DELETE("/products/{id}"), productHandler::delete)
                .andRoute(PATCH("/products/{id}/reactivate"), productHandler::reactivate)
                .andRoute(GET("/stores"), storeHandler::list)
                .andRoute(GET("/stores/all"), storeHandler::listAll)
                .andRoute(POST("/stores"), storeHandler::create)
                .andRoute(GET("/stores/{id}"), storeHandler::get)
                .andRoute(PUT("/stores/{id}"), storeHandler::update)
                .andRoute(DELETE("/stores/{id}"), storeHandler::delete)
                .andRoute(PATCH("/stores/{id}/reactivate"), storeHandler::reactivate)
                .andRoute(GET("/stores/{id}/products"), storeHandler::findProductsByStore);
    }

}
