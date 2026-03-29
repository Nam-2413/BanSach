package com.lehoangnam.banhang.model;

import java.util.Date;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.Data;

@Entity
@Table(name = "orders")
@Data
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerName;
    private String phoneNumber;
    private String note;
    private Double totalAmount;
    
    @Temporal(TemporalType.TIMESTAMP)
    private Date orderDate = new Date(); // Khởi tạo ngày mặc định

    private Integer deleted = 0; // 0: Hiển thị, 1: Thùng rác

    private String cancelReason; // Thêm trường này

// Getter và Setter cho cancelReason
    public String getCancelReason() { return cancelReason; }
    public void setCancelReason(String cancelReason) { this.cancelReason = cancelReason; }
    // THÊM DÒNG NÀY ĐỂ HẾT LỖI Ở CONTROLLER
    private String status = "PENDING"; 

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderDetail> orderDetails;
}
