package com.lehoangnam.banhang.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data // Tự động tạo Getter/Setter nếu có dùng thư viện Lombok
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private Double price;
    private String image; // Lưu tên file ảnh (vd: iphone15.jpg)
    private String description;
    private String category; // Danh mục (ví dụ: Điện thoại, Laptop)
    private Integer discount; // Phần trăm giảm giá (ví dụ: 10, 20)

    //hàm giảm tiền 
    public Double getSalePrice() {
    if (this.discount == null || this.discount == 0) {
        return this.price;
    }
    return this.price * (1 - this.discount / 100.0);
    }
}