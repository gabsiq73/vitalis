package com.vitalis.demo.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AccountPayablePaymentRequestDTO(
        @NotNull LocalDate paidDate,
        @Size(max = 2000) String paymentDescription
) {}
