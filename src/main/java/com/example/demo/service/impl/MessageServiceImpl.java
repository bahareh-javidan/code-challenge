package com.example.demo.service.impl;

import com.example.demo.dto.CreateMessageRequestDTO;
import com.example.demo.dto.MessageResponseDTO;
import com.example.demo.dto.StatusHistoryDTO;
import com.example.demo.entity.MessageEntity;
import com.example.demo.enums.Carrier;
import com.example.demo.enums.MessageStatus;
import com.example.demo.exception.MessageNotFoundException;
import com.example.demo.mapper.MessageMapper;
import com.example.demo.repository.MessageRepository;
import com.example.demo.repository.MessageStatusHistoryRepository;
import com.example.demo.repository.OptOutRepository;
import com.example.demo.service.AfterCommitExecutor;
import com.example.demo.service.MessageStatusService;
import com.example.demo.service.message_processor.MessageQueue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

import static com.example.demo.utils.PhoneNumberUtils.normalize;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class MessageServiceImpl implements com.example.demo.service.MessageService {
    public static final String AU_PREFIX = "61";
    public static final String NZ_PREFIX = "64";
    private final MessageStatusService messageStatusService;
    private final MessageRepository messageRepository;
    private final OptOutRepository optOutRepository;
    private final MessageStatusHistoryRepository historyRepository;
    private final MessageMapper messageMapper;
    private final MessageQueue messageQueue;
    private final AfterCommitExecutor afterCommitExecutor;
    private final Queue<Carrier> auQueue = new ArrayDeque<>(List.of(Carrier.TELSTRA, Carrier.OPTUS));

    @Override
    public MessageResponseDTO createMessage(CreateMessageRequestDTO request) {

        String normalizedNumber = normalize(request.destinationNumber());
        log.info("Received request to create message for {} with content: {}", normalizedNumber, request.content());

        boolean optedOut = optOutRepository.existsByPhoneNumber(normalizedNumber);
        log.debug("Opt-out check for {}: {}", normalizedNumber, optedOut);

        Carrier carrier = routeCarrier(normalizedNumber);
        log.debug("Selected carrier for {}: {}", normalizedNumber, carrier);

        MessageStatus initialStatus = optedOut
                ? MessageStatus.BLOCKED
                : MessageStatus.PENDING;

        log.info("Initial status for {}: {}", normalizedNumber, initialStatus);

        MessageEntity entity = new MessageEntity();
        entity.setContent(request.content());
        entity.setPhoneNumber(normalizedNumber);
        entity.setCurrentStatus(initialStatus);
        entity.setFormat(request.format());
        entity.setCarrier(carrier);

        MessageEntity message = messageRepository.save(entity);
        log.info("Message saved: id={}, phone={}, status={}", message.getId(), normalizedNumber, initialStatus);

        messageStatusService.saveStatus(message, initialStatus);
        log.debug("Status history saved for message id={}", message.getId());

        if (initialStatus == MessageStatus.PENDING) {
            log.info("Publishing message {} to queue for delivery", message.getId());
            afterCommitExecutor.execute(() -> messageQueue.push(message));
        }
        MessageResponseDTO response = messageMapper.toDto(message);
        log.debug("Returning MessageResponseDTO: {}", response);
        return response;
    }

    public MessageResponseDTO getMessage(Long id) {
        log.info("Fetching message with id={}", id);

        MessageEntity message = messageRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Message with id={} not found", id);
                    return new MessageNotFoundException(id);
                });
        log.debug("Message found: {} - {}", message.getId(), message.getContent());

        List<StatusHistoryDTO> history = historyRepository.findByMessageIdOrderByTimestampAsc(id)
                .stream()
                .map(h -> new StatusHistoryDTO(h.getStatus().name(), h.getTimestamp()))
                .toList();

        log.debug("Status history for message id={}: {}", id, history);

        return new MessageResponseDTO(
                message.getId(),
                message.getContent(),
                message.getPhoneNumber(),
                message.getCurrentStatus().name(),
                message.getFormat().name(),
                message.getCarrier().name(),
                history
        );
    }

    private Carrier routeCarrier(String normalized) {
        if (normalized.startsWith(AU_PREFIX)) {
            return getAlternateAUCarrier();
        } else if (normalized.startsWith(NZ_PREFIX)) {
            return Carrier.SPARK;
        } else {
            return Carrier.GLOBAL;
        }
    }

    /**
     * Returns the next Australian carrier in a round-robin order by rotating the queue.
     * <p>Example queue rotation:</p>
     * <p>
     * Initial queue: [TELSTRA, OPTUS]
     * 1st call → returns TELSTRA, queue becomes [OPTUS, TELSTRA]
     * 2nd call → returns OPTUS, queue becomes [TELSTRA, OPTUS]
     * 3rd call → returns TELSTRA, queue becomes [OPTUS, TELSTRA]
     */
    private synchronized Carrier getAlternateAUCarrier() {
        Carrier carrier = auQueue.poll();
        auQueue.offer(carrier);
        return carrier;
    }
}
