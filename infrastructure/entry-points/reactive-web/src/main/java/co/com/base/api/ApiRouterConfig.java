package co.com.base.api;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;

@Configuration
public class ApiRouterConfig {

    private final ProductHandler productHandler;

    public ApiRouterConfig(ProductHandler productHandler){
        this.productHandler = productHandler;
    }

    @Bean
    public RouterFunction<ServerResponse> apiRoutes() {
        return RouterFunctions.route(GET("/products"), productHandler::list)
                .andRoute(POST("/products"), productHandler::create);
    }

}
