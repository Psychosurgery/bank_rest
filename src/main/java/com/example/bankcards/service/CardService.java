package com.example.bankcards.service;

import com.example.bankcards.dto.BalanceResponse;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.ForbiddenOperationException;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.exception.ValidationException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.security.CardCryptoService;
import com.example.bankcards.util.CardNumberMasker;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CardService {

    private final CardRepository cardRepository;
    private final UserService userService;
    private final CardCryptoService cardCryptoService;
    private final CardMapper cardMapper;

    public CardService(
            CardRepository cardRepository,
            UserService userService,
            CardCryptoService cardCryptoService,
            CardMapper cardMapper
    ) {
        this.cardRepository = cardRepository;
        this.userService = userService;
        this.cardCryptoService = cardCryptoService;
        this.cardMapper = cardMapper;
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public CardResponse create(CreateCardRequest request) {
        String normalizedNumber = CardNumberMasker.normalize(request.number());
        User owner = userService.findEntity(request.ownerId());
        Card card = new Card();
        card.setOwner(owner);
        card.setEncryptedNumber(cardCryptoService.encrypt(normalizedNumber));
        card.setLast4(CardNumberMasker.last4(normalizedNumber));
        card.setExpiryDate(request.expiryDate());
        card.setStatus(request.status());
        card.setBalance(request.balance());
        refreshExpired(card);
        return cardMapper.toResponse(cardRepository.save(card));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public Page<CardResponse> findAll(CardStatus status, String search, Pageable pageable) {
        Specification<Card> spec = Specification
                .where(CardSpecifications.status(status))
                .and(CardSpecifications.search(search));
        return cardRepository.findAll(spec, pageable).map(cardMapper::toResponse);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('USER')")
    public Page<CardResponse> findMine(String username, CardStatus status, String search, Pageable pageable) {
        User owner = userService.findByUsername(username);
        Specification<Card> spec = Specification
                .where(CardSpecifications.ownerId(owner.getId()))
                .and(CardSpecifications.status(status))
                .and(CardSpecifications.search(search));
        return cardRepository.findAll(spec, pageable).map(cardMapper::toResponse);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public CardResponse get(Long id) {
        return cardMapper.toResponse(findEntity(id));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public CardResponse updateStatus(Long id, CardStatus status) {
        Card card = findEntity(id);
        card.setStatus(status);
        refreshExpired(card);
        return cardMapper.toResponse(card);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id) {
        cardRepository.delete(findEntity(id));
    }

    @Transactional
    @PreAuthorize("hasRole('USER')")
    public CardResponse requestBlock(String username, Long cardId) {
        Card card = findOwnedCard(username, cardId);
        if (card.getStatus() == CardStatus.EXPIRED) {
            throw new ValidationException("Expired card cannot be blocked");
        }
        card.setStatus(CardStatus.BLOCKED);
        return cardMapper.toResponse(card);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('USER')")
    public BalanceResponse balance(String username, Long cardId) {
        Card card = findOwnedCard(username, cardId);
        return new BalanceResponse(card.getId(), card.getBalance());
    }

    @Transactional
    @PreAuthorize("hasRole('USER')")
    public TransferResponse transfer(String username, TransferRequest request) {
        if (request.fromCardId().equals(request.toCardId())) {
            throw new ValidationException("Source and destination cards must differ");
        }
        Card from = findOwnedCard(username, request.fromCardId());
        Card to = findOwnedCard(username, request.toCardId());
        requireTransferable(from, "Source card is not active");
        requireTransferable(to, "Destination card is not active");
        if (from.getBalance().compareTo(request.amount()) < 0) {
            throw new ValidationException("Insufficient funds");
        }
        from.setBalance(from.getBalance().subtract(request.amount()));
        to.setBalance(to.getBalance().add(request.amount()));
        return new TransferResponse(from.getId(), to.getId(), request.amount(), from.getBalance(), to.getBalance());
    }

    public Card findEntity(Long id) {
        return cardRepository.findByIdWithOwner(id)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));
    }

    private Card findOwnedCard(String username, Long cardId) {
        Card card = findEntity(cardId);
        if (!card.getOwner().getUsername().equals(username)) {
            throw new ForbiddenOperationException("Card does not belong to current user");
        }
        refreshExpired(card);
        return card;
    }

    private void requireTransferable(Card card, String message) {
        refreshExpired(card);
        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new ValidationException(message);
        }
    }

    private void refreshExpired(Card card) {
        if (card.getExpiryDate().isBefore(LocalDate.now())) {
            card.setStatus(CardStatus.EXPIRED);
        }
    }
}
