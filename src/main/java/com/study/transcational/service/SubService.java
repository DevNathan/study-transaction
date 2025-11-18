package com.study.transcational.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubService {

    @Transactional(propagation = Propagation.REQUIRED)
    public void requiredTask() {
        System.out.println(">>> SubService.requiredTask() - REQUIRED");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void requiresNewTask() {
        System.out.println(">>> SubService.requiresNewTask() - REQUIRES_NEW");
    }
}
