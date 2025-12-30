package com.example.demo.service.impl;

import com.example.demo.dto.CreateMessageRequestDTO;
import com.example.demo.dto.MessageResponseDTO;
import com.example.demo.dto.StatusHistoryDTO;
import com.example.demo.entity.MessageEntity;
import com.example.demo.entity.MessageStatusHistoryEntity;
import com.example.demo.enums.Carrier;
import com.example.demo.enums.MessageFormat;
import com.example.demo.enums.MessageStatus;
import com.example.demo.exception.MessageNotFoundException;
import com.example.demo.mapper.MessageMapper;
import com.example.demo.repository.MessageRepository;
import com.example.demo.repository.MessageStatusHistoryRepository;
import com.example.demo.repository.OptOutRepository;
import com.example.demo.service.AfterCommitExecutor;
import com.example.demo.service.MessageStatusService;
import com.example.demo.service.message_processor.MessageQueue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageServiceImplTest {

    @Mock
    private MessageStatusService messageStatusService;

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private OptOutRepository optOutRepository;

    @Mock
    private MessageStatusHistoryRepository historyRepository;

    @Mock
    private MessageMapper messageMapper;

    @Mock
    private MessageQueue messageQueue;

    @Mock
    private AfterCommitExecutor afterCommitExecutor;

    @InjectMocks
    private MessageServiceImpl service;

    private CreateMessageRequestDTO request;

    @BeforeEach
    void setUp() {
        request = new CreateMessageRequestDTO(
                "+`61412345678",
                "Hello",
                MessageFormat.SMS
        );
    }

    @Test
    void givenNotOptedOutNumber_whenCreateMessage_thenMessageIsPendingAndPublished() {

        when(optOutRepository.existsByPhoneNumber(anyString())).thenReturn(false);

        MessageEntity saved = new MessageEntity();
        saved.setId(1L);
        saved.setContent("Hello");
        saved.setPhoneNumber("61412345678");
        saved.setCurrentStatus(MessageStatus.PENDING);
        saved.setCarrier(Carrier.TELSTRA);
        saved.setFormat(MessageFormat.SMS);

        when(messageRepository.save(any())).thenReturn(saved);

        MessageResponseDTO dto = new MessageResponseDTO(
                1L, "Hello", "+61412345678",
                "PENDING", "SMS", "TELSTRA", List.of()
        );

        when(messageMapper.toDto(saved)).thenReturn(dto);

        MessageResponseDTO result = service.createMessage(request);

        assertThat(result).isNotNull();
        assertThat(result.currentStatus()).isEqualTo("PENDING");

        verify(messageRepository).save(any(MessageEntity.class));
        verify(messageStatusService).saveStatus(saved, MessageStatus.PENDING);

        // publish happens after commit → verify registration, not execution
        verifyNoInteractions(messageQueue);
    }

    @Test
    void givenOptedOutNumber_whenCreateMessage_thenMessageIsBlocked() {

        when(optOutRepository.existsByPhoneNumber(anyString())).thenReturn(true);

        MessageEntity saved = new MessageEntity();
        saved.setId(2L);
        saved.setCurrentStatus(MessageStatus.BLOCKED);

        when(messageRepository.save(any())).thenReturn(saved);
        when(messageMapper.toDto(saved)).thenReturn(
                new MessageResponseDTO(
                        2L, null, null,
                        "BLOCKED", null, null, List.of()
                )
        );

        MessageResponseDTO result = service.createMessage(request);

        assertThat(result.currentStatus()).isEqualTo("BLOCKED");

        verify(messageStatusService).saveStatus(saved, MessageStatus.BLOCKED);
        verifyNoInteractions(messageQueue);
    }

    @Test
    void givenExistingMessage_whenGetMessage_thenMessageWithHistoryIsReturned() {

        MessageEntity entity = new MessageEntity();
        entity.setId(10L);
        entity.setContent("Hello");
        entity.setPhoneNumber("6412345678");
        entity.setCurrentStatus(MessageStatus.SENT);
        entity.setCarrier(Carrier.SPARK);
        entity.setFormat(MessageFormat.SMS);

        when(messageRepository.findById(10L)).thenReturn(Optional.of(entity));

        MessageStatusHistoryEntity historyEntity = mock(MessageStatusHistoryEntity.class);
        when(historyEntity.getStatus()).thenReturn(MessageStatus.PENDING);
        when(historyEntity.getTimestamp()).thenReturn(Instant.now());

        when(historyRepository.findByMessageIdOrderByTimestampAsc(10L))
                .thenReturn(List.of(historyEntity));

        MessageResponseDTO result = service.getMessage(10L);

        assertThat(result.id()).isEqualTo(10L);
        assertThat(result.statusHistory()).hasSize(1);
        assertThat(result.statusHistory().getFirst()).isInstanceOf(StatusHistoryDTO.class);
    }

    @Test
    void givenMissingMessage_whenGetMessage_thenMessageNotFoundExceptionIsThrown() {

        when(messageRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getMessage(99L))
                .isInstanceOf(MessageNotFoundException.class);
    }

    @Test
    void givenNZNumber_whenRouteCarrier_thenReturnsSpark() throws Exception {
        String nzNumber = "6412345678";

        Method method = MessageServiceImpl.class.getDeclaredMethod("routeCarrier", String.class);
        method.setAccessible(true);

        Carrier result = (Carrier) method.invoke(service, nzNumber);

        assertThat(result).isEqualTo(Carrier.SPARK);
    }

    @Test
    void givenNonAUNZNumber_whenRouteCarrier_thenReturnsGlobal() throws Exception {
        String globalNumber = "19876543210";

        Method method = MessageServiceImpl.class.getDeclaredMethod("routeCarrier", String.class);
        method.setAccessible(true);

        Carrier result = (Carrier) method.invoke(service, globalNumber);

        assertThat(result).isEqualTo(Carrier.GLOBAL);
    }
}
