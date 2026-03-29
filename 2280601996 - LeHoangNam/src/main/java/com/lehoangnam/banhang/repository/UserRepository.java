package com.lehoangnam.banhang.repository;

import com.lehoangnam.banhang.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);
    User findByEmail(String email); // Thêm dòng này để tìm kiếm bằng Email
}