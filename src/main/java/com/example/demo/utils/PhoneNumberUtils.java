package com.example.demo.utils;

import lombok.experimental.UtilityClass;

@UtilityClass
public class PhoneNumberUtils {

    public static String normalize(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            return null;
        }
        String cleaned = phoneNumber.replaceAll("[\\s\\-()]", "");
        if (cleaned.startsWith("+")) {
            cleaned = cleaned.substring(1);
        }
        if (cleaned.startsWith("0")) {
            if (cleaned.length() == 10) { // AU local number 0XXXXXXXXX
                cleaned = "61" + cleaned.substring(1);
            } else if (cleaned.length() == 9) { // NZ local number 0XXXXXXXX
                cleaned = "64" + cleaned.substring(1);
            }
        }

        return cleaned;
    }
}
