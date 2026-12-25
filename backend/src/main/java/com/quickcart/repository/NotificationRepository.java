package com.quickcart.repository;

import com.quickcart.entity.Notification;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByCustomerIdOrderByCreatedAtDesc(Long id);
    List<Notification> findByShopOwnerIdOrderByCreatedAtDesc(Long id);
}
