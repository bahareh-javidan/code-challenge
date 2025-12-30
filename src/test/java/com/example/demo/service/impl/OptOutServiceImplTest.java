package com.example.demo.service.impl;

import com.example.demo.entity.MessageEntity;
import com.example.demo.entity.OptOutEntity;
import com.example.demo.enums.MessageStatus;
import com.example.demo.repository.MessageRepository;
import com.example.demo.repository.OptOutRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OptOutServiceImplTest {

    @Mock
    private OptOutRepository optOutRepository;

    @Mock
    private MessageRepository messageRepository;

    @InjectMocks
    private OptOutServiceImpl service;


    @Test
    void givenAlreadyOptedOutNumber_whenOptOut_thenNoActionTaken() {
        // Given
        String phone = "+15551234567";
        when(optOutRepository.existsByPhoneNumber(anyString())).thenReturn(true);

        // When
        service.optOut(phone);

        // Then
        verify(optOutRepository).existsByPhoneNumber(anyString());
        verify(optOutRepository, never()).save(any(OptOutEntity.class));
        verifyNoInteractions(messageRepository);
    }

    @Test
    void givenNotOptedOutNumberWithNoPendingMessages_whenOptOut_thenSaveOptOutRecordOnly() {
        // Given
        String phone = "+15551234567";
        when(optOutRepository.existsByPhoneNumber(anyString())).thenReturn(false);
        when(messageRepository.findByPhoneNumberAndCurrentStatus(anyString(), eq(MessageStatus.PENDING)))
                .thenReturn(List.of());

        // When
        service.optOut(phone);

        // Then
        ArgumentCaptor<OptOutEntity> optOutCaptor = ArgumentCaptor.forClass(OptOutEntity.class);
        verify(optOutRepository).save(optOutCaptor.capture());

        OptOutEntity saved = optOutCaptor.getValue();
        assertThat(saved.getPhoneNumber()).isEqualTo("15551234567"); // normalized
        assertThat(saved.getOptedOutAt()).isNotNull();

        verify(messageRepository).findByPhoneNumberAndCurrentStatus(anyString(), eq(MessageStatus.PENDING));
        verify(messageRepository, never()).saveAll(any());
    }

    @Test
    void givenNotOptedOutNumberWithPendingMessages_whenOptOut_thenBlockPendingMessages() {
        // Given
        String phone = "+15551234567";
        when(optOutRepository.existsByPhoneNumber(anyString())).thenReturn(false);

        MessageEntity msg1 = new MessageEntity();
        msg1.setId(1L);
        msg1.setCurrentStatus(MessageStatus.PENDING);
        MessageEntity msg2 = new MessageEntity();
        msg2.setId(2L);
        msg2.setCurrentStatus(MessageStatus.PENDING);

        when(messageRepository.findByPhoneNumberAndCurrentStatus(anyString(), eq(MessageStatus.PENDING)))
                .thenReturn(List.of(msg1, msg2));

        // When
        service.optOut(phone);

        // Then
        // Opt-out record saved
        verify(optOutRepository).save(any(OptOutEntity.class));

        // Pending messages blocked
        assertThat(msg1.getCurrentStatus()).isEqualTo(MessageStatus.BLOCKED);
        assertThat(msg2.getCurrentStatus()).isEqualTo(MessageStatus.BLOCKED);
        verify(messageRepository).saveAll(List.of(msg1, msg2));
    }

    // -------------------- isOptedOut() tests --------------------

    @Test
    void givenOptedOutNumber_whenIsOptedOut_thenReturnTrue() {
        // Given
        String phone = "+15551234567";
        when(optOutRepository.existsByPhoneNumber(anyString())).thenReturn(true);

        // When
        boolean result = service.isOptedOut(phone);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    void givenNotOptedOutNumber_whenIsOptedOut_thenReturnFalse() {
        // Given
        String phone = "+15551234567";
        when(optOutRepository.existsByPhoneNumber(anyString())).thenReturn(false);

        // When
        boolean result = service.isOptedOut(phone);

        // Then
        assertThat(result).isFalse();
    }
}
