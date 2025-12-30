package com.example.demo.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "opt_outs")
public class OptOutEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 12)
    private String phoneNumber;

    private LocalDateTime optedOutAt;

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public LocalDateTime getOptedOutAt() {
        return optedOutAt;
    }

    public void setOptedOutAt(LocalDateTime optedOutAt) {
        this.optedOutAt = optedOutAt;
    }
}
