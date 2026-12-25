package com.orderflow.notification_service.dto;

import com.orderflow.notification_service.entity.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {

    private Long id;
    private Long orderId;
    private NotificationType type;
    private String message;
    private LocalDateTime createdAt;

}
