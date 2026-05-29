package co.com.base.postgres.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("products")
public class ProductEntity implements Persistable<Long> {

    @Id
    private Long id;
    private String name;
    private String presentation;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private Long storeId;
    private Long brandId;
    private Long categorieId;
    private String createBy;
    private boolean active;
    private LocalDateTime createAt;
    private LocalDateTime updateAt;

    @Transient
    @Builder.Default
    private boolean isNew = true;
}
