package com.example.bankcards.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.ValidationException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.security.CardCryptoService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserService userService;

    @Mock
    private CardCryptoService cardCryptoService;

    private CardService cardService;
    private User owner;

    @BeforeEach
    void setUp() {
        cardService = new CardService(cardRepository, userService, cardCryptoService, new CardMapper());
        owner = user(10L, "user");
    }

    @Test
    void transfersMoneyBetweenOwnActiveCards() {
        Card from = card(1L, owner, "1111", new BigDecimal("100.00"), CardStatus.ACTIVE);
        Card to = card(2L, owner, "2222", new BigDecimal("20.00"), CardStatus.ACTIVE);
        when(cardRepository.findByIdWithOwner(1L)).thenReturn(Optional.of(from));
        when(cardRepository.findByIdWithOwner(2L)).thenReturn(Optional.of(to));

        TransferResponse response = cardService.transfer(
                "user",
                new TransferRequest(1L, 2L, new BigDecimal("35.50"))
        );

        assertThat(response.fromBalance()).isEqualByComparingTo("64.50");
        assertThat(response.toBalance()).isEqualByComparingTo("55.50");
        assertThat(from.getBalance()).isEqualByComparingTo("64.50");
        assertThat(to.getBalance()).isEqualByComparingTo("55.50");
    }

    @Test
    void rejectsTransferFromBlockedCard() {
        Card from = card(1L, owner, "1111", new BigDecimal("100.00"), CardStatus.BLOCKED);
        Card to = card(2L, owner, "2222", new BigDecimal("20.00"), CardStatus.ACTIVE);
        when(cardRepository.findByIdWithOwner(1L)).thenReturn(Optional.of(from));
        when(cardRepository.findByIdWithOwner(2L)).thenReturn(Optional.of(to));

        assertThatThrownBy(() -> cardService.transfer(
                "user",
                new TransferRequest(1L, 2L, new BigDecimal("10.00"))
        )).isInstanceOf(ValidationException.class)
                .hasMessage("Source card is not active");
    }

    @Test
    void rejectsTransferWithInsufficientFunds() {
        Card from = card(1L, owner, "1111", new BigDecimal("5.00"), CardStatus.ACTIVE);
        Card to = card(2L, owner, "2222", new BigDecimal("20.00"), CardStatus.ACTIVE);
        when(cardRepository.findByIdWithOwner(1L)).thenReturn(Optional.of(from));
        when(cardRepository.findByIdWithOwner(2L)).thenReturn(Optional.of(to));

        assertThatThrownBy(() -> cardService.transfer(
                "user",
                new TransferRequest(1L, 2L, new BigDecimal("10.00"))
        )).isInstanceOf(ValidationException.class)
                .hasMessage("Insufficient funds");
    }

    private User user(Long id, String username) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPassword("hash");
        user.setRole(Role.USER);
        user.setEnabled(true);
        return user;
    }

    private Card card(Long id, User owner, String last4, BigDecimal balance, CardStatus status) {
        Card card = new Card();
        card.setId(id);
        card.setOwner(owner);
        card.setLast4(last4);
        card.setEncryptedNumber("encrypted");
        card.setBalance(balance);
        card.setStatus(status);
        card.setExpiryDate(LocalDate.now().plusYears(1));
        return card;
    }
}
