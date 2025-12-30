package com.example.demo.service;

public interface OptOutService {
    void optOut(String phoneNumber);

    boolean isOptedOut(String phoneNumber);
}
