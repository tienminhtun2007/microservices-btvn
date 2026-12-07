package org.example.productservice.models.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ProductEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "sku", unique = true)
    private String sku;

    @Column(name = "import_price")
    private Double importPrice;

    @Column(name = "sell_price")
    private Double sellPrice;

    @Column(name = "stock_quantity")
    private Integer stockQuantity;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
