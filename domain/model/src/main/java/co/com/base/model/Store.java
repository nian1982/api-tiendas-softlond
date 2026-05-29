package co.com.base.model;

import java.time.LocalDateTime;

import lombok.Builder;

@Builder
public record Store(
    String id,
    String name,
    String description,
    boolean active,
    String createBy,
    LocalDateTime createAt,
    LocalDateTime upddateAt) {
}
