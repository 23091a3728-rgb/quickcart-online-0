package com.quickcart.repository;

import com.quickcart.entity.PickupToken;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface PickupTokenRepository extends JpaRepository<PickupToken, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE) Optional<PickupToken> findWithLockByToken(String token);
    Optional<PickupToken> findByToken(String token);
    Optional<PickupToken> findByOrderId(Long orderId);
}
