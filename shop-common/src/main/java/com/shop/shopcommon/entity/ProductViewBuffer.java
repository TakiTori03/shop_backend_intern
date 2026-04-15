package com.shop.shopcommon.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "product_view_buffers")
public class ProductViewBuffer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "viewed_at")
    private Instant viewedAt = Instant.now();

    /**
     * Cột này cực kỳ quan trọng.
     * Khi con Bot bắt đầu quét, nó sẽ Update batchId bằng một UUID
     * để "xác nhận chủ quyền" các dòng này trước khi tổng hợp.
     */
    @Column(name = "batch_id")
    private String batchId;

}
