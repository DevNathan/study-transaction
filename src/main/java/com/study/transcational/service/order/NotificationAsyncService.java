package com.study.transcational.service.order;

import com.study.transcational.entity.order.Notification;
import com.study.transcational.entity.order.NotificationType;
import com.study.transcational.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationAsyncService {
    private final NotificationRepository notificationRepository;

    @Async
    @Transactional
    public void sendNotification(Long orderId, NotificationType type) {
        log.info(">>> [sendNotification] type={}, thread={}, txActive={}, txName={}",
                type,
                Thread.currentThread().getName(),
                TransactionSynchronizationManager.isActualTransactionActive(),
                TransactionSynchronizationManager.getCurrentTransactionName());

        Notification noti = new Notification();
        noti.setOrderId(orderId);
        noti.setType(type);
        noti.setMessage("주문 알림: type=" + type + ", orderId=" + orderId);

        notificationRepository.save(noti);

        // 예시용: ADMIN_SLACK 에서는 일부러 에러를 던져본다.
        if (type == NotificationType.ADMIN_SLACK) {
            log.warn(">>> [sendNotification] ADMIN_SLACK 알림에서 예외 발생");
            throw new RuntimeException("슬랙 알림 전송 실패");
        }

        log.info(">>> [sendNotification] 알림 저장 완료 type={}, orderId={}", type, orderId);
    }
}
