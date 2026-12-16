package com.orderflow.repository;

import com.orderflow.entity.StockReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockReservationRepository extends JpaRepository<StockReservation,Long> {

    List<StockReservation> findByOrderId(Long orderId);

    boolean existsByOrderId(Long orderId);
}
