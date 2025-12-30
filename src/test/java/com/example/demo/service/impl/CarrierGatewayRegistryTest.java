package com.example.demo.service.impl;

import com.example.demo.configuration.CarrierConfig;
import com.example.demo.entity.MessageEntity;
import com.example.demo.enums.Carrier;
import com.example.demo.enums.MessageStatus;
import com.example.demo.service.message_processor.CarrierGatewayRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarrierGatewayRegistryTest {

    @Mock
    private CarrierConfig carrierConfig;

    private CarrierGatewayRegistry registry;

    private MessageEntity message;

    @BeforeEach
    void setUp() {
        registry = new CarrierGatewayRegistry(carrierConfig);

        message = new MessageEntity();
        message.setId(1L);
        message.setCarrier(Carrier.TELSTRA);
        message.setPhoneNumber("61412345678");
        message.setCurrentStatus(MessageStatus.PENDING);
    }

    @Test
    void givenCarrierConfigured_whenSendSucceeds_thenStatusIsDelivered() {
        // Given
        when(carrierConfig.getRules())
                .thenReturn(Map.of("TELSTRA", "http://telstra.test"));

        try (MockedStatic<ThreadLocalRandom> randomMock = mockStatic(ThreadLocalRandom.class)) {
            ThreadLocalRandom random = mock(ThreadLocalRandom.class);
            randomMock.when(ThreadLocalRandom::current).thenReturn(random);

            // Fail first attempt, succeed second
            when(random.nextInt(100))
                    .thenReturn(30) // fail (<50)
                    .thenReturn(70); // success (>=50)

            // When
            registry.send(message, status -> {
                // Then
                assertThat(status).isEqualTo(MessageStatus.DELIVERED);
                assertThat(message.getCurrentStatus()).isEqualTo(MessageStatus.DELIVERED);
            });
        }
    }

    @Test
    void givenCarrierConfigured_whenAllAttemptsFail_thenStatusIsFailed() {
        // Given
        when(carrierConfig.getRules()).thenReturn(Map.of("TELSTRA", "http://telstra.test"));

        try (MockedStatic<ThreadLocalRandom> randomMock = mockStatic(ThreadLocalRandom.class)) {
            ThreadLocalRandom random = mock(ThreadLocalRandom.class);
            randomMock.when(ThreadLocalRandom::current).thenReturn(random);

            // Always fail
            when(random.nextInt(100)).thenReturn(10, 20, 30);

            // When
            registry.send(message, status -> {
                // Then
                assertThat(status).isEqualTo(MessageStatus.FAILED);
                assertThat(message.getCurrentStatus()).isEqualTo(MessageStatus.FAILED);
            });
        }
    }

    @Test
    void givenCarrierNotConfigured_whenSendSucceeds_thenDeliveredViaGlobalCarrier() {
        // Given
        when(carrierConfig.getRules()).thenReturn(Map.of());

        try (MockedStatic<ThreadLocalRandom> randomMock = mockStatic(ThreadLocalRandom.class)) {
            ThreadLocalRandom random = mock(ThreadLocalRandom.class);
            randomMock.when(ThreadLocalRandom::current).thenReturn(random);

            // Immediate success
            when(random.nextInt(100)).thenReturn(80);

            // When
            registry.send(message, status -> {
                // Then
                assertThat(status).isEqualTo(MessageStatus.DELIVERED);
            });
        }
    }

    @Test
    void givenDeliverySucceedsOnFirstAttempt_whenSend_thenNoFurtherRetries() {
        // Given
        when(carrierConfig.getRules())
                .thenReturn(Map.of("TELSTRA", "http://telstra.test"));

        try (MockedStatic<ThreadLocalRandom> randomMock = mockStatic(ThreadLocalRandom.class)) {
            ThreadLocalRandom random = mock(ThreadLocalRandom.class);
            randomMock.when(ThreadLocalRandom::current).thenReturn(random);

            when(random.nextInt(100)).thenReturn(80); // success first try

            // When
            registry.send(message, status -> {
                // Then
                verify(random, times(1)).nextInt(100);
            });

        }
    }
}

