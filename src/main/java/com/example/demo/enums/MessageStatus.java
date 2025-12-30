package com.example.demo.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum MessageStatus {
    PENDING("Pending"),
    SENT("Sent"),
    DELIVERED("Delivered"),
    BLOCKED("Blocked"),
    FAILED("Failed");

    private final String displayName;

    MessageStatus(String displayName) {
        this.displayName = displayName;
    }

    @JsonCreator
    public static MessageStatus fromValue(String value) {
        for (MessageStatus status : MessageStatus.values()) {
            if (status.displayName.equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown status: " + value);
    }

    @JsonValue
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
