package com.vitalis.demo.service;

import com.vitalis.demo.dto.request.AccountPayablePaymentRequestDTO;
import com.vitalis.demo.dto.request.AccountPayableRequestDTO;
import com.vitalis.demo.infra.exception.BusinessException;
import com.vitalis.demo.infra.exception.ResourceNotFoundException;
import com.vitalis.demo.model.AccountPayable;
import com.vitalis.demo.model.enums.AccountPayableCategory;
import com.vitalis.demo.repository.AccountPayableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountPayableService {
    private final AccountPayableRepository accounts;

    @Transactional(readOnly = true)
    public Page<AccountPayable> list(AccountPayableCategory category, Pageable pageable) {
        return category == null ? accounts.findAll(pageable) : accounts.findByCategory(category, pageable);
    }

    @Transactional(readOnly = true)
    public BigDecimal openTotal(AccountPayableCategory category) {
        return accounts.sumOpenAmount(category);
    }

    @Transactional
    public AccountPayable register(AccountPayableRequestDTO request) {
        AccountPayable account = new AccountPayable();
        String supplier = request.supplier() == null ? "" : request.supplier().strip();
        String name = request.name() == null ? "" : request.name().strip();
        if (request.category() != null && supplier.isEmpty()) {
            throw new BusinessException("Informe o fornecedor da conta.");
        }
        if (name.isEmpty() && supplier.isEmpty()) {
            throw new BusinessException("Informe o nome da conta ou o fornecedor.");
        }
        account.setName(name.isEmpty() ? supplier : name);
        account.setSupplier(supplier.isEmpty() ? null : supplier);
        account.setCategory(request.category() == null ? AccountPayableCategory.PURCHASE : request.category());
        account.setAmount(request.amount().setScale(2, RoundingMode.HALF_UP));
        account.setPurchaseDate(request.purchaseDate());
        account.setDueDate(request.dueDate());
        return accounts.save(account);
    }

    @Transactional
    public AccountPayable pay(UUID id, AccountPayablePaymentRequestDTO request) {
        AccountPayable account = accounts.findOneById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Conta a pagar não encontrada."));
        if (account.getPaidDate() != null) {
            throw new BusinessException("Esta conta já foi paga.");
        }
        account.setPaidDate(request.paidDate());
        String description = request.paymentDescription();
        account.setPaymentDescription(description == null || description.isBlank() ? null : description.trim());
        return account;
    }
}
