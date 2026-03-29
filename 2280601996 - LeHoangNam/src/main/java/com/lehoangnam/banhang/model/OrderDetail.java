package com.lehoangnam.banhang.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "order_details")
@Data
public class OrderDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order; // Class Order phải tồn tại thì dòng này mới hết lỗi

    private String productName;
    private Integer quantity;
    private Double price;
}