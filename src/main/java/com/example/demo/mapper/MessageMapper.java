package com.example.demo.mapper;

import com.example.demo.dto.MessageResponseDTO;
import com.example.demo.entity.MessageEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MessageMapper {
    MessageResponseDTO toDto(MessageEntity entity);
}
