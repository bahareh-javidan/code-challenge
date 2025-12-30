package com.example.demo.service.impl;

import com.example.demo.entity.MessageEntity;
import com.example.demo.entity.MessageStatusHistoryEntity;
import com.example.demo.enums.MessageStatus;
import com.example.demo.exception.MessageNotFoundException;
import com.example.demo.repository.MessageRepository;
import com.example.demo.repository.MessageStatusHistoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageStatusServiceImplTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private MessageStatusHistoryRepository historyRepository;

    @InjectMocks
    private MessageStatusServiceImpl service;

    // -------------------- updateStatus --------------------

    @Test
    void givenExistingMessage_whenUpdateStatus_thenStatusUpdatedAndHistorySaved() {
        // given
        MessageEntity message = new MessageEntity();
        message.setId(1L);
        message.setCurrentStatus(MessageStatus.PENDING);

        when(messageRepository.findById(1L)).thenReturn(Optional.of(message));
        when(messageRepository.save(any(MessageEntity.class))).thenReturn(message);

        // when
        service.updateStatus(1L, MessageStatus.SENT);

        // then
        assertThat(message.getCurrentStatus()).isEqualTo(MessageStatus.SENT);

        verify(messageRepository).findById(1L);
        verify(messageRepository).save(message);

        ArgumentCaptor<MessageStatusHistoryEntity> historyCaptor =
                ArgumentCaptor.forClass(MessageStatusHistoryEntity.class);

        verify(historyRepository).save(historyCaptor.capture());

        MessageStatusHistoryEntity history = historyCaptor.getValue();
        assertThat(history.getMessageId()).isEqualTo(1L);
        assertThat(history.getStatus()).isEqualTo(MessageStatus.SENT);
    }

    @Test
    void givenMessageDoesNotExist_whenUpdateStatus_thenThrowsMessageNotFoundException() {
        // given
        when(messageRepository.findById(99L)).thenReturn(Optional.empty());

        // then
        assertThatThrownBy(() -> service.updateStatus(99L, MessageStatus.PENDING))
                .isInstanceOf(MessageNotFoundException.class);
        verify(messageRepository).findById(99L);
        verifyNoInteractions(historyRepository);
    }

    // -------------------- saveStatus --------------------

    @Test
    void givenMessage_whenSaveStatus_thenOnlyHistoryIsPersisted() {
        // given
        MessageEntity message = new MessageEntity();
        message.setId(5L);
        message.setCurrentStatus(MessageStatus.PENDING);

        // when
        service.saveStatus(message, MessageStatus.BLOCKED);

        // then
        verifyNoInteractions(messageRepository);

        ArgumentCaptor<MessageStatusHistoryEntity> historyCaptor =
                ArgumentCaptor.forClass(MessageStatusHistoryEntity.class);

        verify(historyRepository).save(historyCaptor.capture());

        MessageStatusHistoryEntity history = historyCaptor.getValue();
        assertThat(history.getMessageId()).isEqualTo(5L);
        assertThat(history.getStatus()).isEqualTo(MessageStatus.BLOCKED);
    }
}
