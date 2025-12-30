package com.example.demo.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PhoneNumberUtilsTest {

    @Test
    void testNormalize_nullInput() {
        assertNull(PhoneNumberUtils.normalize(null));
    }

    @Test
    void testNormalize_blankInput() {
        assertNull(PhoneNumberUtils.normalize(""));
        assertNull(PhoneNumberUtils.normalize("   "));
    }

    @Test
    void testNormalize_internationalNumber() {
        assertEquals("61412345678", PhoneNumberUtils.normalize("+61 412 345 678"));
        assertEquals("441234567890", PhoneNumberUtils.normalize("+44 (1234) 567-890"));
    }

    @Test
    void testNormalize_auLocalNumber() {
        // AU local 10-digit number starting with 0
        assertEquals("61412345678", PhoneNumberUtils.normalize("0412 345 678"));
        assertEquals("61412345678", PhoneNumberUtils.normalize("0412-345-678"));
        assertEquals("61412345678", PhoneNumberUtils.normalize("(04)12345678"));
    }

    @Test
    void testNormalize_nz9DigitLocalNumber() {
        // AU local 9-digit number starting with 0
        assertEquals("6441234567", PhoneNumberUtils.normalize("0412 345 67"));
        assertEquals("6441234567", PhoneNumberUtils.normalize("0412-345-67"));
        assertEquals("6441234567", PhoneNumberUtils.normalize("(04)1234567"));
    }

    @Test
    void testNormalize_noChangeNeeded() {
        // Already normalized numbers
        assertEquals("61412345678", PhoneNumberUtils.normalize("61412345678"));
        assertEquals("64211234567", PhoneNumberUtils.normalize("64211234567"));
    }

    @Test
    void testNormalize_withMixedChars() {
        assertEquals("61412345678", PhoneNumberUtils.normalize("+61 (412) 345-678"));
        assertEquals("61211234567", PhoneNumberUtils.normalize("0 21 123-4567"));
    }
}
