package co.com.base.appservice;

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
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public CreateProductUseCase createProductUseCase(ProductGateway productGateway) {
        return new CreateProductUseCase(productGateway);
    }

    @Bean
    public ListProductUseCase listProductUseCase(ProductGateway productGateway) {
        return new ListProductUseCase(productGateway);
    }

    @Bean
    public UpdateProductUseCase updateProductUseCase(ProductGateway productGateway) {
        return new UpdateProductUseCase(productGateway);
    }

    @Bean
    public DeleteProductUseCase deleteProductUseCase(ProductGateway productGateway) {
        return new DeleteProductUseCase(productGateway);
    }

    @Bean
    public FindProductByNameUseCase findProductByNameUseCase(ProductGateway productGateway) {
        return new FindProductByNameUseCase(productGateway);
    }

    @Bean
    public ListAllProductUseCase listAllProductUseCase(ProductGateway productGateway) {
        return new ListAllProductUseCase(productGateway);
    }

    @Bean
    public CreateStoreUseCase createStoreUseCase(StoreGateway storeGateway) {
        return new CreateStoreUseCase(storeGateway);
    }

    @Bean
    public ListStoreUseCase listStoreUseCase(StoreGateway storeGateway) {
        return new ListStoreUseCase(storeGateway);
    }

    @Bean
    public UpdateStoreUseCase updateStoreUseCase(StoreGateway storeGateway) {
        return new UpdateStoreUseCase(storeGateway);
    }

    @Bean
    public DeleteStoreUseCase deleteStoreUseCase(StoreGateway storeGateway) {
        return new DeleteStoreUseCase(storeGateway);
    }

    @Bean
    public ListAllStoreUseCase listAllStoreUseCase(StoreGateway storeGateway) {
        return new ListAllStoreUseCase(storeGateway);
    }
}
