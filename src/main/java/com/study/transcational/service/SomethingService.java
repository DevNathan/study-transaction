package com.study.transcational.service;

import com.study.transcational.utils.CustomTransactionSynchronization;
import jakarta.transaction.Synchronization;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionSynchronizationUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class SomethingService {

    private void printContext(String label) {
        System.out.println("=== " + label + " ===");
        System.out.println("Thread      : " + Thread.currentThread().getName());
        System.out.println("Tx Active   : " + TransactionSynchronizationManager.isActualTransactionActive());
        System.out.println("Tx readOnly : " + TransactionSynchronizationManager.isCurrentTransactionReadOnly());
        System.out.println();
    }

    public void nonTransactionalMethod() {
        printContext("nonTransactionalMethod");
    }

    @Transactional(readOnly = true)
    public void transactionalMethod() {
        printContext("transactionalMethod (REQUIRED, readOnly = true)");
        innerMethod();
    }

    @Transactional
    public void innerMethod() {
        printContext("innerMethod (REQUIRED, same TX)");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void requiresNewMethod() {
        printContext("requiresNewMethod (REQUIRES_NEW, new TX)");
    }

    // ****** 새로운 스레드에서 실행해보는 테스트 ******
    public void runInNewThread() {
        printContext("Before creating new thread (main thread)");

        Thread t = new Thread(() -> {
            printContext("Inside new thread (NO TX)");
        });

        t.start();
        try {
            t.join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    // ****** 기존 스레드에서 TX 열고 → 새 스레드에서 TX 확인 ******
    @Transactional
    public void transactionalMethodThenNewThread() {
        printContext("transactionalMethodThenNewThread (main thread TX)");

        Thread t = new Thread(() -> {
            printContext("newThread inside transactionalMethodThenNewThread (TX 이어지나?)");
        });

        t.start();
        try {
            t.join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    @Transactional
    public void registerSynchronization() {
        log.info("TSM에 직접 넣기");

        TransactionSynchronizationManager.registerSynchronization(
                CustomTransactionSynchronization.builder("post-create")
                        .beforeCommit(readOnly -> log.info("도메인 최종 검증, readOnly={}", readOnly))
                        .afterCommit(() -> log.info("게시글 생성 완료 알림 발송"))
                        .afterCommit(() ->  log.info("게시글 생성완료"))
                        .afterRollback(() -> log.warn("게시글 생성 실패, 롤백 보정 작업"))
                        .afterAlways(() -> log.info("트랜잭션 종료 로그"))
                        .build()
        );

        log.info("트랜잭션 종료전");
    }
}
