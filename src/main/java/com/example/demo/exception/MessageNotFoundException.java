package com.example.demo.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class MessageNotFoundException extends RuntimeException {
    private final Long messageId;
}
