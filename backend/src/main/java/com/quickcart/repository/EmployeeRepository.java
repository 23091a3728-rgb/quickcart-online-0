package com.quickcart.repository;

import com.quickcart.entity.Employee;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    boolean existsByPhone(String phone);
    List<Employee> findByShopId(Long shopId);
    Optional<Employee> findByPhone(String phone);
    List<Employee> findByShopOwnerId(Long ownerId);
}
