package com.orderflow.notification_service.repository;

import com.orderflow.notification_service.entity.OrderUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderUserRepository extends JpaRepository<OrderUser,Long> {
}
