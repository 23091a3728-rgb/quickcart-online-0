package com.quickcart.repository;

import com.quickcart.entity.Order;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface OrderRepository extends JpaRepository<Order, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE) Optional<Order> findWithLockById(Long id);
    List<Order> findByCustomerIdOrderByCreatedAtDesc(Long id);
    List<Order> findByShopIdOrderByCreatedAtDesc(Long id);
    List<Order> findByEmployeeIdOrderByCreatedAtDesc(Long id);
    List<Order> findByShopOwnerIdOrderByCreatedAtDesc(Long ownerId);
}
