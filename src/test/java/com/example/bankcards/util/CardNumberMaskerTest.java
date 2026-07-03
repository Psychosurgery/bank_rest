package com.example.bankcards.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.bankcards.exception.ValidationException;
import org.junit.jupiter.api.Test;

class CardNumberMaskerTest {

    @Test
    void masksCardNumberByLastFourDigits() {
        String normalized = CardNumberMasker.normalize("4111 1111 1111 1234");

        assertThat(CardNumberMasker.last4(normalized)).isEqualTo("1234");
        assertThat(CardNumberMasker.maskLast4("1234")).isEqualTo("**** **** **** 1234");
    }

    @Test
    void rejectsInvalidNumber() {
        assertThatThrownBy(() -> CardNumberMasker.normalize("4111"))
                .isInstanceOf(ValidationException.class);
    }
}
