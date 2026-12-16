package com.orderflow.service;

import com.orderflow.dto.ReserveItem;
import com.orderflow.dto.ReserveRequest;
import com.orderflow.entity.Product;
import com.orderflow.entity.ReservationStatus;
import com.orderflow.entity.StockReservation;
import com.orderflow.exception.InsufficientStockException;
import com.orderflow.exception.ResourceNotFoundException;
import com.orderflow.repository.ProductRepository;
import com.orderflow.repository.StockReservationRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StockService {

    private final ProductRepository productRepository;
    private final StockReservationRepository reservationRepository;

    @Transactional
    public void reserve(ReserveRequest request) {
        // Idempotency: this order already has a reservation, so do nothing
        if (reservationRepository.existsByOrderId(request.getOrderId())) {
            return;
        }

        // Always lock products in the same order to avoid deadlocks
        List<ReserveItem> items = request.getItems().stream()
                .sorted(Comparator.comparing(ReserveItem::getProductId))
                .toList();

        for (ReserveItem item : items) {
            Product product = productRepository.findByIdForUpdate(item.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found with id " + item.getProductId()));

            if (product.getStock() < item.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for product " + product.getId()
                                + ": requested " + item.getQuantity()
                                + ", available " + product.getStock());
            }

            product.setStock(product.getStock() - item.getQuantity());

            StockReservation reservation = new StockReservation();
            reservation.setOrderId(request.getOrderId());
            reservation.setProductId(product.getId());
            reservation.setQuantity(item.getQuantity());
            reservation.setStatus(ReservationStatus.RESERVED);
            reservation.setCreatedAt(LocalDateTime.now());
            reservationRepository.save(reservation);
        }
    }

    @Transactional
    public void release(Long orderId) {
        List<StockReservation> reservations = reservationRepository.findByOrderId(orderId);
        for (StockReservation reservation : reservations) {
            if (reservation.getStatus() != ReservationStatus.RESERVED) {
                continue;
            }
            Product product = productRepository.findByIdForUpdate(reservation.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found with id " + reservation.getProductId()));
            product.setStock(product.getStock() + reservation.getQuantity());
            reservation.setStatus(ReservationStatus.RELEASED);
        }
    }

    @Transactional
    public void confirm(Long orderId) {
        List<StockReservation> reservations = reservationRepository.findByOrderId(orderId);
        for (StockReservation reservation : reservations) {
            if (reservation.getStatus() == ReservationStatus.RESERVED) {
                reservation.setStatus(ReservationStatus.CONFIRMED);
            }
        }
    }
}
