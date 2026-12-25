package com.quickcart.repository;

import com.quickcart.entity.ShopOwner;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface ShopOwnerRepository extends JpaRepository<ShopOwner, Long> {
    boolean existsByPhone(String phone);
    Optional<ShopOwner> findByPhone(String phone);
}
