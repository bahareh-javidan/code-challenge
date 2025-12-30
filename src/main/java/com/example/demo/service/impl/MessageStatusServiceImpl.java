package com.example.demo.service.impl;

import com.example.demo.entity.MessageEntity;
import com.example.demo.entity.MessageStatusHistoryEntity;
import com.example.demo.enums.MessageStatus;
import com.example.demo.exception.MessageNotFoundException;
import com.example.demo.repository.MessageRepository;
import com.example.demo.repository.MessageStatusHistoryRepository;
import com.example.demo.service.MessageStatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageStatusServiceImpl implements MessageStatusService {
    private final MessageRepository messageRepository;
    private final MessageStatusHistoryRepository historyRepository;

    /**
     * Updates the current status of a message and saves a corresponding status history record.
     */
    @Transactional
    public void updateStatus(Long messageId, MessageStatus newStatus) {
        log.info("Updating status for message id={} to: {}", messageId, newStatus);

        final MessageEntity message = getMessageEntity(messageId);

        MessageStatus oldStatus = message.getCurrentStatus();
        message.setCurrentStatus(newStatus);
        messageRepository.save(message);
        log.debug("Message id={} status changed from: {} to: {}", messageId, oldStatus, newStatus);

        MessageStatusHistoryEntity history = new MessageStatusHistoryEntity();
        history.setMessageId(message.getId());
        history.setStatus(newStatus);

        historyRepository.save(history);
        log.info("Status history persisted for message id={}: {}", messageId, newStatus);
    }

    /**
     * Persists a status history record for a message without updating its current status.
     */
    @Transactional()
    public void saveStatus(MessageEntity message, MessageStatus newStatus) {

        log.info("Persisting status {} for message id={}", newStatus, message.getId());
        MessageStatusHistoryEntity history = new MessageStatusHistoryEntity();
        history.setMessageId(message.getId());
        history.setStatus(newStatus);

        historyRepository.save(history);
        log.debug("Status {} saved to history for message id={}", newStatus, message);
    }

    private MessageEntity getMessageEntity(Long messageId) {
        return messageRepository.findById(messageId)
                .orElseThrow(() -> {
                    log.warn("Message with id={} not found while persisting status", messageId);
                    return new MessageNotFoundException(messageId);
                });
    }

}
