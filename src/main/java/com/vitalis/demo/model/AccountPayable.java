package com.vitalis.demo.model;

import com.vitalis.demo.model.enums.AccountPayableCategory;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "account_payable")
@Getter
@Setter
@NoArgsConstructor
public class AccountPayable {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(length = 255)
    private String supplier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountPayableCategory category;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate purchaseDate;

    @Column(nullable = false)
    private LocalDate dueDate;

    private LocalDate paidDate;

    @Column(length = 2000)
    private String paymentDescription;
}
