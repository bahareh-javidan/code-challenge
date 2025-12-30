package com.example.demo.service;

import com.example.demo.entity.MessageEntity;
import com.example.demo.enums.MessageStatus;

public interface MessageStatusService {
    void saveStatus(MessageEntity message, MessageStatus newStatus);

    void updateStatus(Long messageId, MessageStatus newStatus);

}
