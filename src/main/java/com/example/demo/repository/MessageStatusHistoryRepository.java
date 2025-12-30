package com.example.demo.repository;

import com.example.demo.entity.MessageStatusHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageStatusHistoryRepository extends JpaRepository<MessageStatusHistoryEntity, Long> {
    List<MessageStatusHistoryEntity> findByMessageIdOrderByTimestampAsc(Long id);
}
