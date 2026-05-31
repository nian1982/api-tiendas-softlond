package co.com.base.api.dto;

import co.com.base.model.Store;

public record StoreRequest(
    String name,
    String description
) {
    public Store toDomain() {
        return Store.builder()
                .name(name())
                .description(description())
                .active(true)
                .build();
    }
}
