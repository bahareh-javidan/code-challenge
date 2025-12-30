package com.example.demo.service.impl;

import com.example.demo.entity.MessageEntity;
import com.example.demo.entity.OptOutEntity;
import com.example.demo.enums.MessageStatus;
import com.example.demo.repository.MessageRepository;
import com.example.demo.repository.OptOutRepository;
import com.example.demo.service.OptOutService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static com.example.demo.utils.PhoneNumberUtils.normalize;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class OptOutServiceImpl implements OptOutService {
    private final OptOutRepository optOutRepository;
    private final MessageRepository messageRepository;

    /**
     * Opt-out a phone number.
     * Assumption: all pending messages will be blocked immediately.
     */
    public void optOut(String phoneNumber) {
        String normalizedNumber = normalize(phoneNumber);
        log.info("Processing opt-out request for phone number {}", normalizedNumber);

        boolean exists = optOutRepository.existsByPhoneNumber(normalizedNumber);
        if (exists) {
            log.info("Phone number {} is already opted out, no action taken", normalizedNumber);
            return;
        }

        OptOutEntity optOut = new OptOutEntity();
        optOut.setPhoneNumber(normalizedNumber);
        optOut.setOptedOutAt(LocalDateTime.now());
        optOutRepository.save(optOut);
        log.info("Opt-out record created for phone number {}", normalizedNumber);

        List<MessageEntity> pendingMessages = messageRepository
                .findByPhoneNumberAndCurrentStatus(phoneNumber, MessageStatus.PENDING);

        if (pendingMessages.isEmpty()) {
            log.info("No pending messages found for phone number {}", normalizedNumber);
        } else {
            log.info("Found {} pending message(s) for phone number {}, marking as BLOCKED",
                    pendingMessages.size(), normalizedNumber);

            pendingMessages.forEach(msg -> msg.setCurrentStatus(MessageStatus.BLOCKED));
            messageRepository.saveAll(pendingMessages);
            log.info("Pending messages blocked for phone number {}: {}",
                    normalizedNumber,
                    pendingMessages.stream().map(MessageEntity::getId).toList());
        }
    }

    /**
     * Check if a phone number is opted out.
     */
    public boolean isOptedOut(String phoneNumber) {
        String normalizedNumber = normalize(phoneNumber);
        log.info("Processing opt-out status for phone number {}", normalizedNumber);

        return optOutRepository.existsByPhoneNumber(normalizedNumber);
    }
}
