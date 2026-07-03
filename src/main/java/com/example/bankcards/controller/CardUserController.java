package com.example.bankcards.controller;

import com.example.bankcards.dto.BalanceResponse;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.service.CardService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cards")
public class CardUserController {

    private final CardService cardService;

    public CardUserController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping("/my")
    public Page<CardResponse> findMine(
            @RequestParam(required = false) CardStatus status,
            @RequestParam(required = false) String search,
            Pageable pageable,
            Principal principal
    ) {
        return cardService.findMine(principal.getName(), status, search, pageable);
    }

    @PatchMapping("/{id}/block-request")
    public CardResponse requestBlock(@PathVariable Long id, Principal principal) {
        return cardService.requestBlock(principal.getName(), id);
    }

    @GetMapping("/{id}/balance")
    public BalanceResponse balance(@PathVariable Long id, Principal principal) {
        return cardService.balance(principal.getName(), id);
    }

    @PostMapping("/transfers")
    public TransferResponse transfer(@Valid @RequestBody TransferRequest request, Principal principal) {
        return cardService.transfer(principal.getName(), request);
    }
}
