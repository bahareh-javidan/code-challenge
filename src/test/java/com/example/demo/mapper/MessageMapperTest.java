package com.example.demo.mapper;

import com.example.demo.dto.MessageResponseDTO;
import com.example.demo.entity.MessageEntity;
import com.example.demo.enums.Carrier;
import com.example.demo.enums.MessageFormat;
import com.example.demo.enums.MessageStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.*;

class MessageMapperTest {

    private MessageMapper messageMapper;

    @BeforeEach
    void setUp() {
        // Use MapStruct factory to get the implementation
        messageMapper = Mappers.getMapper(MessageMapper.class);
    }

    @Test
    void testToDto_withFullEntity() {
        // Arrange
        MessageEntity entity = new MessageEntity();
        entity.setId(1L);
        entity.setContent("Hello");
        entity.setPhoneNumber("+123456789");
        entity.setCurrentStatus(MessageStatus.SENT);
        entity.setFormat(MessageFormat.SMS);
        entity.setCarrier(Carrier.TELSTRA);

        // Act
        MessageResponseDTO dto = messageMapper.toDto(entity);

        // Assert
        assertNotNull(dto);
        assertEquals(1L, dto.id());
        assertEquals("Hello", dto.content());
        assertEquals("+123456789", dto.phoneNumber());
        assertEquals("SENT", dto.currentStatus());
        assertEquals("SMS", dto.format());
        assertEquals("TELSTRA", dto.carrier());
    }

    @Test
    void testToDto_withNullEntity() {
        // Act
        MessageResponseDTO dto = messageMapper.toDto(null);

        // Assert
        assertNull(dto);
    }

    @Test
    void testToDto_withPartialEntity() {
        // Arrange
        MessageEntity entity = new MessageEntity();
        entity.setId(2L);
        entity.setPhoneNumber("+123456789");
        entity.setContent("Hello");

        // Act
        MessageResponseDTO dto = messageMapper.toDto(entity);

        // Assert
        assertNotNull(dto);
        assertEquals(2L, dto.id());
        assertEquals("Hello", dto.content());
        assertEquals("+123456789", dto.phoneNumber());
    }
}
