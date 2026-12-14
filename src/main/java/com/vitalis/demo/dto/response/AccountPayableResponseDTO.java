package com.vitalis.demo.dto.response;

import com.vitalis.demo.model.enums.AccountPayableCategory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record AccountPayableResponseDTO(
        UUID id,
        String name,
        BigDecimal amount,
        LocalDate purchaseDate,
        LocalDate dueDate,
        LocalDate paidDate,
        String paymentDescription,
        String supplier,
        AccountPayableCategory category
) {}
