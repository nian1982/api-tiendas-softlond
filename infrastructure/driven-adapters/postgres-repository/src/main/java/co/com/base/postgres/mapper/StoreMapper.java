package co.com.base.postgres.mapper;

import java.time.LocalDateTime;
import java.net.InetAddress;
import java.net.UnknownHostException;

import org.springframework.stereotype.Component;

import co.com.base.model.Store;
import co.com.base.postgres.entity.StoreEntity;

@Component
public class StoreMapper {

    public Store toDomain(StoreEntity entity) {
        if (entity == null) return null;

        return Store.builder()
            .id(entity.getId() != null ? String.valueOf(entity.getId()) : null)
            .name(entity.getName())
            .description(entity.getDescription())
            .active(entity.isActive())
            .createBy(entity.getCreateBy())
            .createAt(entity.getCreateAt())
            .upddateAt(entity.getUpdateAt())
            .build();
    }

    public StoreEntity toEntity(Store store) {
        if (store == null) return null;

        return StoreEntity.builder()
            .id(store.id() != null ? Long.parseLong(store.id()) : null)
            .name(store.name())
            .description(store.description())
            .createBy(getHostname())
            .active(true)
            .createAt(LocalDateTime.now())
            .build();
    }

    public StoreEntity toEntityForUpdate(Store store) {
        if (store == null) return null;

        return StoreEntity.builder()
            .id(store.id() != null ? Long.parseLong(store.id()) : null)
            .name(store.name())
            .description(store.description())
            .active(store.active())
            .updateAt(LocalDateTime.now())
            .build();
    }

    private String getHostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            return "unknown";
        }
    }
}
