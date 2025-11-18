package com.study.transcational.service.order;

import com.study.transcational.entity.order.NotificationType;
import com.study.transcational.entity.order.Order;
import com.study.transcational.entity.order.OrderStatus;
import com.study.transcational.repository.OrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final NotificationAsyncService notificationAsyncService;

    /**
     * - 주문 + 알림 전체가 하나의 "논리적 트랜잭션"처럼 동작하길 기대한 상황.
     */
    @Transactional
    public void placeOrder(String userEmail, int amount, boolean makeFailAfter) {
        log.info(">>> [placeOrder] thread={}, txActive={}, txName={}",
                Thread.currentThread().getName(),
                TransactionSynchronizationManager.isActualTransactionActive(),
                TransactionSynchronizationManager.getCurrentTransactionName());

        Order order = new Order();
        order.setUserEmail(userEmail);
        order.setAmount(amount);
        order.setStatus(OrderStatus.CREATED);

        orderRepository.save(order);

        // 주문이 생성되면 알림 3개 발행 (EMAIL, PUSH, ADMIN_SLACK)
        notificationAsyncService.sendNotification(order.getId(), NotificationType.EMAIL);
        notificationAsyncService.sendNotification(order.getId(), NotificationType.PUSH);
        notificationAsyncService.sendNotification(order.getId(), NotificationType.ADMIN_SLACK);

        // 주문 마지막에 실패 케이스 시뮬레이션
        if (makeFailAfter) {
            log.warn(">>> [placeOrder] 결제 게이트웨이 오류로 주문 전체 롤백");
            throw new RuntimeException("결제 실패로 인한 주문 롤백");
        }

        log.info(">>> [placeOrder] 메서드 정상 종료");
    }
}

