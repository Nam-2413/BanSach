package com.lehoangnam.banhang.repository;

import com.lehoangnam.banhang.model.OrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository quản lý các truy vấn cho bảng chi tiết đơn hàng (order_details).
 * JpaRepository cung cấp sẵn các phương thức: save, delete, findById, findAll.
 */
@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {
    // Nếu sau này bạn muốn tìm tất cả sản phẩm của 1 đơn hàng cụ thể,
    // bạn có thể thêm hàm này:
    // List<OrderDetail> findByOrderId(Long orderId);
}