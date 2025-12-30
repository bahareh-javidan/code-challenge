package com.example.demo.service.message_processor;

import com.example.demo.entity.MessageEntity;
import com.example.demo.enums.MessageStatus;
import com.example.demo.service.MessageStatusService;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
@Slf4j
public class MessageWorker {
    private static final int TX_COMMIT_DELAY = 100;
    private final MessageQueue messageQueue;
    private final MessageStatusService statusService;
    private final CarrierGatewayRegistry gatewayRegistry;

    @PostConstruct
    public void startWorker() {
        new Thread(() -> {
            while (true) {
                try {
                    MessageEntity message = messageQueue.take(); // blocks until available
                    processMessage(message);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }).start();
    }

    private void processMessage(MessageEntity message) {
        boolean updated = false;

        while (!updated) {
            try {
                statusService.updateStatus(message.getId(), MessageStatus.SENT);
                gatewayRegistry.send(message, status -> statusService.updateStatus(message.getId(), status));

                updated = true;
            } catch (OptimisticLockingFailureException e) {
                try {
                    Thread.sleep(TX_COMMIT_DELAY); // small delay before retry
                } catch (InterruptedException ie) {
                    log.debug("Processing time delay simulated.");
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }
}

