package com.example.demo.enums;

import lombok.Getter;

@Getter
public enum Carrier {
    TELSTRA("61"),
    OPTUS("61"),
    SPARK("64"),
    GLOBAL(null);

    private final String prefix;

    Carrier(String prefix) {
        this.prefix = prefix;
    }

}
