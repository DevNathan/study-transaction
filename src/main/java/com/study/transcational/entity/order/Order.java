package com.study.transcational.entity.order;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "orders")
@Data
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userEmail;

    private int amount;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;
}
