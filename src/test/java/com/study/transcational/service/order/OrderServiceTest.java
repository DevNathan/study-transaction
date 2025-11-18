package com.study.transcational.service.order;

import com.study.transcational.repository.NotificationRepository;
import com.study.transcational.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@Slf4j
@SpringBootTest
class OrderServiceTest {

    @Autowired
    OrderService orderService;
    @Autowired
    OrderRepository orderRepository;
    @Autowired
    NotificationRepository notificationRepository;

    @Test
    void async_알림_다중발행_트랜잭션_문제() throws Exception {
        // when
        try {
            orderService.placeOrder("user@example.com", 10000, true);
        } catch (RuntimeException e) {
            // 주문 실패 의도
        }

        // @Async 완료 기다리기 (대충 1초 정도)
        Thread.sleep(1000L);

        long orderCount = orderRepository.count();
        long notiCount = notificationRepository.count();

        log.info(">>> orderCount={}, notiCount={}", orderCount, notiCount);
    }
}
