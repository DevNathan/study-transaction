package com.study.transcational.service.file;

import com.study.transcational.entity.FileEntity;
import com.study.transcational.repository.FileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileService {

    private final FileRepository fileRepository;
    private final FileWorkerService fileWorkerService;

    /**
     * - 각 파일은 REQUIRES_NEW로 독립 트랜잭션에서 실행되길 기대한다.
     * - 3번째에서 에러가 나도 나머지(1,2,4)는 커밋되길 바라는 상황.
     * - 예외는 개별 파일 단위에서만 소모하고 전체 배치는 계속 진행한다.
     * <p>
     * 그러나 self-invocation 때문에 실제로는 REQUIRES_NEW가 완전히 무시된다.
     */
    @Transactional
    public void saveAll(List<String> fileUrls) {
        log.info(">>> [saveAll] txActive={}, txName={}",
                TransactionSynchronizationManager.isActualTransactionActive(),
                TransactionSynchronizationManager.getCurrentTransactionName());

        for (String fileUrl : fileUrls) {
            log.info(">>> [saveAll] {} 저장 시도", fileUrl);
            saveOneInNewTx(fileUrl);
        }

        log.info(">>> [saveAll] 종료");
    }

    /**
     * 각 파일을 "새로운 트랜잭션"으로 처리하고 싶어서 REQUIRES_NEW를 건 상황.
     * 하지만 self-invocation이기 때문에 실제로는 같은 트랜잭션 안에서 실행된다.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveOneInNewTx(String fileUrl) {
        log.info(">>> [saveOneInNewTx] txActive={}, txName={}",
                TransactionSynchronizationManager.isActualTransactionActive(),
                TransactionSynchronizationManager.getCurrentTransactionName());

        FileEntity entity = new FileEntity();
        entity.setFileUrl(fileUrl);
        fileRepository.save(entity);

        if (fileUrl.equals("file3")) {
            log.warn(">>> [saveOneInNewTx] file3 저장 직후 의도적으로 예외 발생");
            throw new RuntimeException("3번째 파일 처리 중 예외");
        }

        log.info(">>> [saveOneInNewTx] 저장 완료 fileUrl={}", fileUrl);
    }

}
