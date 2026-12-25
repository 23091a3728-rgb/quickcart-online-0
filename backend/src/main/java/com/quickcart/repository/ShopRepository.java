package com.quickcart.repository;

import com.quickcart.entity.Shop;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface ShopRepository extends JpaRepository<Shop, Long> {
    List<Shop> findByActiveTrue();
    List<Shop> findByNameContainingIgnoreCaseAndActiveTrue(String name);
    java.util.List<Shop> findByOwnerId(Long ownerId);
}
