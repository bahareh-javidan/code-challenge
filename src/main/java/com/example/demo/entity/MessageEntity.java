package com.example.demo.entity;

import com.example.demo.enums.Carrier;
import com.example.demo.enums.MessageFormat;
import com.example.demo.enums.MessageStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
@Getter
@Setter
public class MessageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String content;

    @Column(name = "phone_number", length = 12, nullable = false)
    private String phoneNumber;

    @Column(name = "current_status", nullable = false)
    @Enumerated(EnumType.STRING)
    private MessageStatus currentStatus;

    @Column(name = "format", nullable = false)
    @Enumerated(EnumType.STRING)
    private MessageFormat format;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Carrier carrier;

    @Column(nullable = false, updatable = false)
    private LocalDateTime timestamp;

    @Version
    private Long version;

    @PrePersist
    public void prePersist() {
        this.timestamp = LocalDateTime.now();
    }

}
