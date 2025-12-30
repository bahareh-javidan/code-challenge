package com.example.demo.service.message_processor;

import com.example.demo.entity.MessageEntity;
import org.springframework.stereotype.Service;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Service
public class MessageQueue {

    private final BlockingQueue<MessageEntity> queue = new LinkedBlockingQueue<>();

    public void push(MessageEntity message) {
        queue.offer(message);
    }

    public MessageEntity take() throws InterruptedException {
        return queue.take();
    }

}

