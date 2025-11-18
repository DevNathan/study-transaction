package com.study.transcational.contoller;

import com.study.transcational.service.file.FileService;
import com.study.transcational.service.SomethingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class TestRC {
    private final SomethingService somethingService;
    private final FileService fileService;

    @GetMapping("/test")
    public String test() {
        System.out.println("[1] === 기본 트랜잭션 동작 ===");
        somethingService.transactionalMethod();

        System.out.println("[2] === 스레드만 바뀐 경우 ===");
        somethingService.runInNewThread();

        System.out.println("[3] === 트랜잭션 안에서 새 스레드 생성 ===");
        somethingService.transactionalMethodThenNewThread();

        return "OK";
    }

    @GetMapping("/file")
    public String fileTest() {
        fileService.saveAll(List.of("file1", "file2", "file3", "file4"));

        return "OK";
    }

    @GetMapping("/tx")
    public String transactionalMethod() {
        somethingService.registerSynchronization();

        return "OK";
    }
}