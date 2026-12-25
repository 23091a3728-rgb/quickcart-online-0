package com.quickcart.repository;

import com.quickcart.entity.Cart;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface CartRepository extends JpaRepository<Cart, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE) Optional<Cart> findWithLockByCustomerId(Long customerId);
    Optional<Cart> findByCustomerId(Long customerId);
}
