package co.com.base.api.dto;

import co.com.base.model.Store;

public record StoreResponse(
    String id,
    String name,
    String description,
    boolean active
) {
    public static StoreResponse fromDomain(Store store) {
        return new StoreResponse(
            store.id(),
            store.name(),
            store.description(),
            store.active()
        );
    }
}
