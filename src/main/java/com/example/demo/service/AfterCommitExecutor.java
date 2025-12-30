package com.example.demo.service;

public interface AfterCommitExecutor {
    void execute(Runnable action);
}
