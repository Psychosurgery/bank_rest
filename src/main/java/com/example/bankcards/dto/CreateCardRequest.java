package com.example.bankcards.dto;

import com.example.bankcards.entity.CardStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateCardRequest(
        @NotNull Long ownerId,
        @NotBlank @Pattern(regexp = "\\d{16,19}", message = "Card number must contain 16-19 digits") String number,
        @NotNull @Future LocalDate expiryDate,
        @NotNull CardStatus status,
        @NotNull @DecimalMin(value = "0.00") BigDecimal balance
) {
}
