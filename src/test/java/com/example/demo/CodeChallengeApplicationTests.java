package com.example.demo;

import com.example.demo.controller.MessageController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class CodeChallengeApplicationTests {

    @Autowired
    private MessageController messageController;

    @Test
    void contextLoads() {
        assertThat(messageController).isNotNull();
    }

}
