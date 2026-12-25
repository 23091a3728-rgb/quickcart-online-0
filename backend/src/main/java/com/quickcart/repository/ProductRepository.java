package com.quickcart.repository;

import com.quickcart.entity.Product;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByShopIdAndActiveTrueAndNameContainingIgnoreCase(Long shopId, String name);
}
