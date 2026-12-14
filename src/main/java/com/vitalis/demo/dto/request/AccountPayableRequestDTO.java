package com.vitalis.demo.dto.request;

import com.vitalis.demo.model.enums.AccountPayableCategory;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AccountPayableRequestDTO(
        @Size(max = 255) String name,
        @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal amount,
        @NotNull LocalDate purchaseDate,
        @NotNull LocalDate dueDate,
        @Size(max = 255) String supplier,
        AccountPayableCategory category
) {}
