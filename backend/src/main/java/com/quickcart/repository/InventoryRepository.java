package com.quickcart.repository;

import com.quickcart.entity.Inventory;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE) Optional<Inventory> findWithLockByProductId(Long productId);
    Optional<Inventory> findByProductId(Long productId);
}
