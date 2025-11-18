package com.study.transcational.utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.transaction.support.TransactionSynchronization;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.IntConsumer;

@Slf4j
@RequiredArgsConstructor
public class CustomTransactionSynchronization implements TransactionSynchronization {

    @FunctionalInterface
    public interface BeforeCommitCallback {
        void run(boolean readOnly);
    }

    @FunctionalInterface
    public interface AfterCompletionCallback {
        void run(int status);
    }

    private final String name;
    private final int order;

    private final List<BeforeCommitCallback> beforeCommitCallbacks;
    private final List<Runnable> beforeCompletionCallbacks;
    private final List<Runnable> afterCommitCallbacks;
    private final List<AfterCompletionCallback> afterCompletionCallbacks;

    @Override
    public int getOrder() {
        return this.order;
    }

    @Override
    public void beforeCommit(boolean readOnly) {
        for (BeforeCommitCallback callback : beforeCommitCallbacks) {
            try {
                callback.run(readOnly);
            } catch (RuntimeException ex) {
                log.error("[{}] beforeCommit callback 실패", name, ex);
                throw ex;
            }
        }
    }

    @Override
    public void beforeCompletion() {
        for (Runnable callback : beforeCompletionCallbacks) {
            try {
                callback.run();
            } catch (RuntimeException ex) {
                log.warn("[{}] beforeCompletion callback에서 예외 발생", name, ex);
            }
        }
    }

    @Override
    public void afterCommit() {
        for (Runnable callback : afterCommitCallbacks) {
            try {
                callback.run();
            } catch (RuntimeException ex) {
                log.error("[{}] afterCommit callback 실패", name, ex);
                throw ex;
            }
        }
    }

    @Override
    public void afterCompletion(int status) {
        for (AfterCompletionCallback callback : afterCompletionCallbacks) {
            try {
                callback.run(status);
            } catch (RuntimeException ex) {
                log.warn("[{}] afterCompletion callback에서 예외 발생. status={}",
                        name, status, ex);
            }
        }
    }

    public static Builder builder(String name) {
        return new Builder(name);
    }

    public static class Builder {

        private final String name;

        private int order = Ordered.LOWEST_PRECEDENCE;

        private final List<BeforeCommitCallback> beforeCommitCallbacks = new ArrayList<>();
        private final List<Runnable> beforeCompletionCallbacks = new ArrayList<>();
        private final List<Runnable> afterCommitCallbacks = new ArrayList<>();
        private final List<AfterCompletionCallback> afterCompletionCallbacks = new ArrayList<>();

        private Builder(String name) {
            this.name = name;
        }

        /**
         * beforeCommit(boolean readOnly) 단계에 콜백 추가
         */
        public Builder beforeCommit(BeforeCommitCallback callback) {
            this.beforeCommitCallbacks.add(Objects.requireNonNull(callback));
            return this;
        }

        /**
         * beforeCommit에 readOnly를 신경쓰고 싶지 않을 때 Runnable로도 등록 가능
         */
        public Builder beforeCommit(Runnable runnable) {
            Objects.requireNonNull(runnable);
            return beforeCommit(readOnly -> runnable.run());
        }

        /**
         * beforeCompletion 단계에 콜백 추가 (커밋/롤백 공통 마지막 정리 단계)
         */
        public Builder beforeCompletion(Runnable callback) {
            this.beforeCompletionCallbacks.add(Objects.requireNonNull(callback));
            return this;
        }

        /**
         * afterCommit 단계에 콜백 추가 (커밋 확정 이후)
         */
        public Builder afterCommit(Runnable callback) {
            this.afterCommitCallbacks.add(Objects.requireNonNull(callback));
            return this;
        }

        /**
         * afterCompletion 단계에 콜백 추가 (status 기반 공통 후처리)
         */
        public Builder afterCompletion(AfterCompletionCallback callback) {
            this.afterCompletionCallbacks.add(Objects.requireNonNull(callback));
            return this;
        }

        /**
         * afterCompletion을 단순 status 소비용 IntConsumer로도 등록 가능
         */
        public Builder afterCompletion(IntConsumer consumer) {
            Objects.requireNonNull(consumer);
            return afterCompletion((AfterCompletionCallback) consumer::accept);
        }

        /**
         * 롤백일 때만 실행되는 afterCompletion 콜백 sugar
         */
        public Builder afterRollback(Runnable callback) {
            Objects.requireNonNull(callback);
            return afterCompletion((AfterCompletionCallback) status -> {
                if (status == STATUS_ROLLED_BACK) {
                    callback.run();
                }
            });
        }

        /**
         * 커밋/롤백 결과와 상관 없이 항상 실행되는 afterCompletion sugar
         */
        public Builder afterAlways(Runnable callback) {
            Objects.requireNonNull(callback);
            return afterCompletion((AfterCompletionCallback) status -> callback.run());
        }

        /**
         * Ordered 우선순위 설정 (기본값: LOWEST_PRECEDENCE)
         */
        public Builder order(int order) {
            this.order = order;
            return this;
        }

        public CustomTransactionSynchronization build() {
            return new CustomTransactionSynchronization(
                    this.name,
                    this.order,
                    new ArrayList<>(beforeCommitCallbacks),
                    new ArrayList<>(beforeCompletionCallbacks),
                    new ArrayList<>(afterCommitCallbacks),
                    new ArrayList<>(afterCompletionCallbacks)
            );
        }
    }
}
