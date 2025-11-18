package com.study.transcational.entity.order;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.transaction.TransactionManager;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Entity
@Table(name = "notification")
@Data
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 물리적 FK는 피하되 논리적 참조 유지
    private Long orderId;

    @Enumerated(EnumType.STRING)
    private NotificationType type;



    private String message;
}
