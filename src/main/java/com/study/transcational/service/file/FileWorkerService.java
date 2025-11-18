package com.study.transcational.service.file;

import com.study.transcational.entity.FileEntity;
import com.study.transcational.repository.FileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FileWorkerService {
    private final FileRepository fileRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveOneInNewTx(String fileUrl) {
        FileEntity entity = new FileEntity();
        entity.setFileUrl(fileUrl);
        fileRepository.save(entity);

        if (fileUrl.equals("file3")) {
            throw new RuntimeException("3번째 파일 처리 중 예외");
        }
    }
}