package com.study.transcational.service;

import com.study.transcational.repository.FileRepository;
import com.study.transcational.service.file.FileService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class FileServiceSelfInvocationTest {

    @Autowired
    private FileService fileService;

    @Autowired
    private FileRepository fileRepository;

    @Test
    void selfInvocation_때문에_requiresNew가_무시되어_3번째도_커밋된다() {
        // given
        List<String> fileUrls = List.of(
                "file-1",
                "file-2",
                "file-3",
                "file-4"
        );

        // 초기 상태 클리어 (테스트 환경 가정)
        fileRepository.deleteAll();

        // when
        fileService.saveAll(fileUrls);

        // then
        long count = fileRepository.count();
        System.out.println(">>> 파일 row count = " + count);

        // 개발자의 '올바른 기대':
        // - 각 파일은 REQUIRES_NEW 트랜잭션으로 독립 실행
        // - 3번째 트랜잭션에서 예외 발생 → 그 트랜잭션만 롤백
        // - 배치는 계속 진행되므로 4번째는 정상 커밋
        //   → 기대 row: 1, 2, 4  → 기대 count = 3

        // 실제 동작(self-invocation):
        // - saveAll()의 단일 트랜잭션 안에서 모든 saveOneInNewTx가 실행됨
        // - 예외는 내부에서 catch → 롤백 트리거 안 됨
        // - 결국 1, 2, 3, 4가 모두 같은 트랜잭션 안에서 커밋됨
        //   → 실제 count = 4

        Assertions.assertEquals(4, count,
                "self-invocation으로 인해 REQUIRES_NEW가 적용되지 않아, 실패한 3번째까지 모두 커밋된다.");
    }
}
