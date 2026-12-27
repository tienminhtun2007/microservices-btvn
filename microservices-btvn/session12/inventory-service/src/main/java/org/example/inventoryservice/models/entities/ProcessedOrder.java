package org.example.inventoryservice.models.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "processed_orders")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ProcessedOrder {
    @Id
    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "result", nullable = false)
    private String result;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;
}
