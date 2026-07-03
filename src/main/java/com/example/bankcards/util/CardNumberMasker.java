package com.example.bankcards.util;

import com.example.bankcards.exception.ValidationException;

public final class CardNumberMasker {

    private CardNumberMasker() {
    }

    public static String normalize(String number) {
        String digits = number == null ? "" : number.replaceAll("\\s+", "");
        if (!digits.matches("\\d{16,19}")) {
            throw new ValidationException("Card number must contain 16-19 digits");
        }
        return digits;
    }

    public static String last4(String normalizedNumber) {
        if (normalizedNumber == null || normalizedNumber.length() < 4) {
            throw new ValidationException("Card number is too short");
        }
        return normalizedNumber.substring(normalizedNumber.length() - 4);
    }

    public static String maskLast4(String last4) {
        if (last4 == null || !last4.matches("\\d{4}")) {
            throw new ValidationException("Card last4 value is invalid");
        }
        return "**** **** **** " + last4;
    }
}
