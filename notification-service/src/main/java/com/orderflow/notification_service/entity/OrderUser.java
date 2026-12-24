package com.orderflow.notification_service.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "order_users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderUser {

    @Id
    private Long orderId;

    private Long userId;
}
