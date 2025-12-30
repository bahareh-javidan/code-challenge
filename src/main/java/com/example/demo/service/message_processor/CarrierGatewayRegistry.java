package com.example.demo.service.message_processor;

import com.example.demo.configuration.CarrierConfig;
import com.example.demo.entity.MessageEntity;
import com.example.demo.enums.MessageStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;

@Slf4j
@Service
@RequiredArgsConstructor
public class CarrierGatewayRegistry {
    private static final int MAX_RETRIES = 3;
    private final CarrierConfig config;

    /**
     * <p>This is used to simulate failure behavior in demos.
     * Each call is independent, like flipping a coin.</p>
     *
     * @return true or false at random (about 50% chance each)
     */
    private static boolean shouldSimulateFailure() {
        return ThreadLocalRandom.current().nextInt(100) < 50;
    }

    public void send(MessageEntity message, Consumer<MessageStatus> statusCallback) {
        String carrierName = message.getCarrier().name();

        if (config.getRules().containsKey(carrierName)) {
            String url = config.getRules().get(carrierName);
            log.info("Sending message id={} via carrier {} to URL={}",
                    message.getId(), carrierName, url);
        } else {
            log.warn("Carrier not found for phone number {}, sending message to global carrier.",
                    message.getPhoneNumber());
        }

        int attempts = 0;
        boolean delivered = false;

        while (attempts < MAX_RETRIES && !delivered) {
            attempts++;
            log.debug("Attempt {} to send message id={} via carrier {}", attempts, message.getId(), carrierName);

            if (shouldSimulateFailure()) {
                log.warn("Delivery failed for message id={} on attempt {}", message.getId(), attempts);
            } else {
                delivered = true;
                log.info("Message id={} delivered successfully on attempt {}", message.getId(), attempts);
            }
        }

        MessageStatus finalStatus;
        if (delivered) {
            finalStatus = MessageStatus.DELIVERED;
        } else {
            log.warn("Message id={} failed after {} attempts", message.getId(), MAX_RETRIES);
            finalStatus = MessageStatus.FAILED;
        }
        message.setCurrentStatus(finalStatus);
        statusCallback.accept(finalStatus);
    }

}

