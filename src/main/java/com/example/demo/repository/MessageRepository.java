package com.example.demo.repository;

import com.example.demo.entity.MessageEntity;
import com.example.demo.enums.MessageStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<MessageEntity, Long> {
    List<MessageEntity> findByPhoneNumberAndCurrentStatus(String phoneNumber, MessageStatus status);
}
