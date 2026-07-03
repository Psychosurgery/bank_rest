package com.example.bankcards.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.bankcards.config.EncryptionProperties;
import org.junit.jupiter.api.Test;

class CardCryptoServiceTest {

    @Test
    void encryptsAndDecryptsCardNumber() {
        CardCryptoService service = new CardCryptoService(
                new EncryptionProperties("test-card-encryption-secret")
        );

        String encrypted = service.encrypt("4111111111111111");

        assertThat(encrypted).isNotEqualTo("4111111111111111");
        assertThat(service.decrypt(encrypted)).isEqualTo("4111111111111111");
    }
}
